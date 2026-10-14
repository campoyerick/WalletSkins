import { createHash } from "node:crypto";
import { isHexColor } from "./png";

export type PassKind = "skin" | "creation";

export interface PassRequest {
  kind: PassKind;
  id: string;
}

export interface PassContent {
  name: string;
  holder: string;
  subtitle: string;
  colors: string[];
}

export class InvalidPassRequest extends Error {}

const DOC_ID = /^[A-Za-z0-9_-]{1,128}$/;
const LANG = "en-US";
const FALLBACK_COLOR = "#181818";

/** Validates the untrusted callable payload. Doc ids are restricted so they can't escape their collection path. */
export function parsePassRequest(data: unknown): PassRequest {
  const input = (data ?? {}) as Record<string, unknown>;
  if (input.kind !== "skin" && input.kind !== "creation") {
    throw new InvalidPassRequest("kind must be 'skin' or 'creation'");
  }
  if (typeof input.id !== "string" || !DOC_ID.test(input.id)) {
    throw new InvalidPassRequest("id must be a valid document id");
  }
  return { kind: input.kind, id: input.id };
}

function text(value: unknown, fallback: string, max: number): string {
  const s = typeof value === "string" ? value.trim() : "";
  return (s || fallback).slice(0, max);
}

/** Extracts what the pass shows from a stored skin or creation document. */
export function passContentFrom(kind: PassKind, doc: Record<string, unknown>): PassContent {
  const style = (doc.style ?? {}) as Record<string, unknown>;
  const gradient = Array.isArray(style.gradientColors) ? style.gradientColors.filter(isHexColor) : [];
  const solid = isHexColor(style.solidColor) ? [style.solidColor] : [];
  const colors = style.backgroundType === "SOLID" ? solid : gradient.length ? gradient : solid;

  return {
    name: text(doc.name, "WalletSkins", 40),
    holder: text(kind === "skin" ? doc.holderName : doc.cardholderName, "WALLETSKINS", 26),
    subtitle: kind === "skin" ? text(doc.creator, "WalletSkins", 60) : text(doc.cardSubtitle, "Digital Pass", 40),
    colors: (colors.length ? colors : [FALLBACK_COLOR]).slice(0, 4).map((c) => c.toUpperCase()),
  };
}

/** Deterministic per user+source so re-adding a design updates the same pass instead of duplicating it. */
export function passObjectId(issuerId: string, uid: string, req: PassRequest): string {
  const hash = createHash("sha256").update(`${uid}:${req.kind}:${req.id}`).digest("hex").slice(0, 32);
  return `${issuerId}.${hash}`;
}

export function heroImageUrl(baseUrl: string, colors: string[]): string {
  return `${baseUrl}?c=${colors.map((c) => c.replace("#", "")).join(",")}`;
}

const localized = (value: string) => ({ defaultValue: { language: LANG, value } });

export function buildGenericObject(opts: {
  objectId: string;
  classId: string;
  content: PassContent;
  heroUrl: string;
  logoUrl?: string;
}) {
  const { content } = opts;
  return {
    id: opts.objectId,
    classId: opts.classId,
    state: "ACTIVE",
    hexBackgroundColor: content.colors[0],
    cardTitle: localized("WalletSkins"),
    subheader: localized(content.subtitle),
    header: localized(content.holder),
    heroImage: {
      sourceUri: { uri: opts.heroUrl },
      contentDescription: localized(`${content.name} card design`),
    },
    ...(opts.logoUrl ? { logo: { sourceUri: { uri: opts.logoUrl }, contentDescription: localized("WalletSkins") } } : {}),
    textModulesData: [{ id: "skin", header: "Skin", body: content.name }],
  };
}

export function base64Url(input: string | Buffer): string {
  return Buffer.from(input).toString("base64url");
}

/** Header and claims of a "skinny" Save-to-Wallet JWT that references an already-inserted object. */
export function unsignedSaveJwt(issuerEmail: string, objectId: string, nowSeconds: number): string {
  const header = { alg: "RS256", typ: "JWT" };
  const claims = {
    iss: issuerEmail,
    aud: "google",
    typ: "savetowallet",
    iat: nowSeconds,
    origins: [],
    payload: { genericObjects: [{ id: objectId }] },
  };
  return `${base64Url(JSON.stringify(header))}.${base64Url(JSON.stringify(claims))}`;
}
