import { initializeApp } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";
import * as logger from "firebase-functions/logger";
import { defineString } from "firebase-functions/params";
import { HttpsError, onCall, onRequest } from "firebase-functions/v2/https";
import { GoogleAuth } from "google-auth-library";
import { gradientPng, isHexColor } from "./png";
import {
  InvalidPassRequest,
  buildGenericObject,
  heroImageUrl,
  parsePassRequest,
  passContentFrom,
  passObjectId,
  unsignedSaveJwt,
} from "./wallet";

initializeApp();
const db = getFirestore();

const REGION = "us-central1";
const WALLET_API = "https://walletobjects.googleapis.com/walletobjects/v1";
const HERO_WIDTH = 1032; // Google Wallet recommended hero size
const HERO_HEIGHT = 336;

const WALLET_ISSUER_ID = defineString("WALLET_ISSUER_ID", {
  description: "Google Wallet issuer ID (Google Pay & Wallet Console → Google Wallet API)",
});
const WALLET_LOGO_URL = defineString("WALLET_LOGO_URL", {
  default: "",
  description: "Optional public PNG URL used as the pass logo",
});

// Uses the function's runtime service account: no key file. That account must be an issuer user in the
// Wallet console and hold roles/iam.serviceAccountTokenCreator on itself (to sign the JWT via IAM).
const googleAuth = new GoogleAuth({ scopes: ["https://www.googleapis.com/auth/wallet_object.issuer"] });
let classReady = false;

function httpStatus(error: unknown): number | undefined {
  const e = error as { status?: number; response?: { status?: number } };
  return e?.response?.status ?? e?.status;
}

async function ensureClass(classId: string): Promise<void> {
  if (classReady) return;
  try {
    await googleAuth.request({ url: `${WALLET_API}/genericClass`, method: "POST", data: { id: classId } });
  } catch (error) {
    if (httpStatus(error) !== 409) throw error; // 409 = already exists
  }
  classReady = true;
}

async function upsertObject(object: { id: string }): Promise<void> {
  try {
    await googleAuth.request({ url: `${WALLET_API}/genericObject`, method: "POST", data: object });
  } catch (error) {
    if (httpStatus(error) !== 409) throw error;
    await googleAuth.request({
      url: `${WALLET_API}/genericObject/${encodeURIComponent(object.id)}`,
      method: "PUT",
      data: object,
    });
  }
}

async function signSaveJwt(objectId: string): Promise<string> {
  const { client_email: email } = await googleAuth.getCredentials();
  if (!email) throw new Error("Runtime service account email unavailable");
  const unsigned = unsignedSaveJwt(email, objectId, Math.floor(Date.now() / 1000));
  const signature = await googleAuth.sign(unsigned); // standard base64
  return `${unsigned}.${Buffer.from(signature, "base64").toString("base64url")}`;
}

function heroBaseUrl(): string {
  const project = process.env.GCLOUD_PROJECT ?? process.env.GOOGLE_CLOUD_PROJECT;
  return `https://${REGION}-${project}.cloudfunctions.net/skinHero`;
}

/**
 * Creates (or refreshes) a Google Wallet Generic pass for a catalog skin or one of the caller's creations
 * and returns the "Add to Google Wallet" URL.
 */
export const createWalletPass = onCall({ region: REGION, maxInstances: 10 }, async (request) => {
  const startedAt = Date.now();
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in to add a pass to Google Wallet.");
  }
  const uid = request.auth.uid;

  let passRequest;
  try {
    passRequest = parsePassRequest(request.data);
  } catch (error) {
    if (error instanceof InvalidPassRequest) throw new HttpsError("invalid-argument", error.message);
    throw error;
  }

  const issuerId = WALLET_ISSUER_ID.value();
  if (!issuerId) {
    logger.error("createWalletPass: WALLET_ISSUER_ID is not configured");
    throw new HttpsError("failed-precondition", "Google Wallet is not configured yet.");
  }

  // Creations are read from the caller's own subtree, so a user can't mint passes from someone else's drafts.
  const path = passRequest.kind === "skin" ? `skins/${passRequest.id}` : `users/${uid}/creations/${passRequest.id}`;
  const snapshot = await db.doc(path).get();
  if (!snapshot.exists) {
    throw new HttpsError("not-found", "That design no longer exists.");
  }

  const content = passContentFrom(passRequest.kind, snapshot.data() ?? {});
  const objectId = passObjectId(issuerId, uid, passRequest);
  const object = buildGenericObject({
    objectId,
    classId: `${issuerId}.walletskins_skin`,
    content,
    heroUrl: heroImageUrl(heroBaseUrl(), content.colors),
    logoUrl: WALLET_LOGO_URL.value() || undefined,
  });

  try {
    await ensureClass(object.classId);
    await upsertObject(object);
    const jwt = await signSaveJwt(objectId);
    logger.info("createWalletPass: pass ready", {
      uid,
      kind: passRequest.kind,
      sourceId: passRequest.id,
      objectId,
      durationMs: Date.now() - startedAt,
    });
    return { saveUrl: `https://pay.google.com/gp/v/save/${jwt}` };
  } catch (error) {
    logger.error("createWalletPass: Google Wallet API call failed", {
      uid,
      kind: passRequest.kind,
      sourceId: passRequest.id,
      objectId,
      status: httpStatus(error),
      errorMessage: (error as Error).message,
    });
    throw new HttpsError("internal", "Couldn't create the Google Wallet pass. Try again later.");
  }
});

/**
 * Public PNG of a skin's gradient, used as the pass hero image (Google fetches it when the pass is saved).
 * GET /skinHero?c=7FEE64,18B759
 */
export const skinHero = onRequest({ region: REGION, maxInstances: 5, cors: false }, (req, res) => {
  const colors = String(req.query.c ?? "")
    .split(",")
    .filter(Boolean)
    .map((c) => `#${c}`);
  if (req.method !== "GET" || colors.length === 0 || colors.length > 4 || !colors.every(isHexColor)) {
    res.status(400).send("Expected ?c= with 1-4 hex colors, e.g. ?c=7FEE64,18B759");
    return;
  }
  res
    .set("Content-Type", "image/png")
    .set("Cache-Control", "public, max-age=31536000, immutable")
    .send(gradientPng(HERO_WIDTH, HERO_HEIGHT, colors));
});
