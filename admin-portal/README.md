# CMA Zone Admin Question Uploader

A browser-based admin tool for importing and publishing CMA Zone MCQ and subjective questions to the same named Cloud Firestore database used by the Android app.

## Features

- Email/password and Google sign-in using Firebase Authentication.
- Admin authorization is enforced by Firestore and Storage Security Rules; hiding the portal UI is not treated as security.
- Import JSON, XLSX, XLS, and CSV question rows.
- Separate MCQ and subjective question types.
- Preview and basic validation before publishing; duplicate document IDs are skipped.
- Add questions manually to the review queue.
- Attach a suggested answer as text in `modelAnswer`, or use a separate bulk answer file mapped by exact `questionId`.
- Upload a PDF/image suggested answer attachment to Firebase Storage and link it to a subjective question.
- Student Android subjective view exposes the suggested answer text and attachment link.
- No APK rebuild is required for portal-only changes. Android changes that add attachment display do require a new APK.

## Firebase configuration

The portal is configured for project `cma-zone` and Firestore database ID `ai-studio-android-cmazone-7d47290a-133e-4af6-b43e-1e6c9e205c45`. This matches the database ID referenced by the Android app's `R.string.firestore_database_id` and `firebase.json`.

The Firebase web app does not need a committed service-account key. The web API key is a client identifier, not an admin credential; all access is gated by Firebase Auth and Security Rules.

Before first use:
1. In Firebase Console, enable the Authentication providers you intend to use (Email/Password and Google).
2. Add the Hosting domain to Firebase Authentication authorized domains.
3. Confirm the admin accounts are authorized by the current `isAdmin()` rule (verified `rohit.fcg123@gmail.com` / `rohvex1@gmail.com`, or a document in `admins/{uid}`).
4. Confirm Cloud Storage is initialized for the project.
5. Review the named Firestore database and Storage rules before deploying.

## Deploy

From the repository root with Firebase CLI authenticated to the correct project:

```bash
firebase use cma-zone
firebase deploy --only hosting,firestore:rules,storage
```

The portal is hosted at the project's Firebase Hosting URL. If your project uses a non-default Firestore database, keep the database ID in `firebase.json` and in `admin-portal/index.html` aligned with the Android resource value.

## Question import columns

Required: `questionNo`, `questionType`, `subject`, `chapter`, `question`, `marks`.

MCQ: `optionA`–`optionF` (or an `options` JSON array), and `correctAnswer` as A–F or a zero-based index.

Subjective: `modelAnswer` or `suggestedAnswer` may be included in the same row. It can also be attached later using the bulk answer importer.

Optional metadata: `course`, `groupName`, `paperCode`, `attempt`, `examSession`, `examYear`, `sourceCategory`, `source`, `explanation`, `questionHtml`.

A separate answer file accepts `questionId` plus `answerText` (preferred). Fallback matching uses the combination `questionNo + paperCode + subject`; do not rely on fallback matching when question numbers repeat.

## Important limitations in this first cut

- Validation checks required fields, MCQ options/correct answer, marks, and duplicates. It does not yet load the complete Chapter Master catalogue into the browser for canonical subject/chapter validation.
- Imported rows are published as live questions after admin confirmation; there is no staged draft/review collection in this first cut.
- Bulk answer import handles text answers. PDF/image attachments are uploaded one at a time by exact question document ID.
- The portal does not run Gemini formatting or AI grading.
- Test with a non-production admin account and a small batch first. Verify the resulting records in Firestore and in the Android app before importing a large question bank.


## GitHub Actions deployment

A manual GitHub Actions workflow is available at `.github/workflows/deploy-question-uploader.yml`. It deploys Hosting, the configured named Firestore rules, and Storage rules to Firebase project `cma-zone`.

Before running it:

1. Create or select a Google Cloud service account in project `cma-zone`.
2. Grant only the permissions needed to deploy Firebase Hosting, Firestore security rules, and Cloud Storage security rules. A project-level Firebase Admin role plus the required Storage permissions may be used if narrower roles are not sufficient in your project.
3. Create a JSON key for that service account.
4. In GitHub, open **Settings → Secrets and variables → Actions → New repository secret**.
5. Set the secret name to `FIREBASE_SERVICE_ACCOUNT_CMA_ZONE` and paste the complete service-account JSON as its value. Never commit this JSON into the repository or share it in chat.
6. Open **Actions → Deploy CMA Zone Question Uploader → Run workflow** and run it from the `feature/question-uploader-admin` branch.

The workflow is intentionally manual and will not deploy until the secret exists. Review the Firebase project, database ID, and security rules before running it. A successful workflow run publishes the site and prints the Hosting URL in the deployment logs.
