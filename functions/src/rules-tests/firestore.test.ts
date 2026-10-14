/**
 * Security-rules tests. Run against the emulator: `npm run test:rules` (needs Java 11+).
 */
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { after, before, beforeEach, describe, test } from "node:test";
import {
  RulesTestEnvironment,
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from "@firebase/rules-unit-testing";
import { deleteDoc, doc, getDoc, serverTimestamp, setDoc, updateDoc, Timestamp } from "firebase/firestore";

let env: RulesTestEnvironment;

const style = {
  backgroundType: "GRADIENT",
  solidColor: "#7FEE64",
  gradientColors: ["#7FEE64", "#18B759"],
  gradientPresetName: "Phosphor",
  effect: "GLOW",
  showChip: true,
  showContactless: true,
  logoPosition: "TOP_RIGHT",
  cardAlignment: "LEFT",
  imagePatternIndex: 0,
};

const communitySkin = (ownerUid: string, overrides: Record<string, unknown> = {}) => ({
  name: "Mine",
  category: "GRADIENT",
  description: "Community design",
  creator: "Alice",
  ownerUid,
  official: false,
  trending: false,
  holderName: "ALICE",
  style,
  createdAt: serverTimestamp(),
  sourceCreationId: "c1",
  ...overrides,
});

const creation = (overrides: Record<string, unknown> = {}) => ({
  name: "My pass",
  cardholderName: "ALICE",
  cardSubtitle: "Digital Pass",
  lastDigits: "4281",
  style,
  originalSkinId: null,
  publishedSkinId: null,
  createdAt: serverTimestamp(),
  ...overrides,
});

const google = { email: "alice@example.com", email_verified: true };
const alice = () => env.authenticatedContext("alice", google).firestore();
const guest = () => env.authenticatedContext("guest").firestore();
const bob = () => env.authenticatedContext("bob", { email: "bob@example.com", email_verified: true }).firestore();

before(async () => {
  env = await initializeTestEnvironment({
    projectId: "demo-walletskins",
    firestore: { rules: readFileSync(join(__dirname, "../../../firestore.rules"), "utf8") },
  });
});

beforeEach(() => env.clearFirestore());
after(() => env.cleanup());

describe("skins", () => {
  test("catalog is publicly readable but never updatable", async () => {
    await env.withSecurityRulesDisabled((ctx) =>
      setDoc(doc(ctx.firestore(), "skins/official1"), { name: "Phosphor", official: true, ownerUid: null }),
    );
    await assertSucceeds(getDoc(doc(env.unauthenticatedContext().firestore(), "skins/official1")));
    await assertFails(updateDoc(doc(alice(), "skins/official1"), { name: "Hacked" }));
    await assertFails(deleteDoc(doc(alice(), "skins/official1")));
  });

  test("verified users can publish valid community skins", async () => {
    await assertSucceeds(setDoc(doc(alice(), "skins/s1"), communitySkin("alice")));
  });

  test("guests cannot publish", async () => {
    await assertFails(setDoc(doc(guest(), "skins/s1"), communitySkin("guest")));
  });

  test("publishing rejects impersonation, official flags and bad data", async () => {
    await assertFails(setDoc(doc(alice(), "skins/s1"), communitySkin("bob")));
    await assertFails(setDoc(doc(alice(), "skins/s2"), communitySkin("alice", { official: true })));
    await assertFails(setDoc(doc(alice(), "skins/s3"), communitySkin("alice", { trending: true })));
    await assertFails(
      setDoc(doc(alice(), "skins/s4"), communitySkin("alice", { style: { ...style, solidColor: "red" } })),
    );
    await assertFails(setDoc(doc(alice(), "skins/s5"), communitySkin("alice", { extra: 1 })));
    await assertFails(setDoc(doc(alice(), "skins/s6"), communitySkin("alice", { createdAt: Timestamp.fromMillis(0) })));
  });

  test("only the owner can unpublish", async () => {
    await setDoc(doc(alice(), "skins/s1"), communitySkin("alice"));
    await assertFails(deleteDoc(doc(bob(), "skins/s1")));
    await assertSucceeds(deleteDoc(doc(alice(), "skins/s1")));
  });
});

describe("creations", () => {
  test("owner (even as guest) can create, read and delete", async () => {
    await assertSucceeds(setDoc(doc(guest(), "users/guest/creations/c1"), creation()));
    await assertSucceeds(getDoc(doc(guest(), "users/guest/creations/c1")));
    await assertSucceeds(deleteDoc(doc(guest(), "users/guest/creations/c1")));
  });

  test("other users cannot read or write someone's creations", async () => {
    await setDoc(doc(alice(), "users/alice/creations/c1"), creation());
    await assertFails(getDoc(doc(bob(), "users/alice/creations/c1")));
    await assertFails(setDoc(doc(bob(), "users/alice/creations/c2"), creation()));
  });

  test("validates fields", async () => {
    await assertFails(setDoc(doc(alice(), "users/alice/creations/c1"), creation({ lastDigits: "12345" })));
    await assertFails(setDoc(doc(alice(), "users/alice/creations/c2"), creation({ name: "" })));
    await assertFails(
      setDoc(doc(alice(), "users/alice/creations/c3"), creation({ style: { ...style, gradientColors: [] } })),
    );
  });

  test("edits keep createdAt; merge-set and publish link are allowed", async () => {
    const ref = doc(alice(), "users/alice/creations/c1");
    await setDoc(ref, creation());
    const { createdAt, ...fields } = creation({ name: "Renamed" });
    void createdAt;
    await assertSucceeds(setDoc(ref, fields, { merge: true }));
    await assertSucceeds(updateDoc(ref, { publishedSkinId: "s1" }));
    await assertFails(updateDoc(ref, { createdAt: Timestamp.fromMillis(0) }));
  });
});

describe("favorites", () => {
  test("owner can add and remove favorites with only a timestamp", async () => {
    const ref = doc(guest(), "users/guest/favorites/skin_phosphor");
    await assertSucceeds(setDoc(ref, { createdAt: serverTimestamp() }));
    await assertSucceeds(deleteDoc(ref));
    await assertFails(setDoc(ref, { createdAt: serverTimestamp(), note: "x" }));
  });

  test("other users cannot touch favorites", async () => {
    await assertFails(setDoc(doc(bob(), "users/alice/favorites/x"), { createdAt: serverTimestamp() }));
    await assertFails(getDoc(doc(bob(), "users/alice/favorites/x")));
  });
});
