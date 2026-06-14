# Contributing to Hermes Go

## Quick Start

```bash
# 1. Clone
git clone https://github.com/shekharmayank/hermes-go
cd hermes-go

# 2. Open in Android Studio or build from CLI
./gradlew assembleDebug

# 3. Install on device/emulator
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Prerequisites

- Android Studio Ladybug+ or IntelliJ IDEA 2025+
- JDK 17+
- An Android device/emulator running API 34+
- (Optional) A running Hermes Agent instance on your network

## Running Without a Hermes Server

The app starts on the **Connection Setup** screen — no hardcoded URLs or API keys required. You have three options:

1. **Connect to a real Hermes instance** — enter your server's host/IP, port (default `8642`), and API key.
2. **Android Emulator → host machine**: Use `10.0.2.2` as the host to reach `localhost` on your host machine.
3. **Physical device**: Use your server's LAN IP (e.g., `192.168.1.100`) or a Tailscale IP.

## Project Architecture

```
com.mnksh.hermesgo/
├── data/          # Local DB (Room), Remote API (Ktor), Repositories
├── domain/        # Pure Kotlin models & repository interfaces
├── ui/            # Compose screens, ViewModels, navigation
├── di/            # Hilt modules
└── util/          # Shared utilities
```

### Key Conventions

- **MVVM with Clean Architecture**: UI layer never touches data layer directly. ViewModels talk to repositories, repositories coordinate between local cache and network.
- **Single-Activity**: One `MainActivity`, all screens are Compose destinations via Navigation.
- **Reactive**: Room DAOs expose `Flow<>` for real-time UI updates. Network calls are wrapped in `UiResult`.
- **No hardcoded credentials**: Every API key and server URL is entered via UI and stored in Room.

## Style Guide

- **Kotlin code**: Follow the [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html).
- **Compose**: Prefer `StateFlow` + `collectAsState()` over mutable state in composables.
- **Naming**: Package by feature (`screen.chat`, `screen.sessions`), not by type.
- **Imports**: No wildcard imports. Configure Android Studio: Settings → Editor → Code Style → Kotlin → Imports → "Use single name imports".

## Dependencies

| Library | Purpose |
|---|---|
| Jetpack Compose + Material 3 | UI toolkit |
| Room + FTS4 | Local caching, full-text search |
| Ktor (OkHttp engine) | HTTP client + SSE streaming |
| Kotlinx Serialization | JSON parsing |
| Hilt | Dependency injection |
| Kotlinx Coroutines | Async |

## Building

```bash
# Debug
./gradlew assembleDebug

# Check for lint issues
./gradlew lint

# Run tests
./gradlew test
```

## Submitting Changes

1. Fork the repo and create a feature branch from `main`.
2. Make your changes, keeping commits small and focused.
3. Run `./gradlew lint` and fix any warnings.
4. Open a pull request with a clear description of what and why.

## Questions?

Open a [GitHub Discussion](https://github.com/shekharmayank/hermes-go/discussions) or join our Discord.
