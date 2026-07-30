# Play Store Listing Assets — MoneyLeak AI (Phase 8)

Written strictly from verified, currently-working app functionality (cross-checked against the QA audit and Play Policy audit from Phases 4/6). Two features exist in code but are **not marketed here** because they don't actually deliver what a user would expect from the words:
- **"Insights" tab** — confirmed a permanent "coming soon" placeholder (QA finding L4). Not mentioned as a feature.
- **Custom categories** — the Categories screen is read-only in the current build (QA finding L1); users can't create/edit categories yet. Copy below says "organize spending by category," not "create custom categories."
- **"Budget alerts" / "Weekly digest" toggles** — these exist in Settings but don't currently send any system notification (Play Policy audit confirmed no notification permission and no code that posts one). Copy avoids promising "get notified" / "push alerts" and instead describes the real, in-app alert coloring (Safe/Near limit/Exceeded).
- **Currency** — hardcoded to INR throughout; copy targets an Indian audience and doesn't claim multi-currency support.

---

## App Title
*(Play Store limit: 30 characters)*

**MoneyLeak AI: Expense Tracker** (29 chars)

Alternates if you want to A/B test:
- "MoneyLeak AI - Budget & SMS" (27 chars) — leads with the SMS auto-detection hook
- "MoneyLeak AI" (12 chars) — brand-only, if you'd rather rely on the short description for keywords

## Short Description
*(Play Store limit: 80 characters)*

**Track expenses, set budgets, and stop money leaks — auto-detects bank SMS.** (77 chars)

Alternate: **Expense tracker with budgets, categories, and automatic bank SMS detection.** (79 chars)

## Long Description
*(Play Store limit: 4000 characters)*

```
Stop wondering where your money went. MoneyLeak AI tracks every rupee you spend, shows you exactly where your "money leaks" are happening, and helps you stay inside your budget — automatically, if you want.

WHY MONEYLEAK AI

Most expense trackers make you type in every single transaction by hand. MoneyLeak AI can automatically detect bank and UPI debit messages from your SMS inbox and turn them into ready-to-review expenses — you just confirm the category. Prefer to enter things yourself? That works perfectly too.

KEY FEATURES

📊 Smart Dashboard
See your monthly income, total spend, and "leak" amount at a glance, with a clear breakdown by category and your most recent transactions — all in one home screen.

💸 Fast Expense Logging
Add an expense in seconds: merchant, category, amount, payment mode, and date. Edit or delete anytime.

🔍 Automatic Bank SMS Detection (optional)
Turn on SMS scanning and MoneyLeak AI reads your bank/UPI debit messages, filters out OTPs and promotional texts automatically, and pre-fills the expense for you to review. Nothing sensitive is ever stored — only the transaction details you'd have entered yourself.

📅 Budgets That Keep You Honest
Set a monthly limit per category and watch a clear progress indicator move from Safe to Near Limit to Exceeded as you spend.

🗂️ Organized by Category
Every expense is tagged with a category so you can see exactly where your money goes.

🔎 Powerful Transaction Search & Filters
Filter your transaction history by month, week, category, payment mode, or source, or search by merchant — find any past expense in seconds.

🔐 Sign In Your Way
Continue with Google for a one-tap setup, or create a local profile manually. Sign out and back in without losing a thing — your expenses, budgets, and profile are all still there when you return.

🌙 Light & Dark Mode
A clean interface that looks good day or night, with a hand-tuned dark theme.

📴 Works Fully Offline
Your data lives on your device. Add, edit, browse, and budget with no internet connection required.

YOUR DATA, YOUR DEVICE
Your financial data is stored locally on your device — not on some company's server. See our Privacy Policy for full details on exactly what's collected and why.

Download MoneyLeak AI today and start plugging your money leaks.
```
*(Character count: ~1,850 of 4,000 — plenty of headroom if you want to add more before submission.)*

## Keywords (for ASO research / iOS keyword field / natural inclusion in copy)
expense tracker, budget tracker, money manager, personal finance app, SMS expense tracker, UPI expense tracker, bank SMS reader, budget planner, spending tracker, expense manager India, money leak, daily expense tracker, monthly budget app, transaction tracker, finance tracker India, expense categorization, offline expense tracker, Google sign in expense app

*(Note: Google Play does not have a dedicated "keywords" metadata field like Apple's App Store — ranking comes from title + short/long description text. Weave the above naturally into those fields rather than stuffing them as a list. The Apple App Store keyword field, if you ever ship iOS, has a 100-character limit — prioritize the top 8–10 terms above for that.)*

## Feature Graphic Ideas
*(Play Store requirement: 1024×500 px, no transparency)*

1. **"Stop the leak" hero** — App name/logo left-aligned, right side shows a stylized tap/faucet with a rupee coin "leaking" into a jar labeled with a percentage saved — visualizes the "MoneyLeak" brand concept directly.
2. **Dashboard hero shot** — A cropped/angled screenshot of the actual Dashboard screen (balance card + stat tiles) on a phone mockup, with the tagline "Track. Budget. Stop the leaks." overlaid.
3. **Before/after split** — Left half: a messy pile of paper receipts / SMS texts (illustration). Right half: the clean Dashboard screen. Visually sells the "SMS auto-detection saves you data entry" pitch without overselling it.
4. **Three-tile feature strip** — Three simple icons in a row (SMS bubble → Budget gauge → Dashboard chart) each with a 2-3 word label, brand color background matching the app's teal theme (`TealPrimary` in `Color.kt`).

## Screenshot Captions
*(Play Store: up to 8 screenshots recommended; captions below match real, working screens only)*

1. **Dashboard** — "See your income, spend, and money leaks at a glance"
2. **Add Expense** — "Log an expense in seconds"
3. **SMS Scanner** — "Auto-detect bank SMS — no typing required"
4. **Budgets** — "Set monthly limits and watch your progress"
5. **Transaction List (with filters open)** — "Search and filter every transaction instantly"
6. **Settings / Profile card** — "Your profile, your photo, your data — always on your device"
7. **Dark mode Dashboard** — "Looks just as good at night"
8. **Login screen** — "Sign in with Google in one tap, or set up manually"

## Release Notes
*(For the v1.0 initial release — "What's new" section)*

```
Welcome to MoneyLeak AI 🎉

This first release includes:
• A smart dashboard showing your income, spend, and money leaks
• Fast manual expense logging with categories and payment modes
• Optional automatic bank/UPI SMS detection — review and confirm, we never store the raw message
• Monthly budgets per category with clear progress tracking
• Powerful search and filters across your transaction history
• Sign in with Google or set up a local profile
• Sign out without losing your data — sign back in and everything's right where you left it
• Light and dark mode support
• Fully offline — your data stays on your device

Thanks for trying MoneyLeak AI. We'd love your feedback!
```

*(Template for future updates — keep entries factual and tied to actual shipped changes, not aspirational ones):*
```
What's new in vX.X:
• [Feature/fix — one line, plain language, what the user gets out of it]
• [Feature/fix]
• Bug fixes and performance improvements
```

## Promotional Text
*(Not a native Google Play field, but useful for social posts, the "Promo text" field on some regional stores, or press outreach)*

**Primary (Twitter/X, Instagram bio length ~100 chars):**
"Your bank texts you every time you spend. MoneyLeak AI turns those texts into a budget — automatically."

**Short (ad headline, ~40 chars):**
"Stop guessing where your money went."

**Medium (App Store "promotional text" field, ~170 chars, editable without a new build if you ever ship iOS):**
"MoneyLeak AI reads your bank SMS, auto-logs your spending, and shows exactly where your money leaks — all stored privately on your device, fully offline."

---
*All copy above is written to be accurate to the app as it currently functions. If you remove SMS scanning (per the Phase 4 recommendation) or ship category management/notifications later, the sections marked in the header note will need a corresponding rewrite — flag it and I'll update this file.*
