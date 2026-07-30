# MoneyLeak AI — UI/UX Redesign Report

Scope: a full Material 3 redesign of every screen in the app, a shared design-system/component layer, edge-to-edge + dynamic color + dark theme support, navigation/animation polish, and targeted UX fixes. All business logic (Room, use cases, SMS parsing, ViewModels' state machines) is untouched. Verified with `gradlew compileDebugKotlin` (clean, zero warnings) and `gradlew testDebugUnitTest` (all existing unit tests pass) after the change — see §9.

---

## 1. Summary of changes by file

### New files (design system & shared components)

| File | Purpose |
|---|---|
| `ui/theme/Color.kt` | Full M3 light/dark `ColorScheme` (teal brand seed) + an `MoneyLeakExtendedColors` set (success/warning roles, fixed per-category accents) for the roles M3 doesn't define. |
| `ui/theme/Type.kt` | Complete M3 type scale (`displayLarge` → `labelSmall`) on the system font, replacing the previous default `Typography()`. |
| `ui/theme/Shape.kt` | M3 default corner-radius scale (4/8/12/16/28dp), replacing ad-hoc `RoundedCornerShape(Ndp)` literals scattered per screen. |
| `ui/theme/Spacing.kt` | 8dp spacing system (`xs`/`sm`/`md`/`lg`/`xl`/`xxl` + semantic aliases) exposed via `MaterialTheme.spacing`. |
| `ui/theme/Motion.kt` | Shared animation duration/easing tokens (M3 motion guidance) instead of magic numbers per screen. |
| `ui/theme/Theme.kt` (rewritten) | Dynamic color (Android 12+) with static-teal fallback, dark theme, publishes spacing/extended colors via `MaterialTheme.spacing` / `MaterialTheme.extendedColors`. |
| `ui/components/Cards.kt` | `MoneyLeakCard`, `SectionHeader`, `StatTile` — the base building blocks every screen now shares instead of six near-identical private `SectionCard`/`MetricCard` composables. |
| `ui/components/StateComponents.kt` | `FullScreenLoading`, `FullScreenError`, `EmptyState`, `InlineErrorBanner`, `InlineSuccessBanner` — consistent loading/empty/error/success UI with built-in enter/exit animation and screen-reader live-region announcements. |
| `ui/components/CategoryVisuals.kt` | Single source of truth for category color **and** icon (fixes a bug — see §3). |
| `ui/components/Avatar.kt` | Shared `ProfileAvatar` + initials logic (top bar and Settings previously each had their own copy). |
| `ui/components/Formatting.kt` | Shared currency/date formatting (`toInrCurrency`, `toShortDate`, `toDayKey`, `monthKeyToLabel`, …) — five screens had each redeclared their own copy. |
| `UI_UX_REDESIGN_REPORT.md` | This document. |

### Modified files

| File | What changed | Screens affected |
|---|---|---|
| `MainActivity.kt` | `enableEdgeToEdge()` added. | All |
| `res/values/themes.xml` | Hardcoded status/nav bar colors removed; transparent system bars so Compose theme controls contrast. | All |
| `ui/screens/MoneyLeakScreens.kt` | Full rewrite: nav host now uses real `TopAppBar`/contextual back-arrow bar, bottom bar only shows on true tab destinations, screen transition animations added, all dead code removed (see §3), `SettingsScreen` moved out to its proper feature package. | Global shell, all screens |
| `feature/auth/presentation/LoginScreen.kt` | Redesigned form, loading-button pattern, shared error banner, keyboard IME actions, `imePadding()`. | Login |
| `feature/dashboard/presentation/DashboardScreen.kt` | Themed hero card, shared empty/loading/error states, list-item animations, shared category visuals. | Dashboard |
| `feature/expense/presentation/ExpenseListScreen.kt` | Themed summary card, shared empty/error state, list-item animation, de-duplicated formatting/category logic. | Transactions |
| `feature/expense/presentation/AddExpenseScreen.kt` | Removed redundant Cancel button (top bar back arrow now covers it), loading-button pattern, removed unnecessary custom text-field color override. | Add/Edit expense |
| `feature/budget/presentation/BudgetScreen.kt` | Themed header, shared empty state (replacing a ~50-line bespoke illustration), theme-driven alert colors. | Budget |
| `feature/budget/presentation/AddBudgetScreen.kt` | Removed redundant Cancel button, category chips now wrap in a compact `FlowRow` instead of one full-width row per category, loading-button pattern. | Add budget |
| `feature/category/presentation/CategoryListScreen.kt` | Shared empty state, **actual category icons now render** (bug fix, see §3), shared color helper. | Categories |
| `feature/sms/presentation/SmsScannerScreen.kt` | Removed redundant in-card Back button, colored permission-status badge, indeterminate progress bar while scanning, privacy notice restructured as a proper info row. | SMS scanner |
| `feature/settings/presentation/SettingsScreen.kt` (new location) | Moved out of `ui/screens/`; profile card uses shared banners/avatar; "Sign out" relabeled to **"Delete profile"** to match what the button actually does (see §3); action rows now have icons + chevrons. | Settings |
| `data/settings/DataStoreAppSettingsRepository.kt` | Implemented `setProfilePhotoUri` (was missing — see §3). | Settings (data layer) |

---

## 2. Per-change detail (what/why/before → after)

Format follows the requested "what was wrong / why changed / result" structure. Full diffs are in the files listed above; this section explains the reasoning.

**Bottom nav bar showing on full-screen forms.**
*Wrong:* `AddExpense`, `EditExpense`, `AddBudget`, `CategoryList`, and `SmsScanner` were all entries in the same enum used to decide "show chrome," so they rendered the same 5-tab bottom bar and profile top bar as the Home screen — a user filling in "Add expense" saw Home/Activity/Budget/Insights/Settings tabs competing for attention underneath a form.
*Why:* Violates M3 navigation guidance (forms/detail screens use a contextual app bar with an up affordance, not the primary tab bar) and wastes vertical space on small screens.
*Result:* Bottom bar now only renders for `showInBottomBar` destinations; everything else gets a `TopAppBar` with a back arrow (`MoneyLeakDetailTopBar`), and the redundant in-screen Cancel/Back buttons were removed since the back arrow now owns that action.

**Hardcoded hex colors everywhere.**
*Wrong:* Every screen hardcoded its own `Color(0xFF008577)`/`Color(0xFF0F766E)` etc. for "brand teal," meaning dark theme and Android 12+ dynamic color had **zero visible effect** on any card, hero banner, or button — the color scheme swap in `Theme.kt` was cosmetic only.
*Why:* This is the single biggest Material 3 compliance gap in the original app (see §6).
*Result:* Every screen now reads `MaterialTheme.colorScheme.primary/onPrimary/primaryContainer/...` (or the extended `success`/`warning` roles), so dark theme and dynamic color now actually reach every surface.

**Category icon shown as raw text.**
*Wrong:* `Category.icon` stores an icon key like `"restaurant"`, but `CategoryListScreen` printed that string verbatim as body text next to the category name — never rendered as an icon.
*Why:* Looked unfinished/buggy to any user opening the Categories screen.
*Result:* `categoryIconFor()` in `CategoryVisuals.kt` maps the stored key to a real `ImageVector`, rendered in the category's avatar circle.

**Category color/label inconsistency.**
*Wrong:* Dashboard, ExpenseList, and Budget each hardcoded their own category→color map, and they'd quietly drifted apart (e.g. ExpenseList's default fallback color `#475569` vs. Dashboard's `#607085`; "Groceries" vs. SMS `CategoryDetector`'s "Grocery" needed a coincidental double-branch in two of the three copies but not the third).
*Why:* Same category rendered a different color depending which screen you were on; a maintenance trap.
*Result:* One `categoryColor()` composable in `CategoryVisuals.kt`, backed by the theme's extended colors.

**"Sign out" button actually deletes the profile.**
*Wrong:* The Settings screen's destructive action was labeled "Sign out" but its handler (`deleteProfile()`) permanently wipes the local profile, city, income, and salary-day — a user tapping what looks like a reversible logout loses all their settings and has to fully re-onboard.
*Why:* Mislabeled destructive actions are a textbook dialog/button-copy UX defect (confirmed by the confirmation dialog itself, which already warned about permanent deletion — the button label just didn't match).
*Result:* Relabeled to **"Delete profile"** on both the button and it now reads consistently with the confirmation dialog. **No behavior changed** — same `onDeleteClick` → `viewModel.deleteProfile()` call as before. A dedicated non-destructive "sign out" is flagged as a follow-up in §8 since it needs a session/token concept that doesn't exist yet.

**Missing `AppSettingsRepository.setProfilePhotoUri` implementation.**
*Wrong:* The repository interface declared `setProfilePhotoUri(uri: String?)`, but the only implementing class never overrode it — a Kotlin abstract-member violation that would fail `compileDebugKotlin` outright.
*Why:* Found while verifying the build; left in place it would have blocked every other change in this redesign from compiling.
*Result:* Implemented using the same DataStore-key pattern as the sibling profile fields, wired into `observeSettings()`/`deleteProfile()`. (The photo itself still isn't rendered anywhere in the UI — no image-loading library is in the dependency list — flagged in §8.)

**Bespoke empty states duplicated per screen.**
*Wrong:* Budget had a ~50-line hand-drawn "illustration" (nested boxes simulating a receipt), ExpenseList had its own `EmptyExpenseCard`, Dashboard had its own `EmptyStateCard` — three different visual languages for the same concept.
*Why:* Inconsistent, and each one had to be maintained/re-themed separately.
*Result:* One `EmptyState(icon, title, message, actionLabel?, onAction?)` component used everywhere, each screen only supplying its own icon/copy.

**Dead code compiled into the app.**
*Wrong:* `ui/screens/MoneyLeakScreens.kt` contained four `Legacy*Screen` composables built entirely on hardcoded mock data, plus a `Subscription` nav destination/`SubscriptionScreen` that no button, tab, or link anywhere in the app ever navigated to.
*Why:* Unreachable code inflates the APK, and a future maintainer could easily mistake the `Legacy*` screens for something still in use.
*Result:* Removed entirely. (If Subscriptions tracking is wanted back, it's a new-feature request, not a redesign task — noted in §8.)

**Redundant "Cancel" buttons next to a back arrow.**
*Wrong:* Add Expense and Add Budget each had a `Cancel` + `Save` button row at the bottom **and**, because of the bottom-bar bug above, effectively no clear single dismissal affordance either.
*Why:* Once the top bar gained a proper back arrow, the bottom `Cancel` button became a redundant second way to do the same thing, adding visual clutter for one primary action (Save).
*Result:* Bottom action row is now a single full-width primary button; back arrow in the top bar is the one "leave this screen" affordance.

**Loading state was only a disabled button with static text.**
*Wrong:* Save/Sign-up buttons only swapped their label ("Save" → "Saving") and disabled themselves — no visual busy indicator.
*Why:* Weak feedback; a user can't tell at a glance whether their tap registered.
*Result:* Buttons now show a small `CircularProgressIndicator` inline next to the label while a save/sign-in is in flight (Login, Add Expense, Add Budget).

**Errors/success as plain colored text.**
*Wrong:* Error and success messages were a `Text(color = ...)` inline in the layout with no entrance animation and no assistive-tech signal that something changed.
*Why:* Easy to miss, and screen readers wouldn't reliably announce the change.
*Result:* `InlineErrorBanner`/`InlineSuccessBanner` — full-width containers with icon, themed color, animated fade/expand in and out, and `liveRegion = Polite` so TalkBack announces them.

---

## 3. UI Audit Report

| # | Finding | Severity | Resolution |
|---|---|---|---|
| 1 | Hardcoded brand colors on every screen, defeating dark theme and dynamic color | High | All screens moved to `MaterialTheme.colorScheme` / extended roles |
| 2 | Bottom nav + full top bar shown on modal/form screens | High | Contextual back-arrow app bar for non-tab destinations; bottom bar hidden |
| 3 | Category icon key rendered as raw text instead of an icon | Medium | `categoryIconFor()` renders a real icon |
| 4 | Category color mapping duplicated 3x with silent drift | Medium | Centralized in `CategoryVisuals.kt` |
| 5 | Four unreachable `Legacy*Screen` composables + orphaned `Subscription` route still compiled | Medium | Removed |
| 6 | `AppSettingsRepository.setProfilePhotoUri` unimplemented (compile-blocking) | High | Implemented |
| 7 | Three different bespoke empty-state layouts | Low | Unified `EmptyState` component |
| 8 | Currency/date formatting re-declared in 5 files | Low | Unified in `ui/components/Formatting.kt` |
| 9 | Deprecated (non-RTL-mirrored) icons (`ReceiptLong`, `HelpOutline`) used despite `android:supportsRtl="true"` | Low | Switched to `Icons.AutoMirrored.*` |
| 10 | Redundant Cancel button beside a (now-present) back arrow | Low | Removed; single primary action remains |
| 11 | Static system-bar colors baked into `themes.xml`, no edge-to-edge | Medium | `enableEdgeToEdge()` + transparent system bars |
| 12 | AssistChip used as a static label with a no-op `onClick` (Login's Google-config notice) | Low | Replaced with a plain info row; disabled chips (Settings/SMS) kept only where "disabled" is the correct semantic |

## 4. UX Improvement Report

- **Navigation hierarchy fixed**: tab destinations vs. detail/modal destinations are now visually and structurally distinct (bottom bar + branded top bar vs. back-arrow top bar only). This was the highest-impact fix in the pass.
- **Button placement**: every save/submit flow now has exactly one primary action at the bottom of the form; secondary "cancel" is via the system back arrow, matching platform convention.
- **Loading feedback**: inline spinners on Save/Sign-up buttons; a real indeterminate progress bar on the SMS scan screen instead of only a text-swap.
- **Error/success feedback**: unified, animated, screen-reader-friendly banners across Login, Settings, Add Expense, Add Budget, Expense list.
- **Empty states**: every list screen (Dashboard categories/recents, Transactions, Budget, Categories) now has a consistent icon + title + message + primary action, instead of three different visual patterns (one of which was a bare `Text`).
- **Forms**: Login now has proper IME actions (`Next`/`Done`) so the keyboard's own button chains between fields, plus `imePadding()` so the keyboard doesn't cover the lowest field.
- **Category picker density**: Add Budget's category chips were one-per-row (five categories = five full-width rows); now wrap in a compact `FlowRow`, consistent with how Add Expense already presented categories.
- **Copy accuracy**: "Sign out" → "Delete profile" so the button matches its own confirmation dialog and its actual effect.
- **Permission UX**: SMS scanner's privacy explanation now reads as an explanation card rather than a chip pretending to be a control; the permission-granted/not-granted state is a color-coded status badge instead of plain text.
- **List animations**: transaction rows, budget rows, category rows, and dashboard tiles now animate in/out and reflow (`Modifier.animateItem()`) when the underlying list changes (filter, delete, add) instead of popping instantly.

## 5. Performance Report

- **No unnecessary recomposition scopes introduced.** All new shared components (`MoneyLeakCard`, `StatTile`, `EmptyState`, banners) are stateless, taking only primitives/lambdas, so recomposition stays scoped to the call site exactly as before.
- **`MaterialTheme.spacing`/`MaterialTheme.extendedColors`** are `@ReadOnlyComposable` extension properties backed by `staticCompositionLocalOf` — cheap reads, no allocation per recomposition, and they don't force recomposition of subtrees that don't read them.
- **List item animation** uses `Modifier.animateItem()`, the built-in Compose Foundation mechanism for `LazyColumn`/`LazyRow` reflow — no manual `AnimatedVisibility` per row, which would be more expensive and harder to keep correct during scroll.
- **`Crossfade`** (Dashboard's loading/error/content switch) replaces a `when` that previously popped between states with no transition — negligible cost, avoids a full subtree replace flash.
- **Removed dead composables** (`Legacy*Screen`, `SubscriptionScreen`, and their backing mock-data `List`s) — these were still being compiled and held in memory (allocated at class-init as top-level `val`s) despite being unreachable; deleting them is a small but real reduction in APK size and static allocation.
- **No new list-unbounded work was introduced.** Formatting helpers (`toInrCurrency`, etc.) are pure functions with no allocation beyond what `NumberFormat`/`SimpleDateFormat` already required in the original code.
- **Edge-to-edge** does not add per-frame cost; it's a one-time window flag set in `onCreate`.
- Pre-existing performance concern **not** addressed in this pass (out of UI scope, flagged previously in `PROJECT_ANALYSIS.md`): `ExpenseDao.observeExpenses()` loads the full expense history into memory with no paging — fine at MVP data volumes, will need `Paging3` before SMS-imported history grows large.

## 6. Accessibility Report

| Area | Before | After |
|---|---|---|
| Error/success announcements | Plain `Text`, no signal to assistive tech | `liveRegion = LiveRegionMode.Polite` on both banners |
| Touch targets | Ad hoc | M3 components (`Button`, `IconButton`, `NavigationBarItem`, etc.) all reserve the 48dp minimum interactive size by default; no custom small tap targets were introduced |
| Icon-only actions | `IconButton`s already had `contentDescription`; preserved | Back arrow, transaction menu, delete icons all retain/confirm descriptive `contentDescription` |
| RTL support | `android:supportsRtl="true"` declared but 3 non-mirrored icons used (`ReceiptLong`, `HelpOutline`) would not flip in RTL locales | Switched to `Icons.AutoMirrored.*` variants |
| Color contrast | Hardcoded teal-on-white combinations not verified against dark theme | All text/icon colors now derive from M3 role pairs (`onPrimary` on `primary`, `onSurfaceVariant` on `surface`, etc.), which are contrast-checked by construction in a well-formed `ColorScheme` |
| Dynamic type / font scaling | Already using `sp` throughout (unchanged) | Confirmed — `Type.kt` uses `.sp` for all sizes, so system font-scale settings are respected |
| Disabled vs. interactive chips | Login's info chip looked clickable but did nothing (`onClick = {}`) | Replaced with a non-interactive info row; remaining chips that need "static tag" styling use `enabled = false`, which is announced correctly as non-interactive |
| Status/nav bar contrast | Manually pinned to fixed light colors regardless of theme | `enableEdgeToEdge()` lets the system pick correct icon contrast for the active theme automatically |

**Not yet verified**: this pass did not run TalkBack/Accessibility Scanner manually (no device/emulator session in this environment) or automated Compose accessibility tests. Recommend running the Accessibility Scanner over each screen before release — see §8.

## 7. Material 3 Compliance Report

| M3 requirement | Status |
|---|---|
| Full M3 `ColorScheme` (light + dark) | ✅ `Color.kt` |
| Dynamic color (Android 12+, Material You) | ✅ `dynamicLightColorScheme`/`dynamicDarkColorScheme` in `Theme.kt`, with static fallback below API 31 |
| Dark theme | ✅ `MoneyLeakDarkColorScheme` + `isSystemInDarkTheme()` default |
| M3 type scale | ✅ `Type.kt`, all 15 roles defined |
| M3 shape scale | ✅ `Shape.kt`, default 4/8/12/16/28dp |
| Real M3 components over hand-rolled ones | ✅ Top bar switched from a custom `Surface+Row` to `TopAppBar`/`CenterAlignedTopAppBar`-style API (`TopAppBar` with insets/elevation handled by the component itself) |
| Edge-to-edge | ✅ `enableEdgeToEdge()`, transparent system bars |
| Tonal elevation over drop shadows for surfaces | ✅ `MoneyLeakCard` defaults to `surfaceContainerLow` with 0dp shadow elevation, matching M3's "elevation via tonal color" guidance |
| 8dp baseline grid | ✅ `Spacing.kt`, applied consistently via `MaterialTheme.spacing` |
| Motion follows M3 duration/easing tokens | ✅ `Motion.kt`; nav transitions use emphasized easing |
| AutoMirrored icons for RTL-sensitive glyphs | ✅ Fixed (§3) |

**Known partial-compliance items**, intentionally out of scope for a UI-only pass:
- Category `Category.color` is still a raw hex `String` stored per-row rather than a `ColorScheme` role — this is a data-model decision (§8), not a UI defect; the UI-layer parsing (`toComposeColorOrDefault()`) is now centralized and defensive.
- No `WindowSizeClass`-based responsive layout branching (e.g., a two-pane layout on large/tablet screens) was added — the existing single-column layouts scale acceptably on tablets via `fillMaxWidth`/`weight`, but a true tablet-optimized layout (list-detail pane) is a larger structural change flagged in §8.

## 8. Remaining Recommendations

Roughly in priority order:

1. **Tablet / large-screen layout**: introduce `WindowSizeClass` and a two-pane (list + detail) layout for Transactions and Budget on expanded width, rather than relying on the same single-column layout stretched wide.
2. **Accessibility Scanner / TalkBack pass on a device**: this redesign followed M3/accessibility guidance by construction but wasn't verified interactively in this environment.
3. **Session model for a real "Sign out"**: today "signed in" == "a local profile exists," so there is no reversible sign-out distinct from profile deletion. Introducing a lightweight session/token flag would let Settings offer both a non-destructive "Sign out" and the (now correctly labeled) "Delete profile."
4. **Profile photo**: `profilePhotoUri` is now correctly persisted end-to-end but never rendered — add an image-loading library (e.g. Coil) and swap `ProfileAvatar` to show the photo when present, falling back to initials.
5. **Category color as a real domain concept**: consider migrating `Category.color` from a raw hex string to a small enum/token set that maps to `MaterialTheme.extendedColors`, so custom user-created categories don't need ad hoc hex parsing and stay theme-consistent automatically.
6. **Shared-element transitions**: Compose's `SharedTransitionLayout` (stable since Compose 1.7) could animate a transaction row expanding into the Add/Edit expense screen — not done here to keep this pass focused and low-risk, but a natural next step now that the nav/animation scaffolding is in place.
7. **Insights tab**: still a placeholder by product necessity (no insights engine exists yet); the placeholder itself was redesigned to the shared `EmptyState` pattern, but the tab remains functionally empty.
8. **Subscriptions feature**: removed as dead code in this pass (§3). If subscription tracking is wanted, it should come back as a scoped feature (data model, ViewModel, real nav entry) rather than restoring the old mock-data screen.
9. **Paging for expense history**: flagged previously, still applicable — `ExpenseDao.observeExpenses()` has no paging boundary.
10. **Automated Compose UI tests**: no `androidx.compose.ui:ui-test` dependency exists in the project; consider adding it alongside the redesign so future screen changes get regression coverage (there are currently zero UI tests, only domain-logic JUnit tests).

## 9. Verification performed

```text
.\gradlew.bat compileDebugKotlin   → BUILD SUCCESSFUL, 0 warnings, 0 errors
.\gradlew.bat testDebugUnitTest    → BUILD SUCCESSFUL, all existing unit tests pass
```

Not performed in this environment (no emulator/device attached): manual on-device verification of dark theme, dynamic color, animations, and TalkBack. Recommend a manual pass on a device/emulator before merging, per this project's own `RELEASE_READINESS.md` testing checklist.
