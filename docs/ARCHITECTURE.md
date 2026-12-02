Architectural Reasoning: Designing ARCHITECTURE.md for AI Obedience
Most ARCHITECTURE.md files fail because they are written like essays for humans—AI models skim past long paragraphs and hallucinate dependencies or edit core files anyway. To make both Google AI Studio and Claude follow our blueprint strictly, this file is engineered around four rules:
1. Imperative Guardrails at the Top: AI models pay the highest attention to the top of a document. Non-negotiable bans (no Hilt, no editing core/, no hardcoded strings, no unapproved dependencies) go in Section 1.
2. Concrete Contracts Over Abstract Advice: Instead of saying "make animations smooth," it locks exact physics specs (250–350ms, critically damped springs, 8dp grid, #000000 AMOLED + 1dp hairline borders).
3. Compile-Time Safety Boundaries: It explicitly mandates the src/debug/ vs. src/release/ split for the Debug Panel so AI never puts test tools behind a weak if flag in production code.
4. The Golden Example Rule: It instructs AI to clone features/example/ for every new feature, guaranteeing consistent MVVM + Room + SafeResult patterns across every app you build.
docs/ARCHITECTURE.md
Save this exact content as docs/ARCHITECTURE.md at the root of your project:
# ARCHITECTURE.md — Skeleton v1.0 Master Specification

> **AI SYSTEM DIRECTIVE:** Read this entire file before proposing or writing any code. Every rule here is mandatory. If a user prompt conflicts with a rule in Section 1, pause and warn the user before proceeding.

---

## 1. Non-Negotiable AI Operating Protocol

1. **Plan Before Coding:** Before creating or modifying any file, output a brief list of the exact files you will create or touch, and state why.
2. **Single-Module Constraint:** This project runs in **Google AI Studio (Android Build Mode)**. Keep everything inside a single Gradle `:app` module. Never create multi-module Gradle subprojects.
3. **Core Is Locked:** Do **NOT** modify, refactor, or delete files inside `core/` unless the user explicitly says *"Upgrade core"*.
4. **Extension Points First:** To rebrand an app or plug in a new screen/tab, edit **only** `config/AppConfig.kt` and `config/FeatureRegistry.kt`.
5. **Follow the Golden Example:** When building any new feature, duplicate the exact architectural pattern of `features/example/` (Compose Screen + ViewModel + Repository + Room Entity/DAO). Never invent a new pattern.
6. **Zero Unapproved Dependencies:** Never add, remove, or upgrade libraries in `gradle/libs.versions.toml` or `build.gradle.kts` without asking the user first.
7. **Zero Core Cloud/Monetization Bloat:** Never add Firebase, Supabase, Google Play Billing, RevenueCat, AdMob, or Google Sign-In into `Skeleton_v1.0`. Those are optional add-ons in `docs/recipes/` added only to specific future apps.
8. **Zero Hardcoded UI Strings:** Every user-visible string (titles, labels, buttons, errors, accessibility descriptions) **must** live in `res/values/strings.xml` and be accessed via `stringResource()`.
9. **Verify Compilation:** After every edit, confirm there are zero unresolved imports, zero Kotlin compiler errors, and zero broken Compose previews.

---

## 2. Project Identity & Build Standards

* **Architecture Pattern:** Lean Core + Golden Example + Optional Recipes (MVVM with Unidirectional Data Flow).
* **Language & UI:** 100% Kotlin + Jetpack Compose + Material 3 Expressive. (No XML layouts, no WebViews, no Fragments).
* **Operating Model:** 100% Offline-First, $0/month infrastructure, zero mandatory login.
* **Dependency Injection:** **Manual DI only** via `core/app/AppContainer.kt`. **BANNED:** Hilt, Dagger, Koin, KSP/kapt DI code generation (prevents Gradle build failures in AI Studio).
* **Android SDK & Play Compliance:**
 * `targetSdk = 36` (Android 16)
 * `compileSdk = 36`
 * `minSdk = 26` (Android 8.0)
 * **16 KB Memory Page Size Compliance:** Pure Kotlin/Compose dependencies only; no unaligned native `.so` binaries.
 * **Release Optimization:** R8 shrinking, resource shrinking, and obfuscation enabled (`isMinifyEnabled = true`, `isShrinkResources = true`) in `release` builds with explicit ProGuard/R8 rules for Kotlinx Serialization and Room.
 * **Cold Start:** AndroidX Splash Screen API wired in `MainActivity.kt` with lazy initialization in `AppContainer.kt` (target sub-300ms startup, zero white flash).

---

## 3. Directory & Package Architecture

```text
app/
├── src/
│   ├── main/
│   │   ├── java/com/studio/skeleton/
│   │   │   ├── core/                         <-- LOCKED FOUNDATION (Do not edit for new features)
│   │   │   │   ├── app/
│   │   │   │   │   ├── AppContainer.kt       <-- Lazy manual DI container
│   │   │   │   │   └── CrashHandler.kt       <-- Global uncaught exception shield + recovery UI
│   │   │   │   ├── data/
│   │   │   │   │   ├── AppDatabase.kt        <-- Room DB base (single source of truth)
│   │   │   │   │   ├── PreferencesStore.kt   <-- Jetpack DataStore (theme, language, onboarding, haptics)
│   │   │   │   │   ├── BackupManager.kt      <-- 1-tap SAF JSON Export/Import engine
│   │   │   │   │   └── SafeResult.kt         <-- Sealed interface: Loading | Success | Error
│   │   │   │   ├── network/
│   │   │   │   │   └── ConnectivityObserver.kt <-- Real-time offline observer + pill banner
│   │   │   │   ├── navigation/
│   │   │   │   │   ├── AppNavHost.kt         <-- Type-safe Nav Compose + Predictive Back
│   │   │   │   │   └── AppDestination.kt     <-- Route contract for plug-and-play screens
│   │   │   │   └── ui/
│   │   │   │       ├── theme/                <-- M3 Expressive, Pure AMOLED (#000000), Dynamic Color
│   │   │   │       ├── motion/               <-- Critically damped springs (250-350ms)
│   │   │   │       ├── haptics/              <-- Toggleable tactile feedback helper
│   │   │   │       └── components/           <-- AppScaffold, FloatingPillBar, OptionalDrawer,
│   │   │   │                                     LoadingShimmer, EmptyStateView, ErrorStateView
│   │   │   ├── config/                       <-- EXTENSION POINTS (Edit per new app)
│   │   │   │   ├── AppConfig.kt              <-- Brand name, hex colors, URLs, feature toggles
│   │   │   │   └── FeatureRegistry.kt        <-- Registers bottom tabs, drawer items, and routes
│   │   │   ├── features/                     <-- APP-SPECIFIC MODULES (Isolated per feature)
│   │   │   │   ├── onboarding/               <-- Optional 0-cognitive-load welcome flow
│   │   │   │   ├── example/                  <-- GOLDEN EXAMPLE (Screen + VM + Repo + Room Entity/DAO)
│   │   │   │   └── settings/                 <-- Theme/AMOLED, Language, Backup, About, Legal, Feedback
│   │   │   └── MainActivity.kt               <-- Edge-to-edge enableEdgeToEdge() + Splash Screen
│   │   └── res/
│   │       ├── values/strings.xml            <-- All UI strings (multi-language ready)
│   │       └── xml/backup_rules.xml          <-- Android Auto Backup rules (up to 25 MB)
│   ├── debug/
│   │   └── java/com/studio/skeleton/debug/
│   │       └── DebugPanel.kt                 <-- Real Debug Panel (compiled ONLY in debug builds)
│   └── release/
│       └── java/com/studio/skeleton/debug/
│           └── DebugPanel.kt                 <-- Empty no-op stub (stripped completely in release)
├── docs/
│   ├── ARCHITECTURE.md                       <-- This file
│   ├── ADD_FEATURE.md                        <-- Copy-paste kickoff prompt for new screens
│   ├── NEW_APP_CHECKLIST.md                  <-- Rebranding & Play Store release steps
│   └── recipes/                              <-- Optional add-ons (not compiled in base skeleton)
└── gradle/
   └── libs.versions.toml                    <-- Pinned version catalog

4. Visual Design, Theme & Motion Rules (core/ui/)
A. Theme & Pure AMOLED System
* 3-Way Theme Mode: SYSTEM, LIGHT, AMOLED_DARK (persisted in DataStore).
* Pure AMOLED Standard: In dark mode, primary screen backgrounds (background, surface) must be pure black (#000000) for maximum OLED contrast and battery savings.
* Material You (Dynamic Color): Independent boolean toggle in Settings (useDynamicColor). When enabled on Android 12+, derive accent tones from wallpaper while preserving #000000 canvas in AMOLED mode. When disabled, use brand colors from AppConfig.kt.
B. Polished Solid-Surface Visuals (No Blur Lag)
* No Heavy Blur Shaders: Do not use frosted/glassmorphic real-time blur on scrolling surfaces.
* Depth & Separation: Use tonal surface elevation (surfaceContainerLow / surfaceContainer) for cards on top of #000000, paired with subtle 1dp low-opacity hairline borders (outlineVariant at ~25% alpha) so elements look crisp, modern, and layered.
* Typography & Spacing: Use default Android system font (zero font-download overhead) with strict Material 3 weight hierarchy (SemiBold headlines, Medium labels/buttons, Regular body) and a strict 8dp spacing grid (8dp, 16dp, 24dp).
* Edge-to-Edge Safety: MainActivity calls enableEdgeToEdge(). Every screen must sit inside AppScaffold, which consumes WindowInsets cleanly so headers and floating bars never overlap status bars, camera cutouts, or gesture navigation bars on Android 16+.
C. Human-Centric Motion (AppMotion.kt) & Haptics (AppHaptics.kt)
* No Cheap/Cartoonish Bounce: All transitions use critically damped or ultra-low-bounce physics springs (dampingRatio = Spring.DampingRatioNoBouncy or 0.85f, stiffness = Spring.StiffnessMediumLow, duration target 250–350ms).
* Spatial Continuity: Use shared-axis horizontal/vertical transitions and animateContentSize so the human brain perceives smooth continuation rather than abrupt screen cuts.
* Predictive Back: android:enableOnBackInvokedCallback="true" enabled in AndroidManifest.xml.
* Tactile Feedback: Route all vibrations through AppHaptics.kt (subtle ticks on tab switches, toggles, and primary actions). Automatically respects the user's Settings toggle (hapticsEnabled).
D. Standardized State Components
Every data-driven screen must render one of these four states—never a blank screen:
1. Loading \rightarrow LoadingShimmer (smooth tonal pulse matching layout shape).
2. Empty \rightarrow EmptyStateView (clean vector icon, concise title, 1-line helper, optional CTA button).
3. Error \rightarrow ErrorStateView (plain-language message + working Retry action).
4. Content \rightarrow Actual screen UI.
5. Navigation & First-Launch Psychology
A. Adaptive Navigation (core/navigation/)
* Type-Safe Routes: Use @Serializable route objects/classes with Jetpack Navigation Compose.
* Floating Pill Bottom Bar: Default navigation bar for 2–4 top-level destinations; floats cleanly above the system gesture bar with pill-shaped active indicators.
* Optional Modal Side Drawer: Built into AppScaffold and controlled by AppConfig.enableSideDrawer. When false, no drawer icon or swipe gesture is rendered.
* Plug-in Registration: All top-level tabs and drawer destinations are declared in config/FeatureRegistry.kt.
B. Zero-Cognitive-Load Onboarding (features/onboarding/)
* Controlled by AppConfig.enableOnboarding and DataStore flag hasCompletedOnboarding.
* Psychology Rules:
   * Maximum 3 slides; 1 concept per slide.
   * Headlines strictly 5–7 words; body text max 2 short lines.
   * Always-visible top-right Skip button (zero forced friction).
   * Fluid shared-axis transition directly into the main workspace upon tapping "Get Started" or "Skip" (no jarring activity restart).
6. Offline-First Data, $0 Backup & Resilience
A. Data Flow & State Management
* Single Source of Truth: Room Database (AppDatabase.kt) holds structured data; PreferencesStore.kt (Jetpack DataStore) holds settings and flags.
* Reactive Flows: Repositories expose Flow<T>. ViewModels expose a single immutable StateFlow<UiState> using stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ...).
* Error Safety: Wrap all suspend I/O calls (DB writes, JSON export/import) in SafeResult<T> (Loading, Success, Error). Never swallow exceptions silently, and never let an I/O exception crash the UI thread.
B. $0 Cloud & Local Backup Strategy
* 1-Tap JSON Export / Import (BackupManager.kt):
   * Uses Android's native Storage Access Framework (SAF) (ActivityResultContracts.CreateDocument & OpenDocument) with Kotlinx Serialization.
   * Includes a schemaVersion: Int field in every exported .json file for forward compatibility.
   * Requires zero storage permissions and zero OAuth setup—the system file picker natively lets users save/restore directly to local storage or their own Google Drive.
   * Import requires a confirmation dialog before overwriting local data and validates JSON integrity before committing to Room.
* Automatic Cloud Backup: android:allowBackup="true" configured with res/xml/backup_rules.xml so Android automatically backs up up to 25 MB of encrypted Room/DataStore data to the user's Google account at $0 cost.
C. Connectivity & Crash Shield
* Offline Pill Banner (ConnectivityObserver.kt): Observes ConnectivityManager callbacks. When offline, smoothly animates a non-blocking "Offline mode" pill indicator—local features remain 100% usable.
* Global Crash Shield (CrashHandler.kt): Installs a Thread.UncaughtExceptionHandler that routes unexpected crashes to a lightweight recovery screen showing a friendly message, a "Copy Error Details" button, and a "Restart App" button.
7. Built-In Features Specification (features/)
A. Extension Points (config/)
* AppConfig.kt: Single object holding appName, developerName, developerTagline, primaryBrandColor, secondaryBrandColor, enableOnboarding, enableSideDrawer, defaultAmoledDark, donationUrl, privacyPolicyUrl, termsUrl, sourceRepoUrl, and supportEmail.
* FeatureRegistry.kt: Single registry mapping AppDestination routes to tab icons, string resource IDs, and composables.
B. The Golden Example (features/example/)
* A complete, working, offline-first sample feature (e.g., Quick Notes / Item Tracker) implementing:
   * ExampleEntity.kt + ExampleDao.kt (Room)
   * ExampleRepository.kt (CRUD + JSON backup hook)
   * ExampleViewModel.kt (StateFlow, SafeResult, UDF actions)
   * ExampleScreen.kt (uses AppScaffold, LazyColumn with unique key, EmptyStateView, AppHaptics, and Material 3 Expressive components).
C. Settings & Developer Branding Suite (features/settings/)
1. Appearance: Theme selector (System / Light / Pure AMOLED), Material You Dynamic Color toggle, Haptics toggle.
2. Language: Per-App Language Picker wired to AppCompatDelegate.setApplicationLocales() (works natively on Android 13+ with backport support).
3. Backup & Restore: 1-tap Export JSON Backup and Import JSON Backup (SAF) with last-backup timestamp.
4. Developer About & Legal:
   * Premium Developer Branding Card (Studio name, tagline, app version badge).
   * Voluntary Support / Donate button (clearly labeled as voluntary support; opens external link from AppConfig.donationUrl).
   * In-app Terms & Conditions, Privacy Policy, and Open-Source License viewers.
   * Send Feedback action (launches email intent pre-filled with App Version, Android OS version, and Device Model).
8. Debug Isolation & Release Safety
* Strict Source-Set Separation: The hidden Debug Panel (unlocked by tapping App Version 7 times in Settings) must reside exclusively in app/src/debug/java/.../DebugPanel.kt.
* Release Guarantee: app/src/release/java/.../DebugPanel.kt exposes the exact same function signature as an empty no-op. Debug tools physically do not exist in release .apk/.aab builds.
* Debug Panel Capabilities: Simulate Offline Mode, force Loading/Empty/Error states, reset Onboarding flag, and Wipe Local Room DB in 1 tap.
9. 120Hz Performance & Battery Guardrails
Every feature generated by AI must obey these rules:
1. Lifecycle-Aware Collection: Always use collectAsStateWithLifecycle() in Composables. BANNED: raw collectAsState() (wastes battery when app is backgrounded).
2. Mandatory List Keys: Every LazyColumn and LazyRow items(...) block must specify a stable unique key = { it.id } and contentType where applicable to maintain locked 120Hz scrolling.
3. Zero Main-Thread I/O: All Room queries, DataStore writes, and JSON serialization must run on Dispatchers.IO or Room's built-in suspend dispatchers.
4. Stable UI Models: Annotate UI state classes with @Immutable or use standard Kotlin data class with immutable List (never MutableList inside StateFlow).
5. Lazy Startup: AppContainer.kt initializes Room and repositories with by lazy so the first frame draws immediately.
10. Parked Optional Recipes (docs/recipes/)
Do not include these in Skeleton_v1.0. They are added per-project only when explicitly requested:
* RECIPE_GOOGLE_SIGNIN.md — Sign in with Google (Android Credential Manager)
* RECIPE_PLAY_BILLING_REVENUECAT.md — Play Store Monetization (Play Billing + RevenueCat)
* RECIPE_SUPABASE_EDGE.md — Supabase Auth + Edge Functions (for online/AI compute Pro features)
* RECIPE_UPDATES.md — GitHub Releases Checker (FOSS) or Google Play In-App Updates (Play Store)
* RECIPE_BIOMETRICS.md — Fingerprint / Face Unlock gate
* RECIPE_FIREBASE_NATIVE.md — Crashlytics & Remote Config (via AI Studio native integration)
---

### How to Use This File Immediately
1. Keep this exact file saved locally on your computer (or in a new empty GitHub repo under `docs/ARCHITECTURE.md`).
2. Whenever you start **any** prompt in Google AI Studio or Claude, begin with:
  > *"Read `docs/ARCHITECTURE.md` strictly. List the files you will create or change before writing code. Do not modify `core/` or add unapproved dependencies."*

<FollowUp label="Ready for the 4 sequential copy-paste prompts to build Skeleton_v1.0 inside Google AI Studio?" query="Generate the 4 sequential copy-paste prompts to build Skeleton_v1.0 step-by-step in Google AI Studio, plus docs/ADD_FEATURE.md and docs/NEW_APP_CHECKLIST.md."/>