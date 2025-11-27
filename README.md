# GrantKit Android

Native Android app for GrantKit - grant application management.

## Features

- Google Sign-In authentication (restricted to @policyengine.org)
- View active and archived grants
- Grant details with response progress tracking
- Archive/restore grants
- Copy response content to clipboard
- Open solicitation and repository links

## Tech Stack

- **Kotlin** - Primary language
- **Jetpack Compose** - Modern declarative UI
- **Material 3** - Design system
- **Supabase** - Backend (auth + database)
- **Ktor** - HTTP client
- **Navigation Compose** - App navigation

## Setup

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 35

### Configuration

1. Copy your Supabase credentials:

```bash
# Create local.properties (not committed to git)
echo "SUPABASE_URL=https://your-project.supabase.co" >> local.properties
echo "SUPABASE_ANON_KEY=your-anon-key" >> local.properties
```

2. Configure Google OAuth in Supabase:
   - Go to Supabase Dashboard > Authentication > Providers > Google
   - Add the Android redirect URL: `io.grantkit.android://auth-callback`

### Build

```bash
# Debug build
./gradlew assembleDebug

# Release build (requires signing config)
./gradlew assembleRelease
```

## Project Structure

```
app/src/main/java/io/grantkit/android/
├── data/
│   ├── Grant.kt              # Data models
│   └── SupabaseClient.kt     # Supabase API client
├── navigation/
│   └── NavGraph.kt           # App navigation
├── ui/
│   ├── auth/
│   │   └── LoginScreen.kt    # Sign-in screen
│   ├── grants/
│   │   ├── GrantsListScreen.kt   # Grants list
│   │   └── GrantDetailScreen.kt  # Grant details
│   └── theme/
│       └── Theme.kt          # Material 3 theme
└── MainActivity.kt           # App entry point
```

## License

MIT
