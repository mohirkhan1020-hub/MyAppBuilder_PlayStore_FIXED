package com.myappbuilder.data.local;

import com.myappbuilder.data.model.*;
import java.util.ArrayList;
import java.util.List;

public class SeedDataGenerator {
    public static void populateInitialData(AppDao dao) {
        // 24 Guides
        List<Guide> guides = new ArrayList<>();
        guides.add(new Guide("1. Create account & sign in", "Getting Started", "Create your developer workspace.", "Register with email or social login to sync projects and cloud builds.", false));
        guides.add(new Guide("2. Dashboard guide", "Getting Started", "Overview of stats, wallet & shortcuts.", "Monitor project counts, wallet credits, active subscription, and daily builds.", false));
        guides.add(new Guide("3. My Projects guide", "Getting Started", "Create, search, edit, and clone apps.", "Manage all local projects in Grid or List mode with instant search filtering.", false));
        guides.add(new Guide("4. Website to App guide", "Build Apps", "Turn any HTTPS website into an APK.", "Provide a responsive HTTPS URL and app name to generate a WebView Android app.", false));
        guides.add(new Guide("5. Code Editor guide", "Build Apps", "Write HTML, CSS, JS with line numbers.", "Use the tabbed code editor with syntax formatting and instant live preview.", false));
        guides.add(new Guide("6. Preview guide", "Build Apps", "Test on Phone, Tablet, and Desktop.", "Switch device frames to verify responsive CSS layouts before building.", false));
        guides.add(new Guide("7. Build APK guide", "Build Apps", "Configure permissions and compile APK.", "Set package name, versionCode, permissions, and compile release packages.", false));
        guides.add(new Guide("8. Pick right features", "Build Apps", "Configure WebView & display settings.", "Enable Pull-to-Refresh, DOM Storage, and JavaScript engine flags.", false));
        guides.add(new Guide("9. Signing key guide", "Build Apps", "Sign APKs for Android installation.", "Android requires every APK/AAB to be signed with a cryptographic key.", false));
        guides.add(new Guide("10. Encryption guide", "Tools", "Encrypt HTML/JS assets with AES-256-GCM.", "PRO Feature: Protects bundled web assets from reverse engineering.", true));
        guides.add(new Guide("11. Bottom navigation guide", "Build Apps", "Add native tab bars to WebView apps.", "Configure bottom navigation tabs in Build Options for native app feel.", false));
        guides.add(new Guide("12. Templates guide", "Getting Started", "Start quickly from ready UI templates.", "Browse store, news, and portfolio templates and clone with one tap.", false));
        guides.add(new Guide("13. Lab guide", "Tools", "Explore & clone public community apps.", "Discover projects built by other developers and clone them into My Projects.", false));
        guides.add(new Guide("14. File Manager guide", "Tools", "Import & manage local asset files.", "Upload images, icons, and archives directly into your local workspace.", false));
        guides.add(new Guide("15. GitHub Build guide", "GitHub Build", "Compile Java/Kotlin Gradle repositories.", "Connect your GitHub repo and run automated cloud Gradle builds.", false));
        guides.add(new Guide("16. GitHub editor guide", "GitHub Build", "Edit build.gradle dependencies.", "Customize SDK versions and dependencies before triggering CI workflows.", false));
        guides.add(new Guide("17. Signing keystore guide", "GitHub Build", "Manage .jks release keystores.", "Store and back up your release keystore safely for future Play Store updates.", false));
        guides.add(new Guide("18. Wallet guide", "Account", "Top up funds via bKash, Nagad, Card.", "Add funds with your TrxID to purchase Pro plans and build credits.", false));
        guides.add(new Guide("19. Subscription guide", "Account", "Upgrade to Pro for full toolset.", "Unlock AES-256 encryption, App Lock, Push Notifications, and AdMob.", true));
        guides.add(new Guide("20. Payments history guide", "Account", "Track TrxID and payment statuses.", "Filter Success, Pending, and Failed payments and inspect receipts.", false));
        guides.add(new Guide("21. Push Notifications guide", "Account", "Broadcast FCM alerts to app users.", "PRO Feature: Send targeted push notifications to all installed devices.", true));
        guides.add(new Guide("22. Settings guide", "Account", "Manage profile, theme & auto-save.", "Switch DayNight theme, edit profile info, and toggle auto-save.", false));
        guides.add(new Guide("23. Icon Library guide", "Tools", "Search and copy Material icons.", "Tap any icon in the 4-column grid to copy its icon resource name.", false));
        guides.add(new Guide("24. Secure Converter guide", "Tools", "Obfuscate HTML into Base64 loaders.", "Protect raw HTML markup by converting it into obfuscated JS output.", false));
        dao.insertGuides(guides);

        // 19 FAQs (17 from spec + 2 core)
        List<FaqItem> faqs = new ArrayList<>();
        faqs.add(new FaqItem("1. APK vs AAB", "APK is for direct device installation; AAB (Android App Bundle) is required for Google Play Store uploads."));
        faqs.add(new FaqItem("2. Release vs Debug", "Debug builds are for fast local testing. Release builds are signed and optimized for end users."));
        faqs.add(new FaqItem("3. Build failed — what to check", "Verify package name syntax (com.domain.app), valid HTTPS URLs, and Gradle dependency versions."));
        faqs.add(new FaqItem("4. Send app update", "Increase versionCode by +1, update versionName, sign with the same keystore, and rebuild."));
        faqs.add(new FaqItem("5. Camera/mic/location issue", "Check the required permissions inside Build Options -> Permissions before building."));
        faqs.add(new FaqItem("6. What is signing key", "A digital certificate proving the developer's identity and ensuring update integrity."));
        faqs.add(new FaqItem("7. Keystore lost — find new device", "Lost keystores cannot be recovered. Always keep an offline backup of your .jks file."));
        faqs.add(new FaqItem("8. Encryption safety", "AES-256-GCM provides authenticated encryption protecting bundled web assets from extraction."));
        faqs.add(new FaqItem("9. Passphrase on open", "Triggered when PRO App Lock is enabled in Build Options. Disable App Lock to remove it."));
        faqs.add(new FaqItem("10. Can't enable PRO features", "Upgrade to Pro on the Subscription screen to unlock Encryption, App Lock, Push, and Ads."));
        faqs.add(new FaqItem("11. Links open in browser", "External domains open in the system browser by default unless whitelisted in Web Engine."));
        faqs.add(new FaqItem("12. Projects/files disappeared", "Projects persist in local Room DB unless app storage/data is cleared in Android settings."));
        faqs.add(new FaqItem("13. Payment Pending", "bKash/Nagad TrxID verification typically completes within 5–15 minutes."));
        faqs.add(new FaqItem("14. Lost keystore/password", "If enrolled in Google Play App Signing, request an upload key reset via Play Console."));
        faqs.add(new FaqItem("15. Admin can see projects?", "No. Private projects remain locally on your device unless shared to the Lab."));
        faqs.add(new FaqItem("16. GitHub files safe?", "GitHub tokens are stored locally in SharedPreferences and sent only over HTTPS."));
        faqs.add(new FaqItem("17. Use own code?", "Yes, write custom HTML/CSS/JS in Code Editor or inject scripts via Build Options."));
        faqs.add(new FaqItem("18. Offline caching support", "Enable DOM Storage and Cache Mode in Web Engine settings for offline support."));
        faqs.add(new FaqItem("19. Supported Android versions", "Generated APKs support Android 7.0 (API 24) through Android 14 (API 34)."));
        dao.insertFaqs(faqs);

        // 10 Glossary Terms
        List<GlossaryItem> glossary = new ArrayList<>();
        glossary.add(new GlossaryItem("APK", "Android Package Kit — installable Android application binary."));
        glossary.add(new GlossaryItem("AAB", "Android App Bundle — Google Play publishing format."));
        glossary.add(new GlossaryItem("Package name", "Unique reverse-domain application ID (e.g., com.myappbuilder.app)."));
        glossary.add(new GlossaryItem("Version name/code", "Display version string (1.0.0) and internal integer build number (1)."));
        glossary.add(new GlossaryItem("WebView", "Chromium-based Android view component for rendering web apps."));
        glossary.add(new GlossaryItem("Keystore", "Encrypted certificate file (.jks) used to sign Android releases."));
        glossary.add(new GlossaryItem("Gradle", "Build automation system used to compile Android Java/Kotlin projects."));
        glossary.add(new GlossaryItem("GitHub Actions", "Cloud CI/CD runners used to build APKs from GitHub repositories."));
        glossary.add(new GlossaryItem("Interstitial", "Full-screen AdMob advertisement shown during screen transitions."));
        glossary.add(new GlossaryItem("TrxID", "Unique transaction reference code from bKash, Nagad, or bank cards."));
        dao.insertGlossary(glossary);

        // Sample Projects & Public Lab Projects
        dao.insertProject(new Project("ShopEase Mobile", "Web2App",
                "<h1>ShopEase</h1><p>Fast mobile commerce app.</p>",
                "body { font-family: sans-serif; padding: 20px; }",
                "console.log('Ready');",
                "https://example.com", "com.shopease.mobile", "1.0.0", 1,
                "ic_globe", "INTERNET,CAMERA", false));

        dao.insertProject(new Project("Crypto Tracker Pro", "Lab",
                "<h1>BTC: $95,400</h1><p>Live community ticker.</p>",
                "body { background:#0f172a; color:#38bdf8; text-align:center; padding:40px; }",
                "", "", "com.lab.crypto", "1.1.0", 2,
                "ic_code", "INTERNET", true));

        dao.insertProject(new Project("Daily News Reader", "Lab",
                "<h1>Top Headlines</h1><article>Android 15 features released...</article>",
                "body { font-family: Georgia, serif; padding: 16px; }",
                "", "", "com.lab.news", "1.0.4", 4,
                "ic_folder", "INTERNET", true));

        // Sample Payments & Wallet Trx
        dao.insertPayment(new Payment(1000, "bKash", "TRX99812A", "Success", "2026-12-12"));
        dao.insertPayment(new Payment(500, "Nagad", "TRX55410B", "Pending", "2026-12-15"));
        dao.insertPayment(new Payment(990, "Card", "TRX10293C", "Failed", "2026-12-10"));

        dao.insertWalletTransaction(new WalletTransaction(1000, "credit", "bKash Top-up (TRX99812A)", "2026-12-12"));
        dao.insertWalletTransaction(new WalletTransaction(250, "credit", "Developer Signup Bonus", "2026-12-01"));
    }
}
