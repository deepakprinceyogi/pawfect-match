# Pawfect Match

**Your Lifestyle. Your Companion. Your Perfect Match.**

Pawfect Match is a native, offline-first Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3** that helps people worldwide discover dog breeds suited to their home, routine, family, climate, and budget using transparent lifestyle criteria—no mandatory login, no paid APIs, and no random AI scores.

---

## Phase 1 Features Implemented

- **Splash Screen**: Animated custom paw-print & leaf logo with warm botanical styling and automatic routing to Onboarding or Home.
- **Onboarding Screen**: Full-bleed editorial dog photography, clear explanation of how transparent matching works, and **Start Matching** / **Explore Breeds** actions.
- **Home Screen**: Personalized welcome greeting, live **Lifestyle Assessment** progress card, quick tiles for **Explore Breeds** and **Saved Favorites**, featured photographed companions carousel, and an expandable **How Pawfect Match Works** guide.
- **Lifestyle Questionnaire Foundation**: Multi-step assessment spanning all **20 requested lifestyle categories** with single-select and multi-select cards, progress bar, inline answer validation, smooth slide/fade transitions, category jump sheet, local DataStore auto-save, and a **Saved Lifestyle Profile** summary.
- **Breed Explorer & Detail Screens**: Local JSON catalog (`app/src/main/assets/breeds.json`) featuring **18 worldwide breeds**, including purebreds, mixed breeds (`Labradoodle`, `Cockapoo`, `Rescue Mixed Breed`), and regional varieties (`Indian Pariah Dog (Indie)`, `Shiba Inu`, `Rhodesian Ridgeback`, `Basenji`, `Xoloitzcuintli`). Supports instant search, category/size filtering, real bundled photography for featured breeds, graceful editorial fallbacks for breeds without bundled photos, trait meters, care/health/welfare guidance, and dynamic Metric/Imperial conversion.
- **Favorites Screen**: Persistent offline shortlist saved via Jetpack DataStore with sorting (`Name`, `Size`, `Energy`), heart toggle, and Undo snackbar.
- **Profile & Settings**: Editable local name & region, theme switcher (`System`, `Warm Light`, `Woodland Dark`), measurement unit toggle (`Metric` / `Imperial`), assessment reset, onboarding replay, About roadmap, and Privacy disclosure.

---

## Architecture

```
app/src/main/
├── assets/
│   ├── breeds.json              # Offline JSON breed catalog (ready for Phase 3: 100+ breeds)
│   └── questions.json           # 20 lifestyle category starter bank (ready for Phase 2: 40+ questions)
├── java/com/example/
│   ├── PawfectMatchApp.kt       # Application entry initializing AppContainer
│   ├── MainActivity.kt          # Edge-to-edge host activity
│   ├── di/AppContainer.kt       # Manual dependency injection container
│   ├── data/
│   │   ├── model/               # DogBreed, LifestyleQuestion, QuestionCategory, UserPreferences
│   │   ├── local/               # JsonAssetLoader (Moshi), PawfectPreferencesDataStore
│   │   └── repository/          # Breed, Questionnaire, Favorites, UserPreferences repositories
│   ├── domain/matching/
│   │   └── LifestyleMatchingEngine.kt  # Phase 4 transparent weighted scoring contract (no fake scores)
│   └── ui/
│       ├── theme/               # Warm Cream, Forest Green, Terracotta, Fraunces & Plus Jakarta Sans
│       ├── components/          # PawPrintMark, BreedVisual, TraitMeterRow, EmptyStateView
│       ├── viewmodel/           # Main, Breeds, Questionnaire, Favorites, Profile ViewModels
│       ├── navigation/          # Routes & adaptive PawfectAppShell (NavigationBar / NavigationRail)
│       └── screens/             # Splash, Onboarding, Home, Questionnaire, Explorer, Detail, Favorites, Profile
```

---

## Build Instructions

### Requirements
- Android Studio (latest stable supporting AGP `9.1.1`)
- JDK 11+
- Minimum Android SDK: **26 (Android 8.0)**
- Target/Compile SDK: **37**

### Steps
1. Open the project root directory in **Android Studio**.
2. Wait for Gradle to sync dependencies (no API keys or `google-services.json` required).
3. Run the `app` configuration on an emulator or physical Android device (API 26+).

### Command Line Build
```bash
./gradlew :app:assembleDebug
```

---

## Roadmap
- **Phase 2**: Expand `questions.json` to an adaptive 40+ question lifestyle assessment.
- **Phase 3**: Expand `breeds.json` to 100+ worldwide breeds, mixed breeds, and regional varieties.
- **Phase 4**: Implement deterministic weighted scoring and welfare warnings behind `LifestyleMatchingEngine`.
- **Phase 5**: Add side-by-side breed comparisons and personalized match explanations.
- **Phase 6**: Full test suite, performance optimization, and Play Store release preparation.
