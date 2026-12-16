# CMA Zone Remote UI Configuration

The Android app listens in real time to the Firestore document:

- Database: the configured Firestore database from `firestore_database_id`
- Collection: `appConfig`
- Document: `publicUi`

Only signed-in users can read this published document. Only verified admin accounts allowed by `firestore.rules` can create, edit, or delete it.

## Supported remote changes

- Bottom navigation labels: `tabs.home`, `tabs.practice`, `tabs.study`, `tabs.reports`, `tabs.more`
- Top-bar subtitles: `subtitles.home`, `subtitles.practice`, `subtitles.study`, `subtitles.reports`, `subtitles.more`
- Additional blocks above the existing native screen for each tab: `sections.home`, `sections.practice`, `sections.study`, `sections.reports`, `sections.more`

Supported block types: `notice`, `text`, `card`, `link`. Each block may contain:
- `title` (up to 100 characters)
- `body` (up to 500 characters)
- `buttonLabel` (up to 40 characters)
- `url` (HTTPS links only are opened)

The app renders at most 8 blocks per tab. Unsupported block types are ignored. Remote values are data only; they cannot run downloaded code or create arbitrary native components.

## Example Firestore document

Create or edit `appConfig/publicUi` with this structure:

```json
{
  "schemaVersion": 1,
  "tabs": {
    "home": "Home",
    "practice": "Practice",
    "study": "Study",
    "reports": "Reports",
    "more": "More"
  },
  "subtitles": {
    "home": "Learn • Practice • Evaluate • Improve",
    "practice": "Practice Hub",
    "study": "Study Material & Syllabus",
    "reports": "Performance Reports",
    "more": "Student Profile & Tools"
  },
  "sections": {
    "home": [
      {
        "type": "notice",
        "title": "Important update",
        "body": "New study material has been added."
      },
      {
        "type": "link",
        "title": "December 2026 exam resources",
        "body": "Open the latest exam resources.",
        "buttonLabel": "Open resources",
        "url": "https://example.com/resources"
      }
    ],
    "practice": [
      {
        "type": "text",
        "title": "Practice regularly",
        "body": "Attempt questions and review explanations."
      }
    ],
    "study": [],
    "reports": [],
    "more": []
  }
}
```

## Publishing rules

1. Deploy the updated `firestore.rules` to the same Firebase project/database used by the app.
2. In Firebase Console, open Firestore Database and select the configured database.
3. Create collection `appConfig`, document `publicUi`, and enter the example fields (replace sample text and URLs).
4. Save the document. Signed-in app sessions receive updates through a Firestore snapshot listener; no APK rebuild is needed for supported values and blocks.

If the Firestore document is absent or cannot be read, the app keeps its existing native UI. New native interactions, screens, or component types still require an APK update.
