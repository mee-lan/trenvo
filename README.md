# Fitness Tracker - Android Application

A modern Android fitness tracking application built with Jetpack Compose and following clean architecture principles. This portfolio project demonstrates professional Android development practices and modern tech stack implementation.

## 📱 Screenshots

<p align="center">
  <img src="c1.png" width="400" alt="App Screenshot 1"/>
  <img src="c2.png" width="400" alt="App Screenshot 2"/>
</p>

## 🚀 Features

- **Workout Tracking**: Create, manage, and track workout sessions in real-time
- **Exercise Management**: Add exercises with sets, reps, and weights
- **Progress History**: View workout history and track fitness progress over time
- **Streak Tracking**: Monitor workout consistency with streak data
- **Google Sign-In**: Secure authentication using Google OAuth
- **Cloud Sync**: Seamless data synchronization across devices using Firebase
- **Offline Support**: Local database caching with Room for offline access
- **Modern UI**: Beautiful, responsive interface built with Material Design 3

## 🛠️ Technologies & Tools

### Core Technologies
- **Kotlin** - Modern, concise programming language for Android
- **Jetpack Compose** - Declarative UI toolkit for native Android UI
- **Material Design 3** - Latest Material Design components and theming

### Architecture & Design Patterns
- **MVVM Architecture** - Model-View-ViewModel pattern for separation of concerns
- **Clean Architecture** - Organized codebase with clear separation of layers
- **Repository Pattern** - Abstraction layer for data operations
- **Dependency Injection** - Dagger Hilt for dependency management

### Jetpack Libraries
- **Room Database** - Local SQLite database with compile-time SQL verification
- **Navigation Compose** - Type-safe navigation for Compose applications
- **Lifecycle & ViewModel** - Lifecycle-aware components for data management
- **Hilt Navigation Compose** - Integration between Hilt and Navigation Compose

### Firebase Services
- **Firebase Authentication** - Secure user authentication with Google Sign-In
- **Cloud Firestore** - NoSQL cloud database for real-time data synchronization
- **Firebase BOM** - Coordinated Firebase library versions

### Additional Libraries
- **Coil** - Image loading library for Compose
- **Material Icons Extended** - Comprehensive icon set for UI
- **Kotlin Coroutines** - Asynchronous programming with coroutines
- **KSP (Kotlin Symbol Processing)** - Efficient annotation processing

### Development Tools
- **Gradle with Kotlin DSL** - Modern build configuration
- **Version Catalogs** - Centralized dependency management
- **Android Gradle Plugin 8.x** - Latest build tools
- **Kotlin 2.2** - Latest language features and improvements

## 🏗️ Project Structure

```
app/src/main/java/com/example/fitness/
├── data/                    # Data layer
│   ├── dao/                # Room DAOs for database operations
│   ├── entity/             # Database entities
│   ├── relations/          # Database relations
│   ├── AppDatabase.kt      # Room database configuration
│   ├── Auth.kt             # Firebase authentication logic
│   ├── UserRepository.kt   # User data repository
│   └── WorkoutRepository.kt # Workout data repository
├── di/                      # Dependency injection
│   └── AppModule.kt        # Hilt dependency providers
├── model/                   # Domain models
│   ├── User.kt
│   ├── Workout.kt
│   └── Streak.kt
├── ui/                      # UI layer
│   ├── screens/            # Compose screens
│   │   ├── HomeScreen.kt
│   │   ├── WorkoutSelectScreen.kt
│   │   ├── ActiveWorkoutScreen.kt
│   │   ├── WorkoutDetailScreen.kt
│   │   ├── WorkoutListScreen.kt
│   │   └── Login.kt
│   ├── theme/              # Material Design theme
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── HomeScreenViewModel.kt # Main ViewModel
├── MainActivity.kt          # Main activity with navigation
└── MyApp.kt                # Application class with Hilt
```

## 🎨 Key Technical Highlights

### 1. Modern UI with Jetpack Compose
- Fully declarative UI built with Jetpack Compose
- Material Design 3 theming with custom colors and typography
- Smooth animations and transitions between screens
- Responsive layouts adapting to different screen sizes

### 2. Robust Data Layer
- **Dual Storage Strategy**: Combines Room (local) and Firestore (cloud) for optimal performance
- **Repository Pattern**: Clean abstraction over data sources
- **DAOs and Relations**: Complex database queries with Room relationships
- **Offline-First**: Local caching ensures app works without internet

### 3. Dependency Injection with Hilt
- Constructor injection for testable code
- Scoped dependencies (Singleton, ViewModelScoped)
- Module-based dependency provision
- Integration with Jetpack components

### 4. Navigation Architecture
- Type-safe navigation with Navigation Compose
- Animated screen transitions (slide and fade effects)
- Deep navigation hierarchies with proper back stack management
- Conditional navigation based on authentication state

### 5. Authentication Flow
- Google One Tap Sign-In integration
- Firebase Authentication backend
- Secure credential management with Credential Manager API
- Activity result contracts for modern result handling

### 6. Coroutines & Asynchronous Programming
- Kotlin Coroutines for background operations
- Flow for reactive data streams
- Lifecycle-aware coroutine scopes
- Structured concurrency with proper error handling

## 📋 Prerequisites

- Android Studio (Latest stable version recommended)
- JDK 11 or higher
- Android SDK with API 31+ (Android 12+)
- Firebase project setup (for authentication and Firestore)

## 🔧 Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/mee-lan/trenvo.git
   cd trenvo
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory

3. **Configure Firebase**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Add an Android app to your Firebase project
   - Download `google-services.json`
   - Place it in the `app/` directory
   - Enable Firebase Authentication (Google Sign-In)
   - Enable Cloud Firestore

4. **Build and Run**
   ```bash
   ./gradlew build
   ./gradlew installDebug
   ```

## 📱 Minimum Requirements

- **Min SDK**: 31 (Android 12)
- **Target SDK**: 36
- **Compile SDK**: 36

## 🧪 Testing

The project includes:
- Unit tests with JUnit
- Instrumented tests with Espresso
- Compose UI tests

Run tests:
```bash
./gradlew test              # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
```

## 📦 Build Variants

- **Debug**: Development build with debugging enabled
- **Release**: Optimized production build with ProGuard

## 🔐 Security Features

- Secure authentication with Firebase
- Encrypted data storage with Room
- ProGuard/R8 code obfuscation for release builds
- No hardcoded credentials (uses google-services.json)

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

```
MIT License

Copyright (c) 2025 Milan Gyawali

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction...
```

## 👨‍💻 Author

**Milan Gyawali**

This is a portfolio project demonstrating modern Android development skills and best practices.

## 🙏 Acknowledgments

- [Jetpack Compose](https://developer.android.com/jetpack/compose) - Modern UI toolkit
- [Firebase](https://firebase.google.com/) - Backend services
- [Material Design 3](https://m3.material.io/) - Design system
- [Dagger Hilt](https://dagger.dev/hilt/) - Dependency injection framework

---

**Note**: This is a portfolio project created to showcase Android development skills. It is not intended for commercial use.
