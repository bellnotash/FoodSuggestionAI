# Food Suggestion AI - Android App

An intelligent Android application that provides personalized food suggestions using AI/ML capabilities.

## Features

- **Home Screen**: Welcome interface with AI-powered food suggestions
- **Camera Integration**: Scan food items for instant recognition and suggestions
- **Favorites**: Save and manage your favorite food recommendations
- **Modern UI**: Clean, intuitive interface with Material Design

## Tech Stack

- **Language**: Java
- **Framework**: Android SDK (API 24+)
- **Architecture**: MVVM with LiveData
- **UI**: Material Design Components, ViewBinding
- **AI/ML**: TensorFlow Lite for on-device inference
- **Networking**: Retrofit for API calls
- **Image Loading**: Glide

## Project Structure

```
app/
├── src/main/
│   ├── java/com/foodsuggestionai/app/
│   │   ├── MainActivity.java
│   │   └── ui/
│   │       ├── home/
│   │       ├── camera/
│   │       └── favorites/
│   ├── res/
│   │   ├── layout/
│   │   ├── drawable/
│   │   ├── values/
│   │   └── navigation/
│   └── AndroidManifest.xml
└── build.gradle
```

## Setup Instructions

1. **Prerequisites**:
   - Android Studio Arctic Fox or later
   - Android SDK API 24 or higher
   - Java 8 or higher

2. **Installation**:
   ```bash
   # Clone or open the project in Android Studio
   # Sync Gradle files
   # Run on emulator or physical device
   ```

3. **Build & Run**:
   - Open project in Android Studio
   - Wait for Gradle sync to complete
   - Click "Run" or use Ctrl+R (Cmd+R on Mac)

## Dependencies

- AndroidX AppCompat & Material Components
- Navigation Component
- Lifecycle & ViewModel
- TensorFlow Lite for AI features
- Retrofit for networking
- Glide for image loading

## Future Enhancements

- [ ] Implement camera capture functionality
- [ ] Add TensorFlow Lite model for food recognition
- [ ] Integrate nutrition API
- [ ] Add user preferences and dietary restrictions
- [ ] Implement offline caching
- [ ] Add social sharing features

## License

This project is for educational purposes.
