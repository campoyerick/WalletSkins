# WalletSkins — Backend (Firebase)

The app talks to Firebase directly. There is no server of our own.

| Piece | What it does |
|---|---|
| **Firebase Auth** | Every visitor gets an anonymous account, so designs save immediately. Signing in with Google links that account (data is kept) and unlocks publishing. |
| **Cloud Firestore** | Skin catalog, user creations, favorites, community skins. Access is enforced by [`firestore.rules`](firestore.rules). |
| **Cloud Functions** ([`functions/`](functions)) | `createWalletPass`: builds a real Google Wallet Generic pass for a skin or creation and returns the "Add to Google Wallet" link. `skinHero`: renders the skin gradient as the pass hero image. |

## Data model

```
skins/{skinId}                     official catalog (official: true, seeded) + community skins (ownerUid = publisher)
users/{uid}/creations/{id}         a user's designs (publishedSkinId links to its community copy)
users/{uid}/favorites/{skinId}     { createdAt }
```

Rules summary:
- The catalog is public.
- Only the Admin SDK writes official skins.
- Publishing requires a verified (Google) account, and the `ownerUid` must be the caller's.
- Creations and favorites are private to their owner.
- Every field is shape- and length-validated.

## One-time setup

1. **Firebase project**
   1. Create a project in the [Firebase console](https://console.firebase.google.com) and switch it to the **Blaze** plan, which Cloud Functions needs.
   2. Add an Android app with package `com.aistudio.walletskins.wsknz`.
   3. Add the SHA-1 of every keystore you sign with. For the debug keystore:
      `keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android`
   4. Download `google-services.json` into `app/`.
2. **Authentication**
   1. Enable the **Anonymous** and **Google** sign-in providers.
   2. Copy the Google provider's *Web client ID* into `.env` (create the file if needed):
      `GOOGLE_WEB_CLIENT_ID=1234-abc.apps.googleusercontent.com`
3. **Firestore**: create the database in production mode. The rules get deployed in step 5.
4. **Google Wallet**
   1. In the [Google Pay & Wallet Console](https://pay.google.com/business/console), open **Google Wallet API** and copy the **Issuer ID**.
   2. In Google Cloud, enable the **Google Wallet API** and the **IAM Service Account Credentials API** for the project.
   3. The functions run as the default compute service account, `PROJECT_NUMBER-compute@developer.gserviceaccount.com`. Add it as a user of your issuer in the Wallet console.
   4. Let it sign JWTs as itself, with no key file:
      ```
      gcloud iam service-accounts add-iam-policy-binding PROJECT_NUMBER-compute@developer.gserviceaccount.com \
        --member=serviceAccount:PROJECT_NUMBER-compute@developer.gserviceaccount.com \
        --role=roles/iam.serviceAccountTokenCreator
      ```
   5. New issuers start in **demo mode**: only accounts added as test users can save passes. Request publishing access in the console before launch.
5. **Deploy** (from `functions/`):
   ```
   npm install
   npx firebase login
   npx firebase use --add
   npx firebase deploy --only firestore,functions
   ```
   The first deploy prompts for `WALLET_ISSUER_ID`. `WALLET_LOGO_URL` is optional: a public PNG used as the pass logo. The answers are saved in `functions/.env.<projectId>`.
6. **Seed the catalog**. This writes `functions/seed/official-skins.json`, and you can re-run it any time:
   ```
   gcloud auth application-default login
   GOOGLE_CLOUD_PROJECT=<project-id> npm run seed
   ```

## Local development

```
cd functions
npm test               # unit tests: pass builder, JWT, PNG encoder
npm run test:rules     # security-rules tests against the Firestore emulator (needs Java 21+)
npm run serve          # emulators: auth, firestore, functions
```

`createWalletPass` runs fine in the emulator up to the Google Wallet API call. That call needs the real issuer credentials from step 4.

## Known limits

- Explore loads the newest 200 skins, with no pagination (marked `shortcut:` in `SkinRepository`).
- A published skin is a snapshot. Editing the creation doesn't update the community copy; unpublish and publish again to refresh it.
- There is no moderation or reporting for community skins yet.
- Pass hero images show the skin's gradient only. Effects like glow, grain and metallic aren't rendered.
