# MyAppBuilder (Native Android Java Edition)

## Setup Instructions
1. Extract `MyAppBuilder_Android_Java.zip`.
2. Open **Android Studio** -> **Open** -> Select `MyAppBuilder_Android`.
3. Let Gradle sync (compileSdk 34, minSdk 24, Java 17).
4. Run on an Android Emulator or physical device (Android 7.0+).

## Architecture
- **Language:** 100% Java (MVVM + ViewBinding)
- **Persistence:** Room Database (`app_builder_db`) with pre-seeded 24 Guides, 19 FAQs, 10 Glossary Terms, Sample Projects, and Wallet Transactions.
- **Navigation:** DrawerLayout + NavigationView + Jetpack Navigation Component (`nav_graph.xml`).
