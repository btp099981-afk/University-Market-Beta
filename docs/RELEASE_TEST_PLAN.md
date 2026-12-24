# SANAD — Release and Test Plan
Version: 0.1

## Current state
Prototype only. A live Render URL exists, an independent Appwrite project and four initial tables exist. This is not yet a release-ready mobile application. The Appwrite platform hostname/CORS setup and real end-to-end tests must be confirmed.

## Test environments
- Development: feature branch and controlled test accounts.
- Backend: SANAD Appwrite project only.
- Preview: separate preview deployment or branch-specific URL where available.
- Production: current Render URL remains unchanged until promotion is approved.

## Required test accounts
- Requester student.
- Helper student.
- Moderator.
- Owner/admin (role granted and verified server-side).
Use synthetic data only. Never place real student emails or private conversations in public fixtures.

## Functional acceptance tests
### Authentication and profiles
- Sign-up, sign-in, sign-out and session restoration.
- Duplicate email and invalid password errors are understandable.
- Profile create/update; public profile excludes email.
- Locale preference persists and changes both copy and layout direction.

### Help request lifecycle
- Authenticated student creates a valid request.
- Required subject/topic/description validation works.
- Free, budget and negotiable choices are clear.
- Public request share page shows only approved public fields.
- Helper submits an offer; requester accepts/declines.
- Status transitions are valid and auditable.
- No payment is collected or held by SANAD.

### Messages and communities
- Only participants can read a private conversation.
- Non-participants cannot read messages by guessing IDs.
- Block prevents new messages and report creates a moderation case.
- Group invite links can be revoked; private groups are not publicly enumerable.

### Credits
- Eligible event grants at most one credit entry (idempotency).
- Repeated or self-referral events do not grant extra credits.
- Daily/weekly caps are enforced server-side.
- User cannot edit their own balance or ledger.
- Redemption only succeeds against an available benefit.

### Sharing
- WhatsApp/Telegram/Facebook share links open the correct canonical URL.
- Shared page works without app installation.
- No contacts are uploaded or messaged automatically.
- Android App Link opens the corresponding in-app screen when installed.

### Android
- Build succeeds from a clean checkout.
- App launches on supported Android API levels.
- System Back closes dialogs, returns to previous screen, and does not unexpectedly exit.
- Keyboard, edge-to-edge layout, status/navigation bars and safe areas work.
- Arabic RTL and English LTR pass screen-by-screen checks.
- Low-connectivity and offline states are explicit; unsent content is never shown as sent.
- App resumes safely after process death and network interruption.

### Privacy, safety and accessibility
- Report, block, account deletion and privacy information are reachable.
- Text scaling, contrast, screen reader labels and touch targets are usable.
- Moderation actions require server authorization.
- Public content is escaped and validated; upload limits and file-type validation apply when uploads are introduced.

## Release blockers
- Missing Appwrite platform/CORS configuration.
- Any public exposure of email, private messages or secret credentials.
- Client-side-only admin authorization.
- No working report/block path.
- Failed auth, request creation, offer acceptance or private-message access tests.
- Broken Arabic/English navigation or Android system Back behavior.
- Legal classification and required local approvals have not been checked for the planned public service.

## Pilot exit criteria
Use a small invited pilot. Record real task completion, response times, retention, abuse reports and operating cost. Do not announce a public launch based only on a successful build.
