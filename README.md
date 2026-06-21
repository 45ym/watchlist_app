# Watchlist App

A simple Android application for tracking movies and TV shows using the [OMDb API](https://www.omdbapi.com/). The app maintains two separate lists — a **Watchlist** for titles you want to see, and a **Watched** list for titles you've already seen.

## Features

- Search for movies and TV shows via the OMDb API
- Add titles to your personal **Watchlist**
- Mark titles as **Watched** and move them to the watched list
- Persistent local storage using Room database
- Movie posters loaded via Coil
- Built entirely with Jetpack Compose and Material 3

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Networking | Retrofit 2 + Gson |
| Image loading | Coil Compose |
| Local database | Room (with KSP) |
| Architecture | Android ViewModel / Lifecycle |

## Requirements

- Android Studio (latest stable recommended)
- Android SDK with `minSdk = 26` (Android 8.0+)
- An OMDb API key — get one free at [omdbapi.com](https://www.omdbapi.com/apikey.aspx)

## Dependencies

- `androidx.compose` BOM `2026.02.01`
- `retrofit2` `2.11.0`
- `coil-compose` `2.7.0`
- `androidx.room` `2.8.4`
- `material-icons-core`
