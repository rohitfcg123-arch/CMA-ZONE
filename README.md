# CMA Zone (Android)

Native Android application for CMA Zone built with Kotlin, Jetpack Compose (Material 3), Google Sign-In via Jetpack Credential Manager, and Cloud Firestore.

## Course catalogue

- **5 selectable course groups:** Foundation, Intermediate Groups 1 and 2, and Final Groups 3 and 4.
- **20 canonical paper slots across 22 catalogue entries:** Final Paper 20A, 20B and 20C are elective variants that share the Paper 20 slot. The app intentionally counts the three elective variants as one paper slot for dashboard totals.

## Features

- **CMA Hub:** Course/group selection, exam countdown, practice statistics, syllabus progress and recent attempt history.
- **MCQ Bank & PYQ:** Chapter-wise and attempt-wise practice setup, timer modes (Off / Whole / Per Question), question navigator, bookmarks, wrong-question reattempt and answer-key links.
- **Subjective PYQ & MTP:** Timed subjective paper runner with chapter/attempt filters and model-answer review.
- **Full-Length Exam:** Timed 15-MCQ plus subjective exam simulation with unified question navigation.
- **Suggested Answer Keys:** ICMAI Section A answer keys for December 2023 through June 2026.
- **Admin question management:** Authorized admin JSON upload, Chapter Master validation, draft preview, rejected-item removal before publishing, single-question builder and question library management.

## Build prerequisites

- Android Studio with a compatible Android Gradle Plugin and Gradle installation.
- JDK 21 (the app targets Java 21).
- Android SDK Platform 36.
- A Firebase Android app configuration file at `app/google-services.json` for the configured Firebase project. This file is intentionally not included in the repository; obtain it from the Firebase project owner and do not commit private service credentials or unrelated secrets.

## Important release checks

- Set and freeze the final Android `applicationId` before the first Play Store release. Changing it after publication creates a different Play Store app identity.
- Verify Firebase Authentication providers, authorized OAuth client IDs, Firestore database ID and deployed Firestore rules in the Firebase console.
- Run a clean debug build and test sign-in, question loading, attempts, bookmarks, user data isolation and admin-only actions on a physical device.
- Do not treat a successful source-code review as proof that the app has passed runtime or security testing.
