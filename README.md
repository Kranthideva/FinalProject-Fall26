# Final Project Starter Template - Android Application Development

## A. Project Overview
This repository serves as the official starter template for students' final Android development projects. It provides a clean, pre-configured foundation using modern Android development practices (Jetpack Compose, Material 3, Architecture Components, Retrofit, and Firebase Firestore) without implementing specific application features or business logic. 

Students will build upon this template across three milestones to implement their approved REST API and Firebase Firestore functionality.

---

## B. Technologies & Dependencies
The project is configured using Kotlin DSL and Gradle Version Catalogs (`gradle/libs.versions.toml`) with the following core libraries:

### Jetpack Compose & UI
- **Compose BOM** (Bill of Materials)
- **Material 3**
- **Jetpack Compose UI, Graphics, & Tooling Preview**
- **Activity Compose**
- **Navigation Compose** (`androidx.navigation:navigation-compose`)

### Networking
- **Retrofit** (`com.squareup.retrofit2:retrofit`)
- **Gson Converter** (`com.squareup.retrofit2:converter-gson`)

### Architecture & Coroutines
- **Lifecycle ViewModel & Runtime** (`androidx.lifecycle:lifecycle-viewmodel-ktx`, `androidx.lifecycle:lifecycle-runtime-ktx`)
- **ViewModel Compose & Runtime Compose** (`androidx.lifecycle:lifecycle-viewmodel-compose`, `androidx.lifecycle:lifecycle-runtime-compose`)
- **Kotlin Coroutines** (`kotlinx-coroutines-core`, `kotlinx-coroutines-android`)

### Firebase
- **Firebase BoM** (`com.google.firebase:firebase-bom`)
- **Firebase Firestore** (`com.google.firebase:firebase-firestore`)
- **Google Services Gradle Plugin** (`com.google.gms.google-services`)

---

## C. Project Structure & Package Breakdown
The project follows a clean and consistent package structure under `com.example.finalproject_fall26/`:

```text
com.example.finalproject_fall26/
│
├── data/
│   ├── remote/
│   │   ├── api/          # Retrofit configuration (RetrofitInstance.kt) & API service interfaces
│   │   └── model/        # REST API response and request data classes
│   ├── firebase/         # Firebase Firestore data models and helper utilities
│   └── repository/       # Repositories coordinating REST API and Firestore data sources
│
├── viewmodel/            # ViewModels holding UI state and business logic
│
└── ui/
    ├── navigation/       # Navigation Compose setup (NavGraph.kt, Screen routes)
    ├── screens/          # Composable screens (HomeScreen.kt, DetailScreen.kt, etc.)
    ├── components/       # Reusable UI components (buttons, cards, list items)
    └── theme/            # Material 3 theme configuration (Color.kt, Theme.kt, Type.kt)
```

### Explanation of Packages:
1. **`data/remote/api/`**: Contains `RetrofitInstance.kt`, configured for making REST API calls using Retrofit and Gson. Students will add their approved API base URL and service interfaces here.
2. **`data/remote/model/`**: Houses data classes representing JSON payloads returned by the REST API.
3. **`data/firebase/`**: Contains data models or helpers for Firebase Firestore interaction.
4. **`data/repository/`**: Repositories act as the single source of truth, fetching data from remote APIs and reading/writing to Firebase Firestore.
5. **`viewmodel/`**: ViewModels manage UI state using `StateFlow`, surviving configuration changes (such as device rotation) and exposing state safely to Compose UI.
6. **`ui/`**: Contains all UI layers, including screen destinations, navigation graph, reusable components, and Material 3 styling.

---

## D. Firebase Configuration Instructions
The starter template compiles and runs out-of-the-box without requiring Firebase credentials. However, before implementing Milestone 2 (Firebase Firestore integration), each student must connect their application to their own Firebase project:

1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create a new Firebase project (or use an existing one).
3. Add an **Android app** to your Firebase project using the application ID: `com.example.finalproject_fall26`.
4. Download the `google-services.json` configuration file.
5. Place the `google-services.json` file directly inside your app module directory (`app/google-services.json`).
6. Sync your project with Gradle. The Google Services plugin will automatically detect the file and enable Firebase services.

> **Important**: Do not commit your personal `google-services.json` file to public version control repositories.

---

## E. Retrofit Starter Configuration
An initial reusable Retrofit instance is provided in `data/remote/api/RetrofitInstance.kt`. 

To connect to your approved REST API:
1. Open `RetrofitInstance.kt`.
2. Update `BASE_URL` with your API's base URL.
3. Create your API service interface and data classes in `data/remote/api/` and `data/remote/model/`.

---

## F. Architecture & Milestones Overview

### Milestone 1: REST API & Repository
- Define data models for your approved REST API.
- Create Retrofit service interfaces.
- Implement API fetching in your Repository.
- Build ViewModels to expose API data via `StateFlow`.
- Create Jetpack Compose screens to display the API data.

### Milestone 2: Firebase Firestore Integration
- Configure `google-services.json` in the `app/` directory.
- Implement Firestore write operations (saving user data or items to Firestore).
- Implement Firestore read operations (retrieving and listening to collection updates).
- Update ViewModels and UI to support saving and displaying Firestore data.

### Milestone 3: Polish, Navigation & Final Presentation
- Expand Navigation Compose with additional screens and arguments.
- Polish Material 3 UI design, error handling, and loading states.
- Final testing and documentation.
