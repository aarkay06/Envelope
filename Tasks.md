# Envelope — Implementation Task Backlog (v2, Phased)

Revision notes vs. v1: theming (dark/light mode) is promoted from a settings footnote to a full Design System phase; Custom Categories is promoted from a "bolted on" feature to a fully-specified module with its own schema, screens, and flows; Home Screen Widgets get an explicit tech-stack entry and dedicated phase; Notifications get a dedicated phase instead of being folded into background jobs. Everything is now sequenced into **13 development phases**, each independently shippable/testable, with dependencies noted.

---

## How to read this doc

- Each Phase has a **Goal**, a **Depends on** list, and a checklist of ticket-sized tasks.
- Phases are meant to be worked mostly in order, but Phases marked *(parallel-safe)* can run concurrently with the phase before them once their dependencies are met.
- 🌓 = Dark/Light mode task · 📷 = Camera task · 🔔 = Notification task · 🏷️ = Custom Category task · 📱 = Widget task — these tags make it easy to filter for the five priority features across phases.

---

## Phase 0 — Repository & Project Scaffolding

**Goal:** a buildable, empty-but-structured app shell that every later phase builds into.
**Depends on:** nothing.

- [ ] Initialize Git repo, branch strategy (trunk-based + short-lived feature branches), commit conventions (Conventional Commits)
- [ ] Create Gradle project with Kotlin DSL, configure `libs.versions.toml` version catalog
- [ ] Module structure: `:app`, `:core-domain`, `:core-database`, `:core-security`, `:core-ui`, `:feature-onboarding`, `:feature-payment`, `:feature-budget`, `:feature-categories`, `:feature-analytics`, `:feature-settings`, `:widget` (multi-module for build speed + Clean Architecture boundary enforcement)
- [ ] Set `minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`
- [ ] Configure Hilt across modules (base `Application` class, `@HiltAndroidApp`)
- [ ] Set up Detekt + ktlint with custom rule: forbid `Log.*` calls referencing `Money`/`balance`/SMS content
- [ ] Configure Gradle build variants: `debug`, `staging`, `release`; per-variant `applicationIdSuffix`
- [ ] Set up signing configs (debug keystore committed, release keystore via CI secrets, never committed)
- [ ] Configure R8/ProGuard rules per module; verify no reflection breakage (Room, Hilt, Moshi/kotlinx.serialization)
- [ ] App icon set (adaptive icon, all densities), splash screen via `SplashScreen` API
- [ ] `.gitignore`, `.editorconfig`, PR template, issue templates
- [ ] Baseline `README.md` with module map and setup instructions

---

## Phase 1 — Design System & Theming (incl. Dark/Light Mode) 🌓

**Goal:** every visual surface in the app — including features not yet built — has a color, type, and shape system to draw from, with dark mode as a first-class mode rather than a settings afterthought.
**Depends on:** Phase 0.

- [ ] 🌓 Define Material 3 `ColorScheme` for both light and dark (baseline + dynamic color/Material You support on Android 12+, with static fallback palette for <12)
- [ ] 🌓 `ThemeController`: single source of truth for active theme (`SYSTEM` / `LIGHT` / `DARK`), backed by the DataStore `theme` preference, exposed as `Flow<ThemeMode>` and consumed via `CompositionLocal` at the app root
- [ ] 🌓 Wire `ThemeController` into Settings screen (three-way toggle: System / Light / Dark) — this is the actual implementation behind the `theme` field referenced in Settings
- [ ] 🌓 Verify theme switching is instant (no Activity recreation required) via Compose recomposition
- [ ] Typography scale, shape tokens (corner radii, elevation tokens) — defined once, referenced everywhere, no hardcoded `sp`/`dp` values in feature modules
- [ ] Category color palette — fixed set of colors that pass WCAG AA contrast in **both** light and dark schemes (this must be validated per-mode, not just once)
- [ ] Icon set for categories (curated `ImageVector` set + custom emoji picker for user-created categories — see Phase 7)
- [ ] Reusable Compose components: `EnvelopeCard`, `AmountText` (locale-aware ₹ formatting), `AnimatedBalanceCounter`, `ProgressBar`, `ConfirmationSheet`, `EmptyState`, `LoadingState`, `ErrorState` — each built/reviewed against both themes, not retrofitted later
- [ ] 🌓 Dark mode QA pass across every reusable component (contrast, elevation/shadow legibility, disabled-state visibility)
- [ ] 🌓 Status bar / navigation bar icon color adapts to active theme (`enableEdgeToEdge` + `WindowInsetsController` scrim handling)
- [ ] Dynamic type / font-scale support verified on all core screens
- [ ] 🌓 Paparazzi screenshot baseline captured in both light and dark for every reusable component (regression safety net for Phase 11)

---

## Phase 2 — Core Value Types & Utilities (`core-domain`)

**Goal:** the small, dependency-free primitives every domain engine builds on.
**Depends on:** Phase 0.
*(parallel-safe with Phase 1)*

- [ ] `Money` value class — backed by `Long` paise, arithmetic operators, formatting extension, parsing/validation, overflow guards
- [ ] `CategoryId`, `TransactionId`, `EventId` — typed ID wrappers over ULID
- [ ] ULID generator (client-side, monotonic within same millisecond)
- [ ] `Result`/`Either`-style wrapper for domain operations that can fail (insufficient balance, invalid command, etc.)
- [ ] Clock abstraction (`Clock` injected, not `Instant.now()` directly) for testability

---

## Phase 3 — Persistence Layer (`core-database`)

**Goal:** durable local storage for every entity in the system, including the schema additions custom categories require.
**Depends on:** Phase 2.

- [ ] Room entities: `CategoryEntity`, `LedgerEventEntity`, `CategoryBalanceSnapshotEntity`, `MerchantEntity`, `TransactionEntity`, `TransactionSplitEntity`, `ReceivableEntity`, `RecurringRuleEntity`, `ScheduledExpenseEntity`
- [ ] 🏷️ `CategoryEntity` includes `sort_order INTEGER NOT NULL DEFAULT 0` and `archived INTEGER NOT NULL DEFAULT 0` from day one (schema addition needed for Phase 7 — build it now, not retrofitted)
- [ ] Type converters: `Instant`/`LocalDate`/`YearMonth` ↔ ISO strings, `JsonObject` metadata ↔ string (kotlinx.serialization)
- [ ] DAOs for each entity with `Flow`-returning queries for reactive UI
- [ ] 🏷️ Category DAO queries: active-only (default, excludes archived), all-including-archived (for history views), ordered by `sort_order`
- [ ] Ledger query: sum-by-category, sum-by-category-and-date-range (for period-scoped analytics)
- [ ] Snapshot maintenance logic: transactional update of `category_balance_snapshot` on every event insert (single DB transaction per command)
- [ ] Snapshot rebuild-from-replay function (used by integrity check job and by "Undo"/reversal edge cases)
- [ ] Room migration strategy: start `schemaVersion = 1`, write migration test harness (`MigrationTestHelper`) from day one
- [ ] Foreign key constraints + `onDelete` behavior review (archiving vs. hard-deleting a category — see Phase 7)
- [ ] Indices: `idx_ledger_category`, `idx_ledger_group`, index on `transactions.status` (reconciliation sweep), `merchants.vpa`, index on `categories.sort_order`
- [ ] Seed/prepopulated DB: none needed (fresh install always starts via onboarding)
- [ ] 🌓 DataStore (proto) schema for preferences: preferred UPI app package, biometric-lock enabled, SMS-parsing opt-in, weekly-verification day, **`theme: ThemeMode`**
- [ ] `EncryptedFile`/Keystore wrapper for bank-balance snapshot and any cached SMS-derived strings
- [ ] In-memory Room test database configuration for unit/instrumented tests

---

## Phase 4 — Domain Engines: Ledger & Budget

**Goal:** the event-sourced core — the part of the app that must never be wrong.
**Depends on:** Phase 3.

### Ledger Engine
- [ ] `LedgerEvent` sealed/data model + `LedgerEventType` enum
- [ ] `LedgerRepository` interface (domain-facing, implemented in `core-database`)
- [ ] Command → event translation for each `BudgetCommand` (Allocate, Reallocate, Borrow, SetGoal, Rollover, Spend, Refund, Reversal)
- [ ] Reversal logic: append inverted-amount `REVERSAL` event referencing original `eventId`; guard against double-reversal
- [ ] `groupId` correlation for multi-event commands (borrow split, transaction split)
- [ ] Zero-based invariant checker: `sum(allocations) == totalBalanceAtInit`, run on every allocation-affecting command, reject with explicit error if violated
- [ ] Balance projection function (`Flow<Map<CategoryId, Money>>`) backed by snapshot table, with fallback full-replay path for integrity checks
- [ ] Unit tests: every event type, every invariant violation path, reversal correctness, group correlation

### Budget Engine
- [ ] `InitializeZeroBased` handler — enforced only reachable during onboarding
- [ ] `Allocate` / `Reallocate` handlers with validation (non-negative, source has sufficient balance for reallocation)
- [ ] Borrow algorithm: shortfall calculation, candidate ranking (surplus ratio, historical-borrow-from learning, non-borrowable exclusion), auto-split across multiple sources, paired `BORROW_DEBIT`/`BORROW_CREDIT` events with shared `groupId`
- [ ] `SetGoal` handler + goal progress projection query
- [ ] `RolloverMonth` handler — three policies (`CARRY_OVER`, `RESET`, `CAP_AT`), month-boundary event generation
- [ ] Non-borrowable flag enforcement in ranking step
- [ ] Unit tests: borrow ranking determinism, split correctness, rollover policy variants, goal math

---

## Phase 5 — Domain Engines: Merchant, Payment Router, Reconciliation, Analytics

**Goal:** the rest of the pure-Kotlin business logic — resolving who you paid, launching the payment, and figuring out what happened after.
**Depends on:** Phase 4.

### Merchant Engine
- [ ] VPA exact-match resolver
- [ ] Fuzzy name matcher (Levenshtein/token-based) with configurable threshold, fallback when exact match misses
- [ ] Confidence scoring model: increment on confirmed-without-correction, reset-toward-ask-again on manual recategorization
- [ ] Persist "always use this category for this merchant" override flag
- [ ] Merchant management repository (list, edit, delete mapping)
- [ ] Unit tests: confidence progression, override precedence, fuzzy-match edge cases (emoji in merchant name, unicode VPAs)

### Payment Router
- [ ] `upi://pay` URI builder with parameter escaping/validation (`pa`, `pn`, `am`, `tn`, `cu`)
- [ ] 📷 QR payload parser (validate scheme, required params, amount format) with malformed-QR error states
- [ ] Manual VPA entry validator (VPA regex, existence not verifiable offline — flag as "unverified" until first successful payment)
- [ ] Intent builder — explicit no-`setPackage()` unless user has a stored preferred UPI app
- [ ] "Preferred UPI app" resolution logic + settings screen wiring
- [ ] Pre-launch write: create `PENDING` `TransactionEntity` in the same DB transaction as any split/borrow events, committed *before* `startActivity`
- [ ] Handle `ActivityNotFoundException` (no UPI app installed) — explicit error screen with Play Store deep link suggestions

### Reconciliation Engine
- [ ] State machine implementation (`TransactionStatus` transitions) as exhaustive sealed logic, illegal-transition guard
- [ ] App-resume detection (`onResume`/lifecycle hook) → check for any `PENDING` transaction → surface Pending Sheet
- [ ] SMS Retriever API integration: app-specific hash generation, broadcast receiver + timeout handling (~5 min), amount + merchant/VPA fragment matcher, auto-confirm on match (`resolution_source = SMS`)
- [ ] Notification Listener Service (opt-in, separate permission flow): bank notification package allowlist, notification text parser per bank format (versioned/extensible registry), explicit settings toggle + permission-rationale screen
- [ ] Manual resolution actions (Confirmed/Failed) from Pending Sheet and Needs Review inbox
- [ ] Auto-reversal on `FAILED`: append compensating ledger events, unwind any borrow/split events tied to same transaction
- [ ] Weekly bank verification delta calculator
- [ ] Unit tests: full state machine coverage, SMS-match precision (false-positive guard), reversal correctness for split/borrowed transactions

### Analytics Engine
- [ ] Burn rate query, days-remaining-at-pace projection
- [ ] Forecast: linear projection + 3-month seasonality adjustment per category
- [ ] Recurring/subscription detector: group by `merchant_vpa`, interval-regularity check (±3 days, ≥3 occurrences), amount-stability check (±10%)
- [ ] Month-over-month comparison query
- [ ] Unit tests against synthetic event streams

---

## Phase 6 — Application Layer — Orchestrators / Use Cases

**Goal:** stitch the domain engines into coherent, testable user-facing flows.
**Depends on:** Phase 5.

- [ ] `PaymentFlowOrchestrator` — drives the full `PaymentFlowState` sealed sequence (Idle → Scanned → MerchantResolved → BudgetChecked → [Borrowing] → Confirming → Launching → AwaitingReturn → Resolved)
- [ ] `BorrowFlowOrchestrator` — wraps Budget Engine borrow algorithm, exposes suggestion list + confirm action
- [ ] `OnboardingOrchestrator` — bank balance entry → allocation → category setup → optional recurring rule → completion flag
- [ ] `ReconciliationScheduler` — coordinates SMS listener, app-resume prompts, and WorkManager jobs into one place
- [ ] 🏷️ `CategoryManagementOrchestrator` — create/edit/archive/reorder, including the reallocation-before-delete guard (full spec in Phase 7)
- [ ] `SplitPaymentOrchestrator` — validates split sums equal total before allowing confirm
- [ ] `RefundOrchestrator` — searchable original-transaction lookup + credit-to-original-envelope logic
- [ ] `ReceivableOrchestrator` — create/settle receivable, optional envelope credit on settlement
- [ ] Turbine-based Flow tests asserting exact state sequences per orchestrator, including borrow-then-pay and split-then-pay composite scenarios

---

## Phase 7 — Custom Categories: Full CRUD Module 🏷️

**Goal:** categories are not fixed at onboarding — users can create, edit, reorder, archive, and delete categories at any time, with full ledger-integrity guarantees. Promoted here to its own phase because it's a first-class feature, not a settings sub-screen.
**Depends on:** Phase 6 (needs `CategoryManagementOrchestrator` and Phase 3 schema fields).

- [ ] 🏷️ Category Management screen: list of all categories (active + archived sections), add-new CTA, drag handle for reordering
- [ ] 🏷️ Create-category form: name, icon (curated set + custom emoji picker), color (drawn from the Phase 1 accessible palette), initial allocation, rollover policy, borrowable toggle, optional goal target/date
- [ ] 🏷️ Validation: name uniqueness (case-insensitive), non-empty, allocation change re-runs zero-based invariant check — creating a category with non-zero allocation must come from a `Reallocate` against existing envelopes, never a "free money" creation path
- [ ] 🏷️ Edit-category flow: name/icon/color freely editable; allocation edits routed through `Reallocate` (never a raw field mutation) to preserve ledger integrity; rollover policy change effective from next rollover, not retroactive
- [ ] 🏷️ Delete-category flow — guard: cannot delete a category with a nonzero balance or open goal (force reallocation of remaining balance first, reusing the Reallocate flow)
- [ ] 🏷️ Delete-category flow — guard: cannot hard-delete a category referenced by historical `ledger_events`/`transactions` (breaks audit trail) — deletion is implemented as `archived = 1`
- [ ] 🏷️ Archived categories hidden from Home/pickers but still shown (read-only) in Transaction History and Envelope Detail for historical events; un-archive action available from Category Management
- [ ] 🏷️ Drag-to-reorder persisted via the `sort_order` column (schema already present from Phase 3), reflected live on Home dashboard
- [ ] 🏷️ Merchant Engine interaction: deleting/archiving a category with existing merchant mappings prompts remapping those merchants to another category (or "unassigned, will ask next time")
- [ ] 🏷️ Non-borrowable / goal-target fields editable post-creation, changes take effect immediately for future borrow ranking
- [ ] 🏷️ Onboarding's Category Setup screen (Phase 8) is refactored to **reuse** these same components rather than a separate one-off implementation
- [ ] 🏷️ Unit tests: invariant preservation across create/edit/archive/reallocate sequences; DAO tests for archived-category filtering in all relevant queries
- [ ] 🏷️ UI tests: delete-blocked-by-nonzero-balance flow, rename collision handling
- [ ] 🏷️ Paparazzi screenshots of Category Management in both light and dark mode

---

## Phase 8 — Presentation Layer: Core Screens & Primary Payment Loop (MVP)

**Goal:** the smallest complete, usable app — onboarding through a single successful payment, in both themes.
**Depends on:** Phase 6, Phase 7 (Category Setup reuses Phase 7 components).

Each row = ViewModel + UI state class + Composable screen + navigation route + unit/UI test, verified in both light and dark 🌓.

- [ ] Splash / cold-start router
- [ ] Onboarding: bank balance entry
- [ ] Onboarding: zero-based allocation (live unallocated counter, blocked-until-zero submit)
- [ ] 🏷️ Onboarding: category setup (built on Phase 7 Category Management components, not a duplicate implementation)
- [ ] Home / Envelope Dashboard (grid/list, days-left banner)
- [ ] Envelope Detail (balance, history, forecast chart, goal progress, rollover setting) — this screen, parameterized by `categoryId`, is what provides a distinct page per category
- [ ] 📷 QR Scanner (CameraX + ML Kit overlay, manual VPA fallback, torch toggle, malformed-QR error state)
- [ ] Payment Confirmation (collapsed/expanded progressive disclosure, animated balance-after)
- [ ] Category Picker override (searchable, "always use for this merchant" toggle)
- [ ] Borrow Sheet (ranked suggestions, split visualization)
- [ ] Pending Transaction Sheet (Confirmed/Failed/Still Pending)
- [ ] Compose Navigation graph — type-safe routes, deep-link entries reserved for widget taps (wired up in Phase 10)
- [ ] Bottom nav shell: Home · Scan (FAB) · History · Analytics · Settings
- [ ] Settings screen — includes the 🌓 theme toggle from Phase 1 and the widget-preference hooks from Phase 10
- [ ] Back-stack behavior audit for payment flow (prevent accidental double-launch of UPI intent on back/forward navigation)

---

## Phase 9 — Presentation Layer: Extended Screens *(parallel-safe)*

**Goal:** the remaining product-differentiating screens, buildable in parallel once the MVP loop (Phase 8) is stable.
**Depends on:** Phase 8.

- [ ] Needs Review Inbox
- [ ] Weekly Bank Verification
- [ ] Reallocate / Transfer screen
- [ ] Recurring Allocations Setup
- [ ] Scheduled Expenses
- [ ] Goal Envelope Detail
- [ ] Subscription Detector Review
- [ ] Cash Transaction Entry
- [ ] Split Payment screen (live-adjust, sum validation)
- [ ] Shared Expense / Receivables screen
- [ ] Refund Handling screen
- [ ] Analytics Dashboard
- [ ] Transaction History (global, searchable/filterable — includes archived categories, read-only)
- [ ] Merchant Management (list, confidence scores, manual overrides, delete mapping)
- [ ] Undo / Transaction Detail (paired-event trail viewer, reverse action)

---

## Phase 10 — Notifications 🔔 *(parallel-safe with Phase 9)*

**Goal:** a fully working, permission-compliant notification system, promoted to its own phase since it underpins reconciliation, scheduled expenses, and widget-consistency.
**Depends on:** Phase 6 (orchestrators exist to trigger notifications from).

- [ ] 🔔 Notification channels: Reconciliation reminders, Scheduled expense reminders, Recurring allocation confirmations, Subscription detection, Weekly bank verification
- [ ] 🔔 Android 13+ `POST_NOTIFICATIONS` runtime permission request flow with rationale screen
- [ ] 🔔 Deep links from each notification type to the relevant screen (e.g., tapping "Rent due in 3 days" opens Scheduled Expenses) — uses the nav graph entries reserved in Phase 8
- [ ] 🔔 Notification tap → state consistency check: if a notification and a widget (Phase 12) both reference the same pending transaction, tapping either reflects the same up-to-date state
- [ ] 🔔 Notification content respects active theme where custom layouts are used (rare, but check any custom `RemoteViews`)
- [ ] 🔔 Instrumented tests: permission-denied fallback (in-app banner substitutes for missing system notification), deep-link correctness per channel

---

## Phase 11 — Background Jobs (WorkManager) *(parallel-safe with Phase 9–10)*

**Goal:** everything that needs to happen without the user in the app.
**Depends on:** Phase 5 (reconciliation/analytics engines), Phase 10 (notification channels to post into).

- [ ] `NightlyReconciliationSweep` — periodic work, flags stale `PENDING` → `NEEDS_REVIEW`, configurable threshold (default 3h)
- [ ] 🔔 `WeeklyBankVerificationReminder` — periodic work + local notification, user-configurable day
- [ ] `RecurringAllocationTrigger` — per-rule one-off work scheduled from `trigger_day_of_month`, re-scheduled after firing; survive-reboot via WorkManager persistence
- [ ] 🔔 `ScheduledExpenseReminder` — daily check, notification + auto-reserve toggle handling
- [ ] `SubscriptionDetectionScan` — weekly periodic work
- [ ] `SnapshotRebuildIntegrityCheck` — monthly + manual trigger from Settings, diff-and-self-heal, log discrepancy locally
- [ ] Reboot handling: `BOOT_COMPLETED` receiver re-verifies WorkManager schedules are intact
- [ ] Battery-optimization exemption prompt (optional, explained to user)
- [ ] Job unit tests (WorkManager `TestListenableWorkerBuilder`)

---

## Phase 12 — Home Screen Widgets 📱

**Goal:** two Glance-based widgets, now properly reflected in the tech stack rather than added ad hoc — depends on Ledger/Reconciliation being stable since both widgets act directly on live app state.
**Depends on:** Phase 5 (Reconciliation Engine), Phase 8 (nav graph + deep-link routes).

### 12a. Transaction Passed/Failed Widget
- [ ] 📱 Add Glance (`androidx.glance`) dependency to the `:widget` module (scaffolded in Phase 0)
- [ ] 📱 `PendingTransactionWidgetProvider` — Glance `AppWidget` showing the most recent (or scrollable list of) `PENDING`/`NEEDS_REVIEW` transaction(s): merchant, amount, elapsed time
- [ ] 📱 🌓 Widget respects system light/dark theme via Glance's `GlanceTheme`, sourcing the same color tokens as Phase 1
- [ ] 📱 Widget layout states: empty ("All caught up"), single pending, multiple pending (compact list)
- [ ] 📱 Tick / Cross action buttons wired to `ActionCallback` → directly invokes `ReconciliationEngine.confirm(transactionId)` / `.markFailed(transactionId)` without opening the app
- [ ] 📱 Background execution via `WorkManager`/Glance async action pattern (DB write offloaded to `CoroutineWorker`)
- [ ] 📱 Widget auto-refresh: `GlanceAppWidgetManager.updateAll()` triggered from Ledger Engine's `Flow` emissions whenever a transaction's status changes anywhere in the app
- [ ] 📱 Widget size variants (small = single transaction, large = list of up to N pending)
- [ ] 📱 Tap-outside-buttons → opens app to Transaction Detail for that item
- [ ] 📱 Undo affordance: in-app Snackbar-equivalent after a widget action ("You marked ₹412 Swiggy as Failed via widget — Undo?")
- [ ] 📱 Widget pinning/onboarding prompt after user's first few payments (non-intrusive, dismissible, one-time)
- [ ] 📱 Widget preview image for the Android widget picker
- [ ] 📱 Instrumented tests for widget action → ledger state correctness (Glance testing APIs)
- [ ] 📱 Concurrent-action edge case: same transaction actioned from widget and in-app Pending Sheet near-simultaneously — last-write-wins with idempotent state-machine guard

### 12b. QR Direct-Launch Widget
- [ ] 📱 Home screen widget with a single "Scan to Pay" tap target (icon + label), pure launcher, no data display
- [ ] 📱 Widget tap → deep link directly into QR Scanner (`envelope://scan` route from Phase 8), bypassing Home dashboard
- [ ] 📱 Cold-start path: dead process → deep link lands on Scanner immediately post-splash (skip Home)
- [ ] 📱 Warm-start path: app already running → Scanner brought to foreground without disturbing back stack unexpectedly (defined + tested back-button behavior)
- [ ] 📷 Camera permission pre-check on deep-link entry — routes to permission-rationale screen instead of blank camera view if not granted
- [ ] 📱 1×1 widget size variant
- [ ] 📱 Widget icon theming: Android 12+ themed/monochrome icon support
- [ ] 📱 QA across launchers (stock, common OEM launchers) for widget resize and tap responsiveness
- [ ] 📱 No telemetry on widget taps (consistent with no-third-party-analytics stance)

### 12c. Widget infrastructure (shared)
- [ ] 📱 Manifest entries: `<receiver>` per `AppWidgetProvider`, `appwidget-provider` XML resources, `minResizeWidth/Height`, low-priority `updatePeriodMillis` (real-time updates come from Flow observer, not polling)
- [ ] 📱 Deep link intent filters (`envelope://scan`, `envelope://pending/{transactionId}`)

---

## Phase 13 — Security, Permissions & Offline Hardening *(parallel-safe with Phase 9–12)*

**Goal:** lock down the sensitive-data surface before anything ships.
**Depends on:** Phase 3 (persistence layer to secure).

- [ ] Android Keystore key generation (per-install key, no key export)
- [ ] `EncryptedFile` wrapper for bank balance and cached SMS-derived data
- [ ] `BiometricPrompt` app-lock: settings toggle, default-on recommendation at first run, fallback to device PIN/pattern
- [ ] Lock re-auth timing policy (immediate vs. grace period after backgrounding)
- [ ] Detekt custom rule enforcement in CI: fail build on `Log.*` referencing sensitive fields
- [ ] Manifest: `android:allowBackup="false"` or scoped `dataExtractionRules` excluding sensitive DB/DataStore files
- [ ] Network security config: no cleartext traffic permitted anywhere
- [ ] Encrypted local export/import (`.envelope` file): format spec, versioning, password/biometric-gated decrypt on import
- [ ] Permissions: `CAMERA`, SMS Retriever (no dangerous permission), `READ_SMS`/Notification Listener (opt-in only), `POST_NOTIFICATIONS`, `USE_BIOMETRIC`, `RECEIVE_BOOT_COMPLETED` — each with rationale screen and full audit before release
- [ ] Network state observer — pre-flight check before firing UPI intent (warn if offline)
- [ ] Confirm all WorkManager jobs declare `NetworkType.NOT_REQUIRED`
- [ ] Explicit "offline mode" QA pass: airplane mode through entire flow except the UPI handoff step
- [ ] Security review checklist before release: no PII in crash reports, no sensitive data in WorkManager input data or Compose Navigation route arguments (both are system-logged)

---

## Phase 14 — Testing, CI/CD & Release Readiness

**Goal:** confidence to ship, and a repeatable pipeline to ship again.
**Depends on:** all prior phases substantially complete.

### Testing
- [ ] Domain layer: JUnit5 suite, target ≥90% coverage (Budget/Ledger/Merchant/Reconciliation/Analytics engines)
- [ ] Persistence layer: Room in-memory DB tests, migration tests, snapshot/replay consistency tests
- [ ] Application layer: Turbine Flow-sequence tests per orchestrator
- [ ] UI layer: Compose UI tests for scan→pay, borrow sheet, split payment, 🏷️ category CRUD, 📱 widget-triggered deep links
- [ ] 🌓 Paparazzi screenshot tests: Payment Confirmation animation states, Home dashboard, Category Management, widget layouts — **each in both light and dark**
- [ ] 📱 Widget-specific instrumented tests (Glance testing APIs) for both widgets
- [ ] Manual/exploratory UPI handoff matrix: GPay, PhonePe, Paytm, BHIM × real devices
- [ ] Load/perf test: 10k+ synthetic ledger events — cold start, dashboard render, history scroll, snapshot rebuild time
- [ ] Accessibility test pass: TalkBack navigation through payment flow and widgets, content descriptions on icon-only controls, dynamic type at max scale, contrast check in both themes
- [ ] Test data generator/fixtures for QA (staging builds only)

### CI/CD
- [ ] CI pipeline: lint (Detekt/ktlint) → unit tests → instrumented tests (emulator matrix) → assemble
- [ ] Pre-merge required checks on PRs
- [ ] Automated Paparazzi screenshot diff check on PRs (light + dark), manual approval step for intentional visual changes
- [ ] Release build pipeline: version bump automation, changelog generation, signed AAB output
- [ ] Staged rollout tooling/scripts for Play Console (5% → 25% → 100%)
- [ ] Crash-free-rate dashboard hookup (self-hosted/on-device-stripped crash reporter)

### Play Store Compliance & Release Prep
- [ ] Data Safety form: no financial-transaction handling, enumerate exact data collected (none transmitted off-device)
- [ ] SMS/Notification-access permission justification video + written rationale
- [ ] Privacy policy document (no data leaves device; SMS Retriever vs. optional Notification Listener distinguished)
- [ ] Store listing assets: screenshots (🌓 light/dark), feature graphic, short/long description, 📱 widget preview callout
- [ ] Content rating questionnaire
- [ ] Internal testing track → closed testing → staged production rollout
- [ ] Post-launch monitoring plan: crash-free rate threshold, rollback criteria

### Documentation
- [ ] ADRs for: event sourcing choice, no-backend-in-v1, SMS Retriever vs. READ_SMS, MVI pattern adoption, Glance widget architecture
- [ ] Domain layer API docs (KDoc) for all engines' public commands/queries
- [ ] Runbook: "balance looks wrong" support debugging procedure using event log inspection
- [ ] Onboarding doc for new engineers: module map, how to add a new ledger event type safely, how to add a new screen respecting Clean Architecture boundaries

---

## Phase 15 (Post-launch, Optional) — Multi-device Sync Prep

**Goal:** leave the door open without building it.
**Depends on:** everything shipped.

- [ ] Not built in v1; confirm event model has no local-only assumptions (device-generated IDs globally unique via ULID) that would block future E2E-encrypted sync
- [ ] Document what a "dumb relay" backend contract would need to look like, without building it

---

## Phase Dependency Overview

```
Phase 0 (Scaffolding)
  ├─► Phase 1 (Design System / Theming) ──────────────┐
  └─► Phase 2 (Core Types) ─► Phase 3 (Persistence)    │
                                  │                     │
                                  ▼                     │
                        Phase 4 (Ledger/Budget)         │
                                  │                     │
                                  ▼                     │
                  Phase 5 (Merchant/Router/Recon/Analytics)
                                  │
                                  ▼
                        Phase 6 (Orchestrators)
                                  │
                    ┌─────────────┴─────────────┐
                    ▼                             ▼
        Phase 7 (Custom Categories)◄──────────────┘
                    │
                    ▼
        Phase 8 (MVP Screens) ◄──── Phase 1 (theming feeds every screen)
                    │
        ┌───────────┼───────────────┬───────────────┐
        ▼           ▼               ▼               ▼
  Phase 9      Phase 10         Phase 11        Phase 12
  (Extended    (Notifications)  (Background      (Widgets)
   Screens)                      Jobs)
        │           │               │               │
        └───────────┴───────────────┴───────────────┘
                          │
                          ▼
              Phase 13 (Security/Hardening, parallel-safe from Phase 3 on)
                          │
                          ▼
              Phase 14 (Testing, CI/CD, Release)
                          │
                          ▼
              Phase 15 (Post-launch, optional)
```

**Suggested minimum-viable milestone:** Phases 0–1–2–3–4–5–6–7–8 = a fully themed, working app with the core payment loop and full category management — ship this as an internal alpha before layering in Phases 9–13.