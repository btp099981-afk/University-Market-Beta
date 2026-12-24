# SANAD — Technical Architecture
Version: 0.1  
Repository: btp099981-afk/University-Market-Beta  
Current web host: Render Static Site, sanad-student-support  
Current backend: independent Appwrite Cloud project `sanad` (Frankfurt), database `sanad_main`.

## Non-negotiable separation
SANAD and Clinova must remain separate products:
- Separate Git repository/project configuration where practical.
- Separate Appwrite project, database, authentication users, storage and permissions.
- Never point SANAD to Clinova's Supabase project or reuse Clinova user records.
- Clinova links are outbound handoffs only; do not copy Clinova lessons, tests, products or private data.

## Current verified baseline (2026-12-24)
- Git repository: `btp099981-afk/University-Market-Beta`, default branch `main`.
- Render service: `sanad-student-support`, static site, branch `main`, publish path `.`.
- Live URL: https://sanad-student-support.onrender.com
- Appwrite project: `sanad`, project ID `6b2965640034b68015de`, region `fra`.
- TablesDB database: `sanad_main`.
- Existing tables: `profiles`, `questions`, `answers`, `messages`.
- Existing client uses Appwrite Web SDK 30.1.0, endpoint `https://fra.cloud.appwrite.io/v1`.
- Existing site README notes the Render hostname must be added to Appwrite Platforms for CORS before hosted auth/data flows can be considered verified.
- Existing UI is a single `index.html`; it is a prototype, not a complete Android app.

## Target architecture
### Android client
Preferred direction: a maintainable Android application (Kotlin + Jetpack Compose) that talks to the same documented backend contracts as the web companion. Use native Android navigation/back behavior, Android share sheet, App Links, notifications, secure token/session handling and controlled offline cache. Do not ship a WebView wrapper and call it a native app.

### Web companion
Keep public share pages fast and crawlable. The web app should support the same core journeys, responsive layout, localization and Appwrite data access. Public share pages must not expose private user information.

### Backend
Use the existing independent Appwrite project for identity and data during the pilot, subject to a security/schema review. Client SDKs may only perform actions permitted by row/table permissions. Any privileged moderation, role assignment, credit issuance/reversal or sensitive workflow must use a server-side Appwrite Function with narrowly scoped credentials. Never ship API keys or server secrets in browser or Android code.

### Suggested domain model (incremental; do not create tables until reviewed)
- profiles: user_id, display_name, locale, faculty, specialty, university (optional), study_year (optional), bio, helper_status, created/updated timestamps.
- help_requests: requester_id, title/topic, subject, description, help_mode (free / budget / negotiable), budget_min/max (optional), format (one_to_one/group), status, preferred_time, public_slug, created_at.
- help_offers: request_id, helper_id, message, proposed_mode, proposed_price (optional), availability, status, created_at.
- sessions: request_id, requester_id, helper_id, agreed_summary, scheduled_at, completion_status, review_status. No payment processing fields in MVP.
- groups: owner_id, name, description, subject, visibility, invite_code, status.
- group_members: group_id, user_id, role, joined_at, status.
- messages: sender_id, receiver_id, body, created_at, is_read; strict participant row permissions.
- reports: reporter_id, target_type, target_id, reason, details, status, moderator_id, resolution, created_at.
- blocks: blocker_id, blocked_id, created_at.
- credit_ledger: user_id, event_type, amount, status, reference_id, idempotency_key, created_at, expires_at; append-only to clients.
- share_events: resource_type, resource_id, anonymous_visit_id, referrer, converted_user_id, created_at; privacy-aware aggregate tracking.
- audit_events: actor_id, action, target_type, target_id, metadata_minimized, created_at.

## Security rules
- Public reads only for intentionally public fields/resources.
- Row-level permissions for private messages, drafts, offers and user-specific ledger entries.
- Never rely on a hidden UI element as authorization.
- The current prototype contains a client-side owner ID check for showing the admin view; replace it with server-authorized roles before any admin operations are enabled.
- Validate all input server-side; escape output; rate-limit auth, posting, messaging and credit-triggering actions.
- Do not store email in public profile rows.
- Use Appwrite platform allow-list/CORS for approved production and preview domains.
- Keep secrets in server-side Function variables only.
- Add abuse/report handling before opening direct messages broadly.

## Release approach
1. Keep current Render prototype available; do not replace its production branch until a tested release is approved.
2. Work on branch `feature/sanad-android-first-foundation`.
3. Implement and test web/API contracts in small increments.
4. Build Android client against a staging/test environment or controlled test records; never test by modifying unrelated Clinova data.
5. Add CI checks for HTML/JS linting, schema consistency, localization completeness, Android unit tests and build.
6. Promote via reviewed pull request and a separate release tag; deploy only after smoke tests.

## Dependencies and cost guardrails
- Prefer existing free/low-cost capacity for pilot.
- Monitor Appwrite quotas, storage, bandwidth and function execution before adding media-heavy features.
- No new paid service, paid database plan, payment provider or advertising vendor without explicit review and cost approval.
