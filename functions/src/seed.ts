/**
 * Seeds the official skin catalog into Firestore.
 * Usage (from functions/):
 *   GOOGLE_CLOUD_PROJECT=<project-id> npm run seed        # uses Application Default Credentials
 *   FIRESTORE_EMULATOR_HOST=127.0.0.1:8080 GOOGLE_CLOUD_PROJECT=demo-walletskins npm run seed
 */
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { initializeApp } from "firebase-admin/app";
import { FieldValue, getFirestore } from "firebase-admin/firestore";

interface SeedSkin {
  id: string;
  [field: string]: unknown;
}

async function main() {
  initializeApp();
  const db = getFirestore();
  const skins: SeedSkin[] = JSON.parse(readFileSync(join(__dirname, "../seed/official-skins.json"), "utf8"));

  const batch = db.batch();
  for (const { id, ...fields } of skins) {
    batch.set(db.doc(`skins/${id}`), {
      ...fields,
      official: true,
      ownerUid: null,
      sourceCreationId: null,
      createdAt: FieldValue.serverTimestamp(),
    });
  }
  await batch.commit();
  console.log(`Seeded ${skins.length} official skins into project ${process.env.GOOGLE_CLOUD_PROJECT ?? "(default)"}`);
}

main().catch((error) => {
  console.error("Seed failed:", error);
  process.exit(1);
});
