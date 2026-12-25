> [!IMPORTANT]
> Support an open Android ecosystem: [keepandroidopen.org](https://keepandroidopen.org/) ·
> [Change.org — Stop Google from limiting APK file usage](https://www.change.org/p/stop-google-from-limiting-apk-file-usage)

# BikeTrackd

**English** | [Português (Brasil)](README.pt-BR.md)

[![Made in Brazil](https://selo.feitonobrasil.dev.br/en/custom/1x.svg?feito=%23232324&b=%23009440&r=%23ffcb00&a=%23302681&s=%23ffcb00&i=%23009440&l=%23302681)](https://feitonobrasil.dev.br)

A cycling speedometer and GPS tracker for Android. Built with Jetpack Compose + Material 3, MapLibre GL maps, and Room — with offline maps, session recording, and a headunit/kiosk mode.

[<img alt="Get it on GitHub" src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" width="240">](https://github.com/higorslva/biketrackd/releases/latest/download/app-fdroid-release.apk) [<img alt="Get it on F-Droid" src="https://f-droid.org/badge/get-it-on.png" width="240">](https://f-droid.org/pt_BR/packages/com.biketrackd.app/)

<img src="docs/images/painel-paisagem.png" alt="BikeTrackd dashboard" width="760">

## Highlights

- **Speedometer & dashboard** — real-time speed, two layouts (Standard and Instruments), battery, slope, altitude, time, distance, and burn-in protection
- **GPS map & navigation** — MapLibre GL with trail, follow mode, rotation, offline maps, and A→B routing via GraphHopper
- **Sessions & statistics** — recording with elevation and moving time, fullscreen session detail with map, GPX import/export, records, and monthly charts
- **Bikes & maintenance** — bikes, parts, wear tracking, and maintenance alerts
- **Apps launcher** — open device apps with a configurable icon grid
- **Device controls & headunit mode** — brightness, volume, location, DND, battery, kiosk hardening, home-app role, and kiosk mode
- **And more** — weather, units, orientation, themes, font size, Portuguese/English, sidebar toggle, and JSON backup

## Documentation

Full documentation lives in the [Wiki](https://github.com/higorslva/biketrackd/wiki):

- [Features & Screens](https://github.com/higorslva/biketrackd/wiki/Features-and-Screens) · [Screenshots](https://github.com/higorslva/biketrackd/wiki/Screenshots)
- [Headunit & kiosk](https://github.com/higorslva/biketrackd/wiki/Headunit-and-kiosk) · [Settings reference](https://github.com/higorslva/biketrackd/wiki/Settings-Reference)
- [Building & releases](https://github.com/higorslva/biketrackd/wiki/Building-and-releases) · [Architecture](https://github.com/higorslva/biketrackd/wiki/Architecture)
- [Permissions & privacy](https://github.com/higorslva/biketrackd/wiki/Permissions-and-Privacy) · [FAQ & troubleshooting](https://github.com/higorslva/biketrackd/wiki/FAQ-and-Troubleshooting)

## Build

```bash
./gradlew assembleDebug
```

Requires Android SDK 34, Kotlin 1.9.22, and Compose BOM 2024.06.00. For reproducible F-Droid builds and the release flow, see [Building & releases](https://github.com/higorslva/biketrackd/wiki/Building-and-releases).

## Attribution

This app uses OpenStreetMap data, licensed under the [Open Database License (ODbL)](https://www.openstreetmap.org/copyright).

- **Map data** — © OpenStreetMap contributors
- **Map tiles and style** — [OpenFreeMap](https://openfreemap.org/)
- **Routing** — [GraphHopper](https://graphhopper.com/)
- **City search** — [Nominatim](https://nominatim.org/), a service of the OpenStreetMap Foundation

The OpenStreetMap credit is displayed on every map and can be tapped to open the licence information.

## License

The BikeTrackd source code is licensed under the MIT License.
