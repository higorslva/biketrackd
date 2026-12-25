> [!IMPORTANT]
> Support an open Android ecosystem: [keepandroidopen.org](https://keepandroidopen.org/) ·
> [Change.org — Stop Google from limiting APK file usage](https://www.change.org/p/stop-google-from-limiting-apk-file-usage)

# BikeTrackd

**English** | [Português (Brasil)](README.pt-BR.md)

[![Made in Brazil](https://selo.feitonobrasil.dev.br/en/custom/1x.svg?feito=%23232324&b=%23009440&r=%23ffcb00&a=%23302681&s=%23ffcb00&i=%23009440&l=%23302681)](https://feitonobrasil.dev.br)

A cycling speedometer and GPS tracker for Android. Built with Jetpack Compose + Material 3, MapLibre GL maps, and Room database.

[<img alt="Get it on GitHub" src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" width="240">](https://github.com/higorslva/biketrackd/releases/latest/download/app-fdroid-release.apk) [<img alt="Get it on F-Droid" src="https://f-droid.org/badge/get-it-on.png" width="240">](https://f-droid.org/pt_BR/packages/com.biketrackd.app/)

## Features

- **Speedometer** — real-time speed with animated counter and color-coded indicator (green → orange → red)
- **Dashboard** — two layouts (Standard and Instruments) with speed, battery, slope, altitude, time, distance, and clock
- **GPS Map** — MapLibre GL map with trail tracking, follow mode, rotation (GPS + gestures), and offline tile download
- **Navigation** — long-press any spot for an A→B route via GraphHopper, with auto-reroute while riding
- **Session Recording** — start/stop sessions with distance, max/avg speed, duration, elevation, and moving time; data persisted with Room
- **GPX Import** — open a GPX file with the app to preview it, choose a bike, and import the session
- **Session Detail** — fullscreen view with the track on the map, session stats, and GPX export
- **Statistics** — session history, records, monthly chart, and per-bike summary
- **GPX Export** — export any recorded session via share sheet
- **Weather** — current temperature display via Open-Meteo API
- **Offline Maps** — download tiles by city (search via Nominatim) or around your position (zoom 10–15, 40 km radius) via MapLibre OfflineManager
- **Bikes & Maintenance** — track bikes and parts with wear percentage and maintenance warnings
- **Apps Launcher** — grid of device apps with configurable icon size
- **Battery Status** — built-in battery level indicator
- **Unit System** — metric/imperial toggle with live conversion (km/h ↔ mph, m ↔ ft, °C ↔ °F)
- **Orientation** — automatic, portrait, or landscape with optimized layouts
- **Theme** — system, light, or dark (Material 3, green accent)
- **Font Size** — adjustable UI text scale (0.7×–1.5×)
- **Language** — system, Portuguese, or English
- **Sidebar** — always visible or hidden (opened with the menu button)
- **Burn-in Protection** — dimming options for bike dashboard use
- **Backup & Restore** — export/import all data as a JSON file
- **Device Controls** — brightness, media volume, location, do not disturb (auto DND on session), battery optimization exemption, screen off, reboot, kiosk hardening, and shortcuts for Wi-Fi, mobile data, Bluetooth, and airplane mode
- **Headunit Mode** — home app (launcher), kiosk mode, and auto-open on the dashboard

## Tech Stack

| Layer | Library |
|-------|---------|
| UI | Jetpack Compose + Material 3 |
| Map | MapLibre GL (OpenFreeMap vector tiles) |
| Persistence | Room (SQLite) |
| Weather | Open-Meteo API |
| Routing | GraphHopper API (A→B navigation) |
| Geocoding | OpenStreetMap Nominatim |
| Location | Android LocationManager (GPS_PROVIDER) |
| Icons | Material Icons Extended |

## Screens

- **HOME (INÍCIO)** — ride bike selection and app settings shortcut
- **GPS** — interactive map with trail overlay, follow/center button, rotation, offline download, and A→B navigation
- **DASHBOARD (PAINEL)** — speedometer with GPS status, weather, battery, and clock; dashboard warnings (BAT, ENG, GPS, TMP, MR) and session stats; Standard and Instruments layouts
- **APPS** — device app launcher with adjustable grid size
- **BIKES** — manage bikes and parts with wear tracking
- **MAINT. (MANUT.)** — parts list with wear alerts and maintenance suggestions
- **STATS (ESTAT)** — session history with map detail, GPX export, records, and monthly chart
- **SETTINGS (OPÇÕES)** — icon menu with sub-screens: ride session/max speed/bike lane limit, appearance (theme, units, orientation, dashboard layout, font size, burn-in), device (language, apps launcher, sidebar, headunit/kiosk), device controls (brightness, volume, location, DND, battery, connectivity shortcuts, kiosk hardening), and maps & data (GraphHopper, offline maps, backup/restore)
- **ABOUT (SOBRE)** — app info, license, and credits

## Screenshots

| Home | Dashboard |
|---|---|
| ![Home](docs/images/inicio-paisagem.png) | ![Dashboard](docs/images/painel-paisagem.png) |
| **Apps** | **Bikes** |
| ![Apps](docs/images/apps-paisagem.png) | ![Bikes](docs/images/bikes-paisagem.png) |
| **Maintenance** | **Statistics** |
| ![Maintenance](docs/images/manutencao-paisagem.png) | ![Statistics](docs/images/estatisticas-paisagem.png) |
| **Settings** | **About** |
| ![Settings](docs/images/configuracoes-paisagem.png) | ![About](docs/images/sobre-paisagem.png) |

## Dashboard Warnings

| Indicator | Color | Meaning |
|-----------|-------|---------|
| **BAT** | Green / Amber / Red | Battery >40% / 16–40% / ≤15% (blinking + warning icon) |
| **ENG** | Green / Amber | Session active / Moving without an active session |
| **GPS** | Green / Yellow / Red | Position fix acquired / Stationary (<3 km/h) / No fix (blinking) |
| **TMP** | Green / Amber / Red | Normal / Warm / Moderate, hot or critical (blinking + warning icon) |
| **MR** | Red blinking | Maintenance Required — any part has reached ≥90% wear |
| **⚠ BIKE LANE** | Red banner | Speed exceeds the configured bike lane limit |

## Architecture

```
com.biketrackd.app
├── data/           Room entities, DAOs, DB, GPX import/export, offline tile manager, GraphHopper client, preferences, backup
├── headunit/       HeadunitManager (device owner, kiosk mode, home app)
├── location/       LocationService, LocationRepository (singleton state + trail), thermal manager
├── ui/
│   ├── components/ Sidebar, StatusBar, MiniSpeedometer, charts, dialogs, dashboards
│   ├── screens/    Home, Gps, Dashboard/Speedometer, Apps, Bikes, Maintenance, Statistics, Settings, About
│   └── theme/      Color, Type, Theme (Material 3, green #4CAF50)
└── weather/        Open-Meteo client, weather data
```

The data, location, and weather layers are fully decoupled from the UI — the same architecture can be reused with a different frontend.

## Build

```
./gradlew assembleDebug
```

Requires Android SDK 34, Kotlin 1.9.22, Compose BOM 2024.06.00.

## Headunit mode

BikeTrackd can run as a dedicated dashboard (headunit) device:

- **Home app** — the app is a valid Android launcher, so the device can boot
  straight into it (Android Settings → Default apps → Home app → BikeTrackd)
- **Kiosk mode** — lock the app in the foreground (Settings → Headunit →
  "Kiosk mode"). Without device owner this uses Android screen pinning;
  for a full kiosk (no exit gesture) the app must be the device owner:

  ```
  adb shell dpm set-device-owner com.biketrackd.app/.headunit.HeadunitAdminReceiver
  ```

  This command requires a device without accounts (run it before completing
  the setup wizard on a fresh device) — use a dedicated device for a full
  kiosk setup. Removing the device owner afterwards requires a factory reset,
  since `dpm remove-active-admin` only works for test-only apps.

- **Auto-open** — the last selected bike is remembered and the app starts
  directly on the dashboard instead of the bike selection screen
- **Apps launcher** — the APPS screen opens other device apps, temporarily
  leaving the lock task and re-entering kiosk when coming back

## Attribution

This app uses OpenStreetMap data, which is licensed under the
[Open Database License (ODbL)](https://www.openstreetmap.org/copyright).

- **Map data** — © OpenStreetMap contributors
- **Map tiles and style** — [OpenFreeMap](https://openfreemap.org/)
- **Routing** — [GraphHopper](https://graphhopper.com/)
- **City search** — [Nominatim](https://nominatim.org/), a service of the
  OpenStreetMap Foundation

The OpenStreetMap credit is displayed on every map and can be tapped to open
the licence information.

## License

The BikeTrackd source code is licensed under the MIT License.
