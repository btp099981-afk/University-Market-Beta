# SANAD by BILZAVO — Product Specification
Version: 0.1 (approved foundation)  
Status: implementation baseline, not a public-launch approval.

## F. Games, play and personalized discovery
SANAD should be enjoyable to revisit even when a student does not currently need help, without becoming a distracting or manipulative arcade.

### Games experience
- Add a dedicated Play destination and a compact Home discovery module.
- Begin with original, lightweight, offline-capable mini-games: medical term matching; medical word puzzles; memory pairs; general logic puzzles.
- Add educational clinical-reasoning rounds and anatomy/physiology activities in a later phase, using original or properly licensed assets.
- Games are educational entertainment, never diagnosis, clinical competency certification, or a substitute for supervised training.
- Optimize for low-end Android devices, low data use, short sessions, pause/restart and clear feedback.

### Personalization
- On first Play visit, optionally ask what each student enjoys; include Skip and allow edits later.
- Categories: medical quizzes, anatomy/physiology, clinical cases, word games, logic puzzles, memory games, casual non-medical games, multiplayer challenges.
- Let users choose round length, challenge level and solo/friend/group preferences.
- Recommend from explicit interests and voluntary recent play only; show a short reason for each recommendation.
- Include “Not interested”, “Show me less”, reset recommendations and disable-personalization controls.
- Never scrape contacts, infer sensitive traits, or infer academic weakness. Browsing all games must work without personalization.

### Social play and healthy engagement
- Friend and group challenges are later-phase features; do not show them until backend matchmaking and score validation work.
- Leaderboards are opt-in, pseudonymous and limited to chosen groups; no public ranking of academic ability.
- Use cosmetic badges only. No gambling, betting, loot boxes, pay-to-win, forced notifications, manipulative streak penalties, autoplay or ad-gated essential play.
- Optional rewarded ads, if ever introduced, must be clearly labeled, frequency-capped and never required to play.

### Games MVP and quality gates
- Phase 1: three real mini-games (medical term match, medical word puzzle, general memory/logic), interest selection and transparent preference-based recommendations.
- Every shipped game needs instructions, pause/restart, Arabic and English, correct RTL/LTR, offline support and an end-to-end test.
- Track only necessary events: starts, completions, voluntary ratings and recommendation hides/resets.
- Never ship a tile that leads to a placeholder or claims multiplayer before it exists.

## Product promise
SANAD helps students find and provide practical peer support: ask for help understanding a lesson, offer an explanation, study together, and connect respectfully. SANAD complements messaging networks such as WhatsApp; it does not try to replace them.

## Approved direction
- Visual direction: hybrid — professional learning utility + friendly social experience.
- Languages: Arabic and English from the first release; correct RTL/LTR layout and remembered language choice.
- Release priority: Android first, with a lightweight shareable web companion.
- Initial audience: health-science students in Sudan; design data structures so additional faculties and countries can be added later.
- Ownership: SANAD by BILZAVO, independent from Clinova.
- Clinova remains the destination for structured medical lessons, references, assessments and products. SANAD owns peer help, study groups, requests and peer connection.
- Basic participation is free.
- Help requests may be free or optionally paid by agreement between the student and helper. In the first release SANAD does not collect, hold, transfer, escrow or guarantee payments.
- SANAD Credits are non-cash reward points. They are not deposits, money, transferable value or withdrawable balance.

## User roles
1. Student/requester: creates a help request, receives offers, chooses a helper, schedules a session and reviews the outcome.
2. Helper: publishes subjects/skills, availability and optional indicative price; responds to requests; marks work complete.
3. Community member: asks and answers public questions, joins study groups, shares useful original resources.
4. Moderator: reviews reports and content within assigned scope.
5. Owner/admin: manages moderation, configuration, reports and operational metrics. Admin privileges must be enforced server-side, never by a client-side user ID check.

## Primary navigation
- Home
- Get Help
- Offer Help
- Communities
- Messages
- Credits
- Profile

Navigation must remain compact on phones. Android system Back must close modal/screen layers first, then navigate to the prior app screen, then exit only from the root screen with confirmation where appropriate.

## MVP user journeys
### A. Request help
1. Sign in.
2. Choose faculty/specialty, subject and topic.
3. Describe the specific learning difficulty.
4. Choose: free help requested, or optional budget range / negotiable.
5. Choose one-to-one or group help, preferred time and online/in-person preference.
6. Publish a shareable request page.
7. Receive helper offers with profile, experience claims, availability and proposed terms.
8. Select an offer and confirm the arrangement.
9. Mark complete and optionally rate/report.

No payment checkout, wallet or payment custody in MVP. If users arrange payment independently, SANAD must clearly state that it does not process or guarantee it.

### B. Offer help
1. Complete a helper profile and subjects they can explain.
2. Choose volunteer, paid-by-agreement, or both.
3. Set availability and an indicative fee if applicable.
4. Receive offers/requests and accept or decline.
5. Complete the session and request feedback.

### C. Community learning
- Public questions and answers with subject tags.
- Study groups with invite links and a clear group purpose.
- Useful original notes/resources, subject to moderation and copyright rules.
- Direct messages only between authenticated users, with block/report controls.

### D. Sharing and growth
- Every public request, helper profile and public group has a canonical share URL.
- Share sheet / copy link / WhatsApp share link / Telegram share link / Facebook share link.
- Shared pages show useful preview metadata and can be viewed on mobile web without installing the app.
- If the app is installed, verified app links should open the matching screen; otherwise the web page remains usable.
- No contact-book scraping, bulk invitations, automatic messages, or reward for unverified invite spam.

### E. Credits
- Reward only meaningful, verified activity (accepted answer, completed help, successful group activity, verified active referral, eligible optional rewarded ad).
- Show pending/earned/spent/expired entries in a ledger.
- Credits cannot be bought, sold, transferred, withdrawn or described as cash.
- Redemption only for clearly defined platform benefits and only when the benefit is actually available (e.g. volunteer-provided slots or genuinely funded sessions).
- Configure daily/weekly caps, duplicate detection, rate limits and manual reversal for abuse.
- No promise of a free paid helper session without confirmed helper capacity and funding.

## Android and web requirements
- Android-first app with native platform behavior, share sheet, system back handling, app links, push notifications when configured, and safe offline cache.
- Companion web app for public share pages, registration and core request flows.
- Low-bandwidth mode: compact payloads, lazy media, pagination, retry states and no autoplay.
- Offline support: cache app shell and previously opened public content; queue safe drafts locally; do not pretend a request/message was sent until server confirmation. Sensitive private messages must not be cached on shared devices by default.
- Arabic/English localization from day one. No mixed-direction layouts, hard-coded untranslated controls, or text embedded in images.
- Accessibility: readable contrast, scalable text, screen-reader labels, touch targets and keyboard navigation on web.

## Trust, safety and moderation
- Report and block users; report requests, answers, messages and groups.
- Community guidelines prohibit harassment, impersonation, scams, exam cheating, selling leaked exams, plagiarism and unsafe medical advice presented as diagnosis.
- Educational help is not clinical advice or a substitute for a qualified clinician.
- Provide account deletion and privacy contact route.
- Public profiles must not expose email, phone, private messages or sensitive personal data.
- Verify any claimed credentials before displaying a verified badge; otherwise label them as self-reported.
- Rate limits, spam controls, suspicious-account review and audit logs.
- Admin actions and role checks must be server-side.

## Explicitly out of MVP
- SANAD wallet, stored value, escrow, payment gateway or money transfer.
- Mandatory subscription or paywall for basic learning support.
- Complex advertising network or revenue forecasts based on unverified ad impressions.
- AI tutors/bots.
- Certificates or claims of academic accreditation.
- Clinova course/library duplication.
- Automatic contact imports or mass messaging.

## Success measures for the pilot
Measure, do not assume:
- completed help requests / published help requests;
- time to first useful offer;
- share-link visits that become registered and active users;
- 7-day and 30-day returning users;
- helper response and completion rates;
- report rate, block rate and moderation response time;
- cost per active user and infrastructure usage.
Do not use raw signups or vanity invite counts as proof of product-market fit.
