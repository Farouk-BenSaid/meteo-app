#  Meteo — Android Weather App

<p align="left">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Platform: Android" />
  <img src="https://img.shields.io/badge/Language-Java-orange?logo=openjdk&logoColor=white" alt="Language: Java" />
  <img src="https://img.shields.io/badge/Minimum%20SDK-24%20(Android%207.0)-blue" alt="Minimum SDK: 24" />
  <a href="https://open-meteo.com/"><img src="https://img.shields.io/badge/Weather%20API-Open--Meteo-2563eb" alt="Weather API: Open-Meteo" /></a>
</p>

**Meteo** is a native Android weather application built with **Java** and **Android Studio**. It provides current weather conditions, hourly and seven-day forecasts, detailed weather metrics, location-based weather, and city search. Its interface also adapts its background and animated effects to the current weather conditions.

> Weather and geocoding data are provided by [Open-Meteo](https://open-meteo.com/).

---

## Table of Contents

- [Features](#-features)
- [Weather data](#-weather-data)
- [Technology stack](#-technology-stack)
- [Architecture](#-architecture)
- [Project structure](#-project-structure)
- [Getting started](#-getting-started)
- [Permissions](#-permissions)
- [Data and offline behavior](#-data-and-offline-behavior)
- [Screenshots](#-screenshots)
- [Author](#-author)
- [Acknowledgements](#-acknowledgements)
- [License](#-license)

##  Features

### Current weather

- Current temperature and weather condition.
- Feels-like temperature.
- Daily high and low temperatures.
- Wind speed, humidity, and precipitation information.
- Last-updated indicator and manual refresh.

### Forecasts and weather details

- **Next 24 hours:** an hourly forecast with temperature, weather condition, and precipitation probability.
- **Seven-day forecast:** daily weather conditions, minimum and maximum temperatures, precipitation probability, and other daily metrics.
- **Weather details:** UV index, sunrise, sunset, atmospheric pressure, visibility, wind, humidity, and precipitation.

### Locations

- Use the device's current location.
- Search for cities by name using the Open-Meteo Geocoding API.
- Save locations for later use.
- Select a saved location or remove it from the saved list.
- Continue with city search when location permission is not granted.

### Interface and preferences

- Weather-aware backgrounds with smooth cross-fade transitions.
- Custom animated weather effects for rain, snow, night stars, and thunderstorms.
- Weather descriptions and visuals mapped from WMO weather codes.
- Celsius and Fahrenheit temperature units.
- Light, dark, and system theme options.
- Android splash screen and edge-to-edge layouts.

### Reliability

- In-memory weather cache with a ten-minute freshness window.
- Persistent weather-data cache for previously loaded locations.
- Displays cached weather when a network request fails, where cached data is available.
- Loading, empty, and error states for network-backed screens.
- Weather animations stop when the app is paused and are disabled when Android animations are disabled or Battery Saver is active.

##  Weather data

Meteo uses the public Open-Meteo services through Retrofit.

| Service | Endpoint | Purpose |
| --- | --- | --- |
| Forecast API | `https://api.open-meteo.com/v1/forecast` | Current conditions, hourly forecast, and daily forecast |
| Geocoding API | `https://geocoding-api.open-meteo.com/v1/search` | Search for city names and retrieve their coordinates |

The forecast request is configured for the selected location's latitude and longitude, automatic timezone detection, and **seven forecast days**. The app requests data including:

- **Current:** temperature, apparent temperature, relative humidity, day/night state, precipitation, WMO weather code, sea-level pressure, wind speed, and wind direction.
- **Hourly:** temperature, WMO weather code, precipitation probability, visibility, UV index, and day/night state. The app displays the next 24 hours.
- **Daily:** WMO weather code, maximum and minimum temperature, sunrise, sunset, maximum UV index, maximum precipitation probability, and precipitation sum.

City search requests up to ten English-language results.

The current implementation does not define an API-key field or require an API key to be entered in the project. Check the [Open-Meteo website](https://open-meteo.com/) for service terms and usage information.

## 🛠️ Technology stack

| Area | Technology |
| --- | --- |
| Language | Java |
| IDE | Android Studio |
| Android build | Android Gradle Plugin, Gradle Wrapper, Kotlin DSL build scripts (`.gradle.kts`) |
| UI | XML layouts, Material Components, ConstraintLayout, AppCompat |
| Architecture components | ViewModel and LiveData |
| Networking | Retrofit 2, OkHttp 4 |
| JSON parsing | Gson |
| Location | Google Play Services Fused Location Provider and Android Geocoder |
| Lists | RecyclerView |
| Preferences and local cache | Android SharedPreferences |
| Launch screen | AndroidX SplashScreen |

##  Architecture

The project follows an **MVVM-oriented structure** with repositories separating data access from the UI.

```text
Activity (UI)
    │ observes
    ▼
ViewModel ─────── exposes LiveData state
    │
    ▼
Repository
    ├── Retrofit API service ── Open-Meteo Forecast API
    ├── Retrofit API service ── Open-Meteo Geocoding API
    └── PreferencesManager ──── SharedPreferences / cached responses
```

- **Activities** display screens, collect user input, and observe screen state.
- **ViewModels** coordinate UI-related data and expose results through `LiveData`.
- **Repositories** handle weather retrieval, city search, and saved-location operations.
- **Network classes** define Retrofit endpoints and map API responses into app models.
- **PreferencesManager** stores the selected location, saved locations, theme, temperature unit, and cached weather responses.
- **Adapters** bind forecast, detail, and location data to `RecyclerView` lists.
- **Custom views** render weather backgrounds and animated effects.

##  Project structure

```text
meteo-app/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/meteo/
│   │       │   ├── adapters/       # RecyclerView adapters
│   │       │   ├── location/       # Current-location handling
│   │       │   ├── models/         # Weather, forecast, location and state models
│   │       │   ├── network/        # Retrofit APIs and response models
│   │       │   ├── repository/     # Weather and location data repositories
│   │       │   ├── ui/
│   │       │   │   ├── details/    # Detailed weather information
│   │       │   │   ├── forecast/   # Hourly and seven-day forecasts
│   │       │   │   ├── home/       # Main weather screen and weather effects
│   │       │   │   ├── onboarding/ # Initial location selection
│   │       │   │   ├── search/     # City search and saved locations
│   │       │   │   └── settings/   # Theme and temperature preferences
│   │       │   ├── utils/          # Preferences, formatting and weather mapping
│   │       │   └── viewmodel/      # UI state and app logic
│   │       ├── res/                # Layouts, drawables, fonts and values
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts            # Android app configuration and dependencies
├── gradle/
│   ├── libs.versions.toml          # Dependency version catalog
│   └── wrapper/                    # Gradle Wrapper configuration
├── build.gradle.kts                # Root build configuration
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
└── README.md
```

##  Getting started

### Prerequisites

- Android Studio with support for the project's Android Gradle Plugin version.
- Android SDK Platform **37** (the project's configured `compileSdk`).
- JDK **17 or newer** for running the Gradle 9.6.0 build. The app's Java source and target compatibility are configured for Java 11.
- An Android device or emulator running **Android 7.0 (API 24) or newer**.

### 1. Clone the repository

```bash
git clone https://github.com/Farouk-BenSaid/meteo-app.git
```

### 2. Open the project

Open the cloned `meteo-app` folder in Android Studio. Open the project root (the folder containing `settings.gradle.kts`), not only the `app` folder.

### 3. Sync Gradle

Allow Android Studio to download the Gradle distribution and project dependencies, then wait for Gradle Sync to finish.

### 4. Run the application

Select the **app** run configuration, choose an emulator or connected Android device, and click **Run**.

No API key configuration step is currently required by the code for the Open-Meteo endpoints used by this project.

### Build from the command line

On macOS/Linux:

```bash
./gradlew assembleDebug
```

On Windows PowerShell or Command Prompt:

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is generated under:

```text
app/build/outputs/apk/debug/app-debug.apk
```

##  Permissions

The app declares the following Android permissions in `AndroidManifest.xml`:

| Permission | Why it is used |
| --- | --- |
| `INTERNET` | Retrieve weather forecasts and search for cities. |
| `ACCESS_COARSE_LOCATION` | Allow approximate current-location weather. |
| `ACCESS_FINE_LOCATION` | Allow precise current-location weather. |

Location access is requested at runtime when the user chooses the current-location option. City search remains available as an alternative.

##  Data and offline behavior

The app stores its preferences locally using Android `SharedPreferences`, including:

- Selected location and saved locations.
- Temperature unit and theme preference.
- Cached weather responses and their save timestamps.

Weather data is first reused from the in-memory cache when it is still fresh (ten minutes). Otherwise, the app requests updated data from Open-Meteo. If that request fails, it attempts to load the last saved response for the selected location and marks the displayed data as offline.

The app sends the selected location's coordinates to the forecast service and the entered city query to the geocoding service. It does not include a custom application backend or account system in the current implementation.

##  Screenshots

Screenshots of the running app have not been added to this repository yet. To document the UI, add device or emulator captures under a folder such as `docs/screenshots/`, then embed them here. Suggested captures: the home screen, hourly/seven-day forecast, weather details, city search/saved locations, and settings.

<img width="1344" height="2992" alt="Screenshot_20261207_040309" src="https://github.com/user-attachments/assets/cd574236-0b97-4bc3-b744-eb27ae1e608c" />
<img width="1344" height="2992" alt="Screenshot_20261207_040300" src="https://github.com/user-attachments/assets/3af13f16-2fbe-400b-9027-bbd48d347c62" />
<img width="1344" height="2992" alt="Screenshot_20261207_040252" src="https://github.com/user-attachments/assets/976e5803-23bf-477c-9d89-1abf85f0473d" />
<img width="1344" height="2992" alt="Screenshot_20261207_040243" src="https://github.com/user-attachments/assets/e4ff0448-ec01-4b79-8324-c1cec844f1ff" />
<img width="1344" height="2992" alt="Screenshot_20261207_040234" src="https://github.com/user-attachments/assets/dcb12a52-3e2e-45c0-8253-147d101f9e93" />
<img width="1344" height="2992" alt="Screenshot_20261207_040153" src="https://github.com/user-attachments/assets/674ac793-8030-4274-8047-f2bf40f83751" />


##  Author

**Farouk BenSaid**

- GitHub: [@Farouk-BenSaid](https://github.com/Farouk-BenSaid)
- Repository: [Farouk-BenSaid/meteo-app](https://github.com/Farouk-BenSaid/meteo-app)

##  Acknowledgements

- [Open-Meteo](https://open-meteo.com/) for weather forecast data and geocoding services.
- AndroidX, Material Components, Retrofit, OkHttp, and Gson for the libraries used in the application.

##  License

No `LICENSE` file is currently included in this repository. Add a license file if you want to specify permissions for using, modifying, and distributing this project.
