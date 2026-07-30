# MoneyLeak AI — QA Audit Report (Phase 6)

Inspection-only audit of every screen under `feature/`, the nav graph (`MoneyLeakScreens.kt`), and the theme system (`ui/theme/`). No code was modified. Findings are based on static reading of the source, not on-device execution.

---

## 1. Prioritized Bug Report

### 🔴 High

| # | File:Line | Issue | Repro / Impact |
|---|---|---|---|
| H1 | `feature/expense/presentation/AddExpenseViewModel.kt:125` | `saveExpense()` always writes `sourceHash = null`, even when editing an existing SMS-imported expense. | Scan SMS → get an SMS-sourced expense → tap the "Review" chip (`ExpenseListScreen.kt:412-413`) to recategorize → save. The dedupe hash is wiped. Re-running the SMS scanner (`DuplicateChecker.isDuplicate`, keyed on `sourceHash`) will no longer recognize the original message and will **re-import it as a duplicate expense**. This directly undermines the "Duplicates" counter the SMS scanner screen displays. |
| H2 | `feature/expense/presentation/AddExpenseViewModel.kt:73` | Loading an expense for edit does `(expense.amountPaise / 100).toString()` — integer division truncates paise. | `SmsParser.kt` (amountRegex `\.[0-9]{1,2}`, `toPaise()`) confirms SMS-parsed amounts can carry paise (e.g. ₹1,250.50 → 125050 paise). Editing such an expense shows "1250" in the amount field; saving without touching the amount field silently rewrites it to ₹1,250.00 — a **silent, permanent data loss** of the paise component. |
| H3 | `ui/theme/Color.kt:72` | `MoneyLeakDarkColorScheme.primaryContainer = Color(0xFF00504544)` — a 10-hex-digit literal (every sibling role in the same block uses 8 digits, e.g. line 73 `onPrimaryContainer = Color(0xFFA3F2E4)`). | Compose's `Color(Long)` keeps only the low 32 bits, so this literal resolves to alpha `0x00` (fully transparent), red `0x50`, green `0x45`, blue `0x44`. Any surface using `colorScheme.primaryContainer` as a background in the **static dark theme** (devices on API < 31, or `dynamicColor = false`) — e.g. `EmptyState`'s icon bubble, `ProfileAvatar`'s circle — renders invisible/see-through instead of a solid tint. |

### 🟡 Medium

| # | File:Line | Issue |
|---|---|---|
| M1 | `feature/settings/presentation/SettingsScreen.kt:122,124,126` | "Export monthly report", "Manage categories", and "Privacy and data controls" rows render with a chevron (implying navigation) but pass no `onClick` (defaults to a no-op). Tapping them does nothing — dead UI that looks actionable. |
| M2 | `feature/expense/presentation/ExpenseListViewModel.kt:196-203` | `applyQuickCategory()` is defined but has no caller anywhere in the codebase — either dead code or an unfinished "tap a Dashboard category tile to filter Transactions" feature. |
| M3 | `feature/sms/presentation/SmsScannerScreen.kt:53-57` | `hasPermission` is read once via `remember { ... }` at first composition and never rechecked (no lifecycle observer). If the user changes the READ_SMS permission from system Settings and returns without the screen fully recreating, the displayed state/button can go stale. |

### 🟢 Low

| # | File:Line | Issue |
|---|---|---|
| L1 | `feature/category/presentation/CategoryListScreen.kt` (whole file) | Read-only list — no add/edit/delete UI for custom categories, despite Budget's "Categories" button implying management. |
| L2 | `feature/expense/presentation/ExpenseListViewModel.kt:267-283` | `TransactionWeekFilter.toDateRange()` sets `Calendar.DAY_OF_WEEK = MONDAY` to find week boundaries — a known Java `Calendar` edge case near the boundary day depending on locale/`firstDayOfWeek`. Recommend an explicit device test starting on a Sunday for "This week"/"Last week". |
| L3 | `feature/settings/presentation/SettingsScreen.kt:392-417` (`SettingsAction`) | Row height ≈ 40dp (24dp icon + 8dp×2 padding), under the app's own `MinTouchTarget = 48.dp` (`Spacing.kt:28`) — narrow tap target on a primary settings-navigation list. |
| L4 | `ui/screens/MoneyLeakScreens.kt` (`MonthlyInsightScreen`) | One of five bottom-nav tabs is a permanent "coming soon" placeholder. Functionally fine, but worth a product call on whether to ship a visibly empty tab. |

---

## 2. Test Case Matrix

### Expenses (Add / Edit / List / Delete)
- Add expense: valid amount saves; amount `0`/blank/non-numeric is rejected (`AddExpenseViewModel.kt:109`).
- **Edit an SMS-sourced expense → verify source badge stays "SMS" after save (currently fails, see H1).**
- **Edit an expense with paise (e.g. ₹99.99) → verify amount is preserved (currently fails, see H2).**
- Delete expense: confirm dialog blocks dismiss while `isDeleting` (`ExpenseListScreen.kt:481`); confirm failure path surfaces `errorMessage` and doesn't leave the dialog stuck.
- Filter combinations (month + category + payment + source + search + review-only) combine correctly and `Clear filters` resets all of them (`hasActiveFilters`).
- Empty list vs. "no results for filters" show distinct copy and actions (`ExpenseListScreen.kt:118-135`) — verified present.
- Uncategorized expense shows "Review" chip; tapping opens edit pre-filled.

### Dashboard
- Loading → content → error crossfade states render correctly (`DashboardScreen.kt:57-63`).
- Empty month (no expenses) shows both category and recent-transaction empty states independently.
- Greeting correctly falls back to "there" for a blank name (`HomeGreeting`).
- Balance/leak math reflects Room data changes live (Flow-backed, no manual refresh needed).

### Categories
- List renders default + custom categories with correct icon/color mapping (`categoryIconFor`, `categoryColor`).
- Empty state shown when no categories are seeded.
- **No way to create/edit a category from the UI (L1)** — confirm this is intentional for v1.

### Budgets
- Add budget: category required, limit must be `> 0` (enforced in `AddBudgetUseCase.require`, surfaces via caught exception — works, but only server-side/domain-validated, not pre-checked client-side).
- Budget list: alert coloring matches `Safe`/`NearLimit`/`Exceeded` thresholds; progress bar clamps at 100% (`percentageUsed.coerceIn(0f,1f)`).
- Budget with 0 spend renders 0% without divide-by-zero (guarded in `GetBudgetsUseCase.kt:33`).

### Authentication
- Basic sign-up: all five fields validated with specific error messages (`LoginViewModel.signUpWithBasicDetails`).
- Google sign-in: silent-account retry → full picker fallback → cancellation surfaces "Google sign-in was cancelled."
- Missing `default_web_client_id` resource surfaces a config error instead of crashing (`GoogleAuthService.resolveWebClientId`).
- Logout ("Delete profile"): confirm dialog → Firebase sign-out + Credential Manager clear → local profile wiped → auto-redirect to Login (`MoneyLeakScreens.kt:106-118`) — verified wired correctly.
- Re-login with a **different** Google account on the same device: expenses/budgets from the previous account remain visible (no per-account data scoping in Room) — confirm this is accepted behavior for v1, not a bug per se, but a real user-facing surprise if devices are shared.

### Navigation
- Bottom bar only shows top-level destinations (`showInBottomBar`); forms/detail screens get the back-arrow top bar instead — verified correct split.
- Deep-linkless edit route `edit_expense/{expenseId}` — confirm invalid/non-numeric id doesn't crash (`AddExpenseViewModel`: `toLongOrNull()?.takeIf { it > 0 }` guards this — safe, shows "Expense was not found").
- Session drop mid-navigation (e.g., profile deleted from another flow) force-navigates to Login (`LaunchedEffect(isSignedIn, currentRoute)`), popping the whole back stack — verify no crash from popping while a dialog is open on the current screen.

### Offline mode
- All Room-backed screens (Dashboard, Expenses, Budgets, Categories) are fully offline — no network calls in their view models.
- Google Sign-In requires network; verify `FirebaseNetworkException` surfaces a readable message rather than a raw stack trace (currently falls through to `error.message ?: "Unable to sign in with Google"` — acceptable but not always human-friendly).
- SMS scanning is on-device only (`SmsScanWorker`) — no network dependency, works offline.

### Rotation / config change
- All list/detail screens hoist state to `ViewModel`/`StateFlow` — verified survives rotation (Dashboard, Expenses, Budgets, Categories, Settings, Add/Edit Expense, Add Budget, SMS Scanner via WorkManager-observed flow).
- Local-only UI state that is *not* `rememberSaveable` (would reset on rotation, not on process death): `showDatePicker` (`AddExpenseScreen.kt:60`), `showDeleteProfileDialog` (`SettingsScreen.kt:145`), `expanded` in `DropdownButton` (`ExpenseListScreen.kt:328`), `menuExpanded` (`ExpenseListScreen.kt:398`). These are transient UI-only flags (safe to lose on rotation since Compose typically survives simple rotation via `rememberSaveable`-free `remember` unless the Activity is destroyed) — recommend a manual rotate-while-dialog-open test since `remember` alone does **not** survive process death, only `rememberSaveable` does.

### Dark mode
- Confirmed a real, hand-tuned `darkColorScheme` (not just system default) with matching `extendedColors` (success/warning/category colors) — `Color.kt`.
- **`primaryContainer` is broken in dark mode (H3)** — verify visually on an API < 31 device or with dynamic color disabled.
- Category tint colors (`categoryFood`, etc.) all have distinct dark variants — no obvious clashes on the dark background.

### Empty states
- Dashboard, Expenses, Budgets, Categories all have explicit `EmptyState` usage with distinct copy — confirmed present for each.
- Expenses distinguishes "no data at all" vs. "no results for active filters" with different title/message/action (`ExpenseListScreen.kt:122-133`) — good pattern, verify visually.

### Error states
- Dashboard: Flow `.catch` → `errorMessage` → `FullScreenError` with no retry action wired (`onRetry` param exists on `FullScreenError` but `DashboardScreen` never passes it) — user has no in-UI way to retry a dashboard load failure besides leaving/returning to the tab. Minor UX gap, not filed as a numbered bug since it's a missing enhancement rather than a defect.
- Add Expense / Add Budget / Login / Settings all use `runCatching` + `InlineErrorBanner` consistently — no swallowed-exception paths found in the presentation layer.

---

## 3. UI Inconsistencies
- Confirmed the app consistently pulls spacing/typography/shape from `MaterialTheme.spacing` / `.typography` / `.shapes` tokens — no hardcoded dp literals found in the screens reviewed (aside from a few one-off `4.dp`/`6.dp` spacer tweaks, e.g. `DashboardScreen.kt:122`, which are cosmetic and not token violations).
- Settings' three dead rows (M1) visually match the fully-functional "Scan SMS expenses" row directly above them, with no visual cue (disabled styling, "Coming soon" label) distinguishing working vs. non-working actions.

## 4. Performance
- No blocking I/O found on the main thread in any reviewed ViewModel — Room/DataStore access is all `Flow`/`suspend`-based.
- `ExpenseListViewModel.uiState` combines two independent `getExpensesUseCase` collections (filtered + full unfiltered list) on every filter change via `flatMapLatest`; for very large expense histories this re-queries Room on each keystroke of the search field (no debounce on `updateSearchQuery`). Not a bug, but a scaling watch-item if expense volume grows large.
- Category/payment "available" lists (`availableCategories`, `availablePaymentModes`, `availableMonths`) are recomputed from the *entire* unfiltered expense list on every emission — fine at current expected data volumes, worth revisiting if the table grows very large.

## 5. Accessibility
- `InlineErrorBanner`/`InlineSuccessBanner` correctly use `liveRegion = LiveRegionMode.Polite` for screen-reader announcements — good practice, confirmed present.
- Icon-only `IconButton`s consistently have `contentDescription` (e.g. "Transaction actions", "Add expense", "Back", "Dismiss").
- L3 (settings row touch target below the app's own 48dp minimum) is the only concrete touch-target violation found.
- No obvious color-contrast issues in the reviewed light/dark palettes beyond the H3 transparency bug.

---

**Scope note:** this is a static/read-only review; no emulator or device run was performed, so runtime-only issues (actual visual rendering, animation glitches, real device permission-dialog behavior) are not covered and should be verified manually against the test cases above.
