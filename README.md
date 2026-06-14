# Hermes Go

> ⚠️ **Status: very early development.** This project is in active but pre-alpha development. APIs, file layouts, data formats, and core behavior may change without notice. Expect rough edges, missing features, and frequent breaking changes. Use at your own risk — and please file issues for anything that doesn't work, but understand that priority is on getting the basics stable before polishing.

An Android client for the [Hermes Agent](https://github.com) — chat with AI models, run tools, and manage sessions from your phone.

Built with Jetpack Compose, Material 3, Hilt, Room, and Ktor. Targets API 34+.

## Features

- **Multi-server support** — save connections to multiple Hermes instances, switch between them.
- **Real-time streaming** — token-by-token SSE streaming with tool-call visibility (which tool the agent is using, its status, etc.).
- **Background chat + notifications** — keep the conversation running when you minimize the app; get a notification when the agent responds.
- **Rich message history** — collapsible tool-call results, reasoning/thinking blocks, and tool-result messages.
- **Date separators & paginated history** — messages grouped by day; older history loads on scroll-up.
- **Local-first** — Room DB caches sessions and messages; full-text search built in.
- **Dark mode** — follows the system theme via Material 3 dynamic color.
- **No hardcoded credentials** — every server URL and API key is entered via UI and stored in Room.

## Screenshots

_Add screenshots here once you have some good ones._

## Quick Start

### Prerequisites

- Android Studio Ladybug+ (or IntelliJ IDEA 2025+)
- JDK 17+
- An Android device or emulator running **API 34+** (Android 14 or newer)
- A running Hermes Agent instance (see [Running Without a Hermes Server](#running-without-a-hermes-server) for a quick local test)

### Build from CLI

```bash
# Clone
git clone https://github.com/shekharmayank/hermes-go
cd hermes-go

# Build the debug APK
./gradlew assembleDebug

# Install on a connected device/emulator
adb install app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

### Open in Android Studio

1. File → Open → select the `hermes-go` directory.
2. Wait for Gradle sync to complete.
3. Select an emulator or connected device, then click Run ▶.

## Running Without a Hermes Server

The app starts on the **Connection Setup** screen — no hardcoded URLs or API keys required. You have three options:

1. **Connect to a real Hermes instance** — enter your server's host/IP, port (default `8642`), and API key.
2. **Android Emulator → host machine**: Use `10.0.2.2` as the host to reach `localhost` on your host machine.
3. **Physical device**: Use your server's LAN IP (e.g., `192.168.1.100`) or a Tailscale IP.

The in-app "Add Server" dialog includes step-by-step setup instructions for generating an API key on your Hermes host.

## Project Architecture

```
com.mnksh.hermesgo/
├── data/                  # Local DB (Room), Remote API (Ktor), Repositories
│   ├── local/             # Room entities, DAOs, database
│   ├── remote/            # Ktor client, DTOs, SSE parser, auth
│   └── repository/        # Repository implementations
├── domain/                # Pure Kotlin models & repository interfaces
│   ├── model/             # Data classes, enums
│   └── repository/        # Interfaces
├── ui/                    # Compose screens, ViewModels, navigation
│   ├── components/        # Reusable composables (MessageBubble, MarkdownText, etc.)
│   ├── navigation/        # NavGraph, BottomNavBar, Screen routes
│   ├── screen/            # One folder per screen (chat/, home/, servers/, settings/)
│   ├── theme/             # Material 3 theme, colors, typography
│   └── viewmodel/         # HiltViewModels, UI state classes
├── di/                    # Hilt modules (Database, Network, Repository)
├── service/               # Foreground services (chat streaming)
├── notification/          # Notification channel + builder helpers
├── util/                  # Shared utilities (UiResult, etc.)
├── HermesGoApp.kt         # @HiltAndroidApp
└── MainActivity.kt        # Single activity, Compose entry point
```

### Key Conventions

- **MVVM + Clean Architecture** — the UI layer never touches the data layer directly. ViewModels talk to repositories; repositories coordinate between local cache and network.
- **Single-Activity** — one `MainActivity`; all screens are Compose destinations via Navigation.
- **Reactive** — Room DAOs expose `Flow<>` for real-time UI updates. Network calls are wrapped in `UiResult<T>`.
- **No hardcoded credentials** — every API key and server URL is entered via UI and stored in Room.

## Tech Stack

| Library | Purpose |
|---|---|
| Jetpack Compose + Material 3 | UI toolkit |
| Navigation Compose | Single-activity navigation |
| Room + FTS4 | Local caching, full-text search |
| Ktor (OkHttp engine) | HTTP client + SSE streaming |
| Kotlinx Serialization | JSON parsing |
| Hilt | Dependency injection |
| Kotlinx Coroutines + Flow | Async + reactive streams |
| DataStore Preferences | Settings storage |

## Building

```bash
# Debug
./gradlew assembleDebug

# Release (unsigned, you'll need to add your own signing config)
./gradlew assembleRelease

# Lint
./gradlew lint

# Unit tests
./gradlew test
```

## Contributing

We welcome contributions! See [`CONTRIBUTING.md`](CONTRIBUTING.md) for setup instructions, style guide, and how to submit a PR. Please also read our [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md).

Quick checklist before opening a PR:

- [ ] `./gradlew lint` passes
- [ ] `./gradlew test` passes
- [ ] Commits are small and focused
- [ ] PR description explains **what** and **why**

## Security

Found a security issue? **Please do not open a public GitHub issue.** See [`SECURITY.md`](SECURITY.md) for how to report it privately.

## License

Released under the [MIT License](LICENSE). See `LICENSE` for the full text.

## Acknowledgments

- The [Hermes Agent](https://github.com) project for the server API and SSE streaming protocol.
- Jetpack Compose, Ktor, Room, and Hilt for the excellent libraries.

---

_Not affiliated with the official Hermes Agent project. This is a community Android client._
