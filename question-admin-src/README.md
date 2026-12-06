# CMA Zone Question Admin

A new, separate React/Vite admin portal. It does not reuse the legacy question uploader.

## Local setup
1. Install Node.js LTS.
2. Open this folder in a terminal.
3. Run `npm install`.
4. Run `npm run dev`.

## Firebase
Uses the existing CMA Zone Firebase project: `cma-zone`.
Google sign-in is restricted in the UI to `rohit.fcg123@gmail.com`. Firebase Authentication must have Google provider enabled and the deployed domain authorized.

## Data model
- `mcqQuestions`: question content and metadata (no correct answer field)
- `subjectiveQuestions`: question content and metadata (no model answer field)
- `questionAnswerKeys`: protected answer documents, keyed by the question document ID
- `questionAdminAudit`: upload audit trail

The client-side email check is only a UI gate. Firestore Security Rules must enforce admin-only writes and answer-key reads. Students must not have read access to `questionAnswerKeys`.

## Deployment
GitHub Actions builds this app and publishes its output at `/CMA-ZONE/question-admin/`.
