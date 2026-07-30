# MoneyLeak AI — Architecture Diagrams

Companion diagrams to `PROJECT_ANALYSIS.md`. All diagrams are Mermaid and reflect the codebase as analyzed on 2026-07-27.

---

## 1. High-Level Layer Architecture

```mermaid
graph TB
    subgraph UI["UI / Presentation Layer"]
        NAV["ui/screens/MoneyLeakScreens.kt<br/>NavHost + Bottom Nav + Settings screen"]
        THEME["ui/theme/Theme.kt<br/>MoneyLeakTheme"]
        subgraph FEATURES["feature/*/presentation"]
            AUTH_UI["auth<br/>LoginScreen + LoginViewModel"]
            DASH_UI["dashboard<br/>DashboardScreen + ViewModel"]
            EXP_UI["expense<br/>ExpenseListScreen/ViewModel<br/>AddExpenseScreen/ViewModel"]
            BUD_UI["budget<br/>BudgetScreen/ViewModel<br/>AddBudgetScreen/ViewModel"]
            CAT_UI["category<br/>CategoryListScreen/ViewModel"]
            SET_UI["settings<br/>SettingsViewModel"]
            SMS_UI["sms<br/>SmsScannerScreen/ViewModel"]
        end
    end

    subgraph DOMAIN["Domain Layer (pure Kotlin)"]
        MODELS["model/<br/>Expense, Category, Budget,<br/>AppSettings, DashboardSummary, ExpenseFilters"]
        REPO_IF["repository/ (interfaces)<br/>ExpenseRepository, CategoryRepository,<br/>BudgetRepository, AppSettingsRepository"]
        USECASES["usecase/<br/>AddExpenseUseCase, GetDashboardSummaryUseCase,<br/>GetBudgetsUseCase, CheckBudgetAlertUseCase, ..."]
        SMSDOMAIN["sms/<br/>SmsParser, SmsExpenseDetector,<br/>SensitiveSmsFilter, MerchantRecognizer,<br/>CategoryDetector, DuplicateChecker"]
    end

    subgraph DATA["Data Layer"]
        ROOMREPO["repository/<br/>RoomExpenseRepository, RoomCategoryRepository,<br/>RoomBudgetRepository"]
        DSREPO["settings/<br/>DataStoreAppSettingsRepository"]
        LOCAL["local/<br/>MoneyLeakDatabase, DAOs, Entities, Migrations"]
        SMSWORKER["sms/SmsScanWorker<br/>(Hilt CoroutineWorker)"]
        AUTHSVC["auth/GoogleAuthService"]
    end

    subgraph DI["di/ (Hilt Modules)"]
        APPMOD["AppModule<br/>Room DB/DAOs, WorkManager"]
        REPOMOD["RepositoryModule<br/>@Binds interface -> impl"]
    end

    subgraph PLATFORM["Android Platform / External"]
        ROOMDB[("SQLite: moneyleak.db")]
        DATASTORE[("DataStore: app_settings")]
        SMSPROVIDER[("content://sms/inbox")]
        WORKMANAGER["WorkManager"]
        FIREBASE["Firebase Auth /<br/>Crashlytics / Analytics"]
        CREDMAN["Credential Manager /<br/>Google Identity"]
    end

    FEATURES --> USECASES
    FEATURES --> MODELS
    NAV --> FEATURES
    NAV --> THEME

    USECASES --> REPO_IF
    USECASES --> MODELS
    SMSDOMAIN --> REPO_IF
    SMSDOMAIN --> MODELS

    REPOMOD -. binds .-> REPO_IF
    REPOMOD -. binds .-> ROOMREPO
    REPOMOD -. binds .-> DSREPO

    ROOMREPO --> LOCAL
    LOCAL --> ROOMDB
    DSREPO --> DATASTORE
    SMSWORKER --> SMSDOMAIN
    SMSWORKER --> SMSPROVIDER
    SMSWORKER -. managed by .-> WORKMANAGER
    AUTHSVC --> FIREBASE
    AUTHSVC --> CREDMAN

    AUTH_UI --> AUTHSVC
    SET_UI --> AUTHSVC
    SMS_UI --> WORKMANAGER

    APPMOD --> LOCAL
    APPMOD --> WORKMANAGER

    classDef domain fill:#0F766E,color:#fff,stroke:#0F766E
    classDef data fill:#2563EB,color:#fff,stroke:#2563EB
    classDef ui fill:#7C3AED,color:#fff,stroke:#7C3AED
    classDef platform fill:#64748B,color:#fff,stroke:#64748B
    classDef di fill:#F97316,color:#fff,stroke:#F97316

    class MODELS,REPO_IF,USECASES,SMSDOMAIN domain
    class ROOMREPO,DSREPO,LOCAL,SMSWORKER,AUTHSVC data
    class NAV,THEME,AUTH_UI,DASH_UI,EXP_UI,BUD_UI,CAT_UI,SET_UI,SMS_UI ui
    class ROOMDB,DATASTORE,SMSPROVIDER,WORKMANAGER,FIREBASE,CREDMAN platform
    class APPMOD,REPOMOD di
```

---

## 2. Module / Package Dependency Direction

```mermaid
graph LR
    ui_screens["ui.screens"] --> feature
    feature["feature.*.presentation"] --> domain_usecase
    feature --> domain_model
    domain_usecase["domain.usecase"] --> domain_repository
    domain_usecase --> domain_model["domain.model"]
    domain_sms["domain.sms"] --> domain_repository
    domain_sms --> domain_model
    data_repository["data.repository"] -.implements.-> domain_repository["domain.repository"]
    data_settings["data.settings"] -.implements.-> domain_repository
    data_local["data.local (Room)"] --> data_repository
    data_sms["data.sms (Worker)"] --> domain_sms
    data_auth["data.auth (GoogleAuthService)"] --> feature
    di["di (Hilt modules)"] -.wires.-> data_repository
    di -.wires.-> data_local
    di -.wires.-> domain_repository

    style domain_model fill:#0F766E,color:#fff
    style domain_repository fill:#0F766E,color:#fff
    style domain_usecase fill:#0F766E,color:#fff
    style domain_sms fill:#0F766E,color:#fff
    style data_repository fill:#2563EB,color:#fff
    style data_settings fill:#2563EB,color:#fff
    style data_local fill:#2563EB,color:#fff
    style data_sms fill:#2563EB,color:#fff
    style data_auth fill:#2563EB,color:#fff
    style feature fill:#7C3AED,color:#fff
    style ui_screens fill:#7C3AED,color:#fff
    style di fill:#F97316,color:#fff
```

**Rule enforced by convention (not by Gradle module boundaries, since this is a single `:app` module):** `domain.*` never imports `data.*`, `feature.*`, or Android framework classes (aside from `javax.inject.Inject`). Dependencies always point inward toward `domain`.

---

## 3. Navigation Graph

```mermaid
stateDiagram-v2
    [*] --> login

    login --> dashboard: signUpWithBasicDetails() /<br/>continueWithGoogle() succeeds<br/>(popUpTo login inclusive)

    state "Bottom Nav Tabs" as tabs {
        dashboard
        expense_list
        budget
        monthly_insight
        settings
    }

    dashboard --> expense_list: tab switch
    dashboard --> budget: tab switch
    dashboard --> monthly_insight: tab switch
    dashboard --> settings: tab switch

    expense_list --> add_expense: FAB tap
    add_expense --> expense_list: onExpenseSaved()<br/>(popUpTo add_expense inclusive)
    expense_list --> edit_expense: row tap / Edit menu item
    edit_expense --> expense_list: onExpenseSaved()<br/>(popBackStack)

    budget --> add_budget: "Add budget" button
    add_budget --> budget: onBudgetSaved()<br/>(popBackStack)
    budget --> category_list: "Categories" button
    category_list --> budget: back

    settings --> sms_scanner: "Scan SMS expenses" action
    sms_scanner --> settings: back button

    settings --> login: deleteProfile()<br/>(sign out / delete profile)<br/>triggers isSignedIn=false guard

    note right of monthly_insight
        Static placeholder screen
        ("Insights coming soon")
        No real data wired
    end note

    note right of login
        subscription route + SubscriptionScreen
        exist but are never navigated to
        from any UI element (orphaned)
    end note
```

---

## 4. Database Entity-Relationship Diagram

```mermaid
erDiagram
    CATEGORIES ||--o{ BUDGETS : "categoryId FK (ON DELETE CASCADE)"
    CATEGORIES {
        long id PK
        string name
        string icon
        string color
        boolean isDefault
    }

    BUDGETS {
        long id PK
        long categoryId FK
        long monthlyLimit "paise"
        string month "yyyy-MM"
        float alertThreshold "0.1-1.0"
        long createdAt
    }

    EXPENSES {
        long id PK
        string merchant
        string category "denormalized string, NOT FK"
        long amountPaise
        string paymentMode
        long createdAtMillis
        string sourceHash "nullable; v3+; SMS dedupe key"
    }

    CATEGORIES ..{ EXPENSES : "matched by name (String equality), not FK"
```

**Schema version history:**

```mermaid
timeline
    title Room Schema Evolution (MoneyLeakDatabase)
    v1 : expenses table only (merchant, category, amountPaise, paymentMode, createdAtMillis)
    v2 (MIGRATION_1_2) : + categories table : + budgets table (FK to categories, CASCADE delete) : + budgets unique index (categoryId, month)
    v3 (MIGRATION_2_3) : + expenses.sourceHash column (nullable TEXT, enables SMS dedupe + source filter)
```

---

## 5. SMS Expense Detection Pipeline

```mermaid
flowchart TD
    START(["SmsScannerViewModel.startScan()"]) --> ENQUEUE["WorkManager.enqueueUniqueWork<br/>(REPLACE policy)"]
    ENQUEUE --> WORKER["SmsScanWorker.doWork()"]
    WORKER --> PERM{"READ_SMS<br/>permission granted?"}
    PERM -- No --> FAIL["Result.failure(error)"]
    PERM -- Yes --> QUERY["Query content://sms/inbox<br/>latest N messages (default 1000)"]
    QUERY --> LOOP["For each SMS (address, body, date)"]

    LOOP --> DETECT["SmsExpenseDetector.detectAndSaveWithResult()"]
    DETECT --> PARSE["SmsParser.parseResult(rawSms)"]

    PARSE --> CLASSIFY{"Regex classification"}
    CLASSIFY -- "OTP/password/CVV/login" --> SENSITIVE(["Sensitive<br/>(never stored)"])
    CLASSIFY -- "offer/discount/cashback/promo" --> NOTXN1(["NotTransaction"])
    CLASSIFY -- "amount due / min due" --> NOTXN2(["NotTransaction<br/>(credit card due reminder)"])
    CLASSIFY -- "payment received on card" --> NOTXN3(["NotTransaction<br/>(credit card payment)"])
    CLASSIFY -- "FASTag + low balance" --> NOTXN4(["NotTransaction<br/>(low balance)"])
    CLASSIFY -- "FASTag + paid at + toll plaza" --> FASTAG["Parsed as Expense<br/>category=Travel/Toll"]
    CLASSIFY -- "spent/paid/debited/withdrawn/purchase" --> EXPENSESIG["parseExpenseResult()"]
    CLASSIFY -- "credited/received/deposited/salary" --> NOTXN5(["NotTransaction<br/>(income)"])
    CLASSIFY -- "balance-only message" --> NOTXN6(["NotTransaction<br/>(low balance)"])
    CLASSIFY -- "no signal matched" --> UNKNOWN(["NotTransaction<br/>(unknown)"])

    EXPENSESIG --> BLOCKED{"blocked phrase?<br/>(outstanding/credit limit/offer)"}
    BLOCKED -- Yes --> UNSUPPORTED1(["ParsedUnsupported"])
    BLOCKED -- No --> EXTRACT["extract amount + merchant + payment mode"]
    EXTRACT --> HASFIELDS{"amount & merchant found?"}
    HASFIELDS -- No --> UNSUPPORTED2(["ParsedUnsupported"])
    HASFIELDS -- Yes --> RECOGNIZE

    FASTAG --> RECOGNIZE["MerchantRecognizer.recognize()<br/>(known merchant list)"]
    RECOGNIZE --> CATEGORIZE["CategoryDetector.detectCategory()<br/>(merchant -> category map)"]
    CATEGORIZE --> PAYMODE{"payment mode<br/>resolved?"}
    PAYMODE -- No/Unknown --> UNSUPPORTED3(["ParsedUnsupported"])
    PAYMODE -- Yes --> HASH["DuplicateChecker.createHash()<br/>SHA-256(amount|merchant|date|smsTimestamp)"]

    HASH --> DUPCHECK{"existsBySourceHash()?"}
    DUPCHECK -- Yes --> UPDATECAT["If category resolved better than<br/>'Uncategorized', backfill existing row"]
    UPDATECAT --> DUP(["Duplicate"])
    DUPCHECK -- No --> SAVE["ExpenseRepository.saveExpense()<br/>(new row, sourceHash set)"]
    SAVE --> SAVED(["Saved(DetectedSmsExpense)"])

    LOOP -.-> PROGRESS["setProgress() every 25 messages<br/>(scanned/detected/duplicate/sensitive/unsupported counts)"]
    PROGRESS -.-> UISTATE["SmsScannerViewModel.uiState<br/>(via getWorkInfosForUniqueWorkFlow)"]

    SENSITIVE & NOTXN1 & NOTXN2 & NOTXN3 & NOTXN4 & NOTXN5 & NOTXN6 & UNKNOWN & UNSUPPORTED1 & UNSUPPORTED2 & UNSUPPORTED3 & DUP & SAVED --> LOOP
    LOOP --> DONE["Result.success(final counts)"]

    classDef terminal fill:#DC2626,color:#fff
    classDef good fill:#16A34A,color:#fff
    class SENSITIVE,NOTXN1,NOTXN2,NOTXN3,NOTXN4,NOTXN5,NOTXN6,UNKNOWN,UNSUPPORTED1,UNSUPPORTED2,UNSUPPORTED3,DUP terminal
    class SAVED good
```

---

## 6. Authentication Sequence (Google Sign-In)

```mermaid
sequenceDiagram
    actor User
    participant LoginScreen
    participant LoginViewModel
    participant GoogleAuthService
    participant CredentialManager
    participant FirebaseAuth
    participant AppSettingsRepository as SettingsRepo (DataStore)

    User->>LoginScreen: Tap "Continue with Google"
    LoginScreen->>LoginViewModel: continueWithGoogle(activity)
    LoginViewModel->>GoogleAuthService: signIn(activity)
    GoogleAuthService->>GoogleAuthService: resolveWebClientId()<br/>(from google-services.json)

    alt webClientId blank
        GoogleAuthService-->>LoginViewModel: throw GoogleSignInConfigException
        LoginViewModel-->>LoginScreen: errorMessage set
    else webClientId present
        GoogleAuthService->>CredentialManager: getCredential(filterByAuthorizedAccounts=true)
        alt authorized account found
            CredentialManager-->>GoogleAuthService: GoogleIdTokenCredential
        else no authorized account
            GoogleAuthService->>CredentialManager: getCredential(filterByAuthorizedAccounts=false)
            CredentialManager-->>GoogleAuthService: GoogleIdTokenCredential (account picker)
        end
        GoogleAuthService->>FirebaseAuth: signInWithCredential(GoogleAuthProvider credential)
        FirebaseAuth-->>GoogleAuthService: FirebaseUser (displayName, email)
        GoogleAuthService-->>LoginViewModel: GoogleAccountProfile(name, email)
        LoginViewModel->>SettingsRepo: saveProfile(authProvider="Google", city="", income=0)
        SettingsRepo-->>LoginViewModel: settings Flow emits updated AppSettings
        LoginViewModel-->>LoginScreen: uiState.isSignedIn = true
        LoginScreen->>LoginScreen: LaunchedEffect triggers onSignedIn()<br/>-> navigate to dashboard
    end
```

---

## 7. Reactive Read-Side Data Flow (Dashboard Example)

```mermaid
flowchart LR
    subgraph Room
        EDAO["ExpenseDao.observeExpenses()<br/>Flow&lt;List&lt;ExpenseEntity&gt;&gt;"]
    end
    subgraph DataStore
        SDS["appSettingsDataStore.data<br/>Flow&lt;Preferences&gt;"]
    end

    EDAO --> ERepo["RoomExpenseRepository<br/>.map { toDomain() }"]
    SDS --> SRepo["DataStoreAppSettingsRepository<br/>.map { AppSettings(...) }"]

    ERepo --> UC["GetDashboardSummaryUseCase<br/>combine(expenses, settings) { ... }"]
    SRepo --> UC

    UC --> CALC["Filter current-month expenses<br/>Sum totals, group by category/merchant<br/>Compute leakage (Food+Shopping+Subscription)<br/>Take top 5 recent, top 4 categories"]

    CALC --> VM["DashboardViewModel<br/>.stateIn(WhileSubscribed 5s)"]
    VM --> STATE["DashboardUiState<br/>(isLoading, summary, errorMessage)"]
    STATE --> SCREEN["DashboardScreen (Compose)<br/>collectAsStateWithLifecycle()"]
    SCREEN --> RENDER["BalanceHeroCard, SpendingOverviewTile,<br/>RecentExpenseRow"]

    style UC fill:#0F766E,color:#fff
    style ERepo fill:#2563EB,color:#fff
    style SRepo fill:#2563EB,color:#fff
    style VM fill:#7C3AED,color:#fff
    style SCREEN fill:#7C3AED,color:#fff
```

---

## 8. Dependency Injection Graph (Hilt)

```mermaid
graph TB
    APP["MoneyLeakAiApplication<br/>@HiltAndroidApp<br/>implements Configuration.Provider"]
    ACT["MainActivity<br/>@AndroidEntryPoint"]

    subgraph SingletonComponent
        APPMOD["AppModule (@Module)"]
        REPOMOD["RepositoryModule (@Module, abstract)"]
    end

    APPMOD -->|"@Provides @Singleton"| ROOMDB["MoneyLeakDatabase<br/>(Room.databaseBuilder + migrations)"]
    APPMOD -->|"@Provides"| EDAO["ExpenseDao"]
    APPMOD -->|"@Provides"| CDAO["CategoryDao"]
    APPMOD -->|"@Provides"| BDAO["BudgetDao"]
    APPMOD -->|"@Provides @Singleton"| WM["WorkManager"]
    ROOMDB --> EDAO
    ROOMDB --> CDAO
    ROOMDB --> BDAO

    REPOMOD -->|"@Binds @Singleton"| EREPO["ExpenseRepository<br/>= RoomExpenseRepository"]
    REPOMOD -->|"@Binds @Singleton"| CREPO["CategoryRepository<br/>= RoomCategoryRepository"]
    REPOMOD -->|"@Binds @Singleton"| BREPO["BudgetRepository<br/>= RoomBudgetRepository"]
    REPOMOD -->|"@Binds @Singleton"| SREPO["AppSettingsRepository<br/>= DataStoreAppSettingsRepository"]

    EDAO --> EREPO
    CDAO --> CREPO
    BDAO --> BREPO

    subgraph ViewModelComponent
        VM1["LoginViewModel"]
        VM2["DashboardViewModel"]
        VM3["ExpenseListViewModel / AddExpenseViewModel"]
        VM4["BudgetViewModel / AddBudgetViewModel"]
        VM5["CategoryListViewModel"]
        VM6["SettingsViewModel"]
        VM7["SmsScannerViewModel"]
    end

    EREPO --> VM3
    CREPO --> VM5
    BREPO --> VM4
    SREPO --> VM1
    SREPO --> VM6
    WM --> VM7

    APP -->|"HiltWorkerFactory"| WORKERCFG["Configuration.Provider<br/>(enables Hilt-injected Workers)"]
    WORKERCFG --> SMSWORKER["SmsScanWorker<br/>@HiltWorker"]
    EREPO --> SMSWORKER

    ACT --> APP

    classDef mod fill:#F97316,color:#fff
    classDef singleton fill:#2563EB,color:#fff
    classDef vm fill:#7C3AED,color:#fff
    class APPMOD,REPOMOD mod
    class ROOMDB,EDAO,CDAO,BDAO,WM,EREPO,CREPO,BREPO,SREPO singleton
    class VM1,VM2,VM3,VM4,VM5,VM6,VM7 vm
```
