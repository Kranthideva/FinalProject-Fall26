# KinDev - Caregiver Support Application

KinDev Care is a specialized Android application designed to assist caregivers in providing engaging and personalized experiences for their loved ones. The app focuses on familiarity, calm activities, and musical therapy.

## 🚀 Features

### 🔐 Caregiver Authentication
- **Secure Sign In/Sign Up**: Caregivers can create accounts and manage their profile.
- **Personalized Dashboard**: A dedicated space for caregivers to manage preferences and family data.

### 👥 Family & Friends
- **Familiar Faces**: A gallery of loved ones with names and relationships.
- **Audio Greetings**: Support for recording and playing audio greetings from family members to provide comfort.
- **Local Storage**: Uses **Room Database** and internal file storage to keep personal photos and audio recordings secure on the device.

### 🧩 Calm Activities
- **Photo Puzzle**: An interactive puzzle game using beautiful imagery.
- **Match Pictures**: A memory-style matching game designed for cognitive engagement.
- **Pixabay Integration**: Dynamically fetches high-quality images based on user preferences.

### 🎵 My Music
- **Personalized Music Player**: Stream music using the **Jamendo API**.
- **Favorite Songs**: Save and manage a list of preferred tracks.
- **Music Guessing Game**: An engaging activity to identify songs and artists.
- **Media3 ExoPlayer**: High-performance audio streaming and playback.

### ⚙️ Preferences & Settings
- **Customized Content**: Caregivers can set preferred music genres and picture categories to tailor the experience for their loved one.

---

## 🛠️ Technical Stack

- **UI**: Jetpack Compose with Material 3.
- **Navigation**: Compose Navigation for seamless screen transitions.
- **Concurrency**: Kotlin Coroutines and Flow for reactive data handling.
- **Local Database**: Room for structured data (Family & Friends).
- **File Management**: Internal storage for private media files.
- **Networking**: Retrofit & Gson for API communications (Jamendo, Pixabay).
- **Backend**: Firebase Authentication and Firestore for cloud sync.
- **Image Loading**: Coil for asynchronous image loading.
- **Audio**: Android Media3 (ExoPlayer).

---

## 📂 Project Structure

```text
com.example.finalproject_fall26/
├── data/
│   ├── local/          # Room DB (Dao, Database) & File Manager
│   ├── model/          # Data classes for API responses & local entities
│   ├── remote/         # Retrofit API services (Jamendo, Pixabay)
│   └── repository/     # Repositories (Auth, Family, Music, Pictures)
├── ui/
│   ├── navigation/     # NavGraph and Screen definitions
│   ├── screens/        # Feature-specific Composable screens
│   └── theme/          # Material 3 Theme configuration
└── viewmodel/          # ViewModels managing UI state
```

---

## ⚙️ Setup Instructions

### Firebase Configuration
1. Add your `google-services.json` to the `app/` directory.
2. Enable **Email/Password** authentication in the Firebase Console.
3. Set up **Cloud Firestore** in test mode or with appropriate rules.

### API Keys
This project requires API keys for:
- **Pixabay API**: For fetching activity images.
- **Jamendo API**: For music streaming.

Place your keys in the `local.properties` file or configure them in `BuildConfig`.

---

## 📝 Author
Developed as a Final Project for the Android Application Development course (Fall '26).
