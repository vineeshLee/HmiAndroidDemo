# HmiAndroidDemo

A multi-module Kotlin & Jetpack Compose Android project demonstrating both an **Automotive Cockpit HMI Application** (`:hmi-app`) and a **Material 3 Android Companion Application Demo** (`:mobile-app`) powered by a shared reactive simulation module (`:core`).

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for Mermaid flow diagrams, state machine documentation, and a detailed module breakdown.

## Modules

- **`:core`** (`com.demo.hmi.core`)
  - Shared vehicle telemetry models (`VehicleTelemetryState`, `ClimateState`, `MediaState`, `TirePressures`, `VehicleAlert`, `TripRecord`)
  - Deterministic physics & subsystem simulator (`VehicleSimulator`) driving speed, power/regen kW, RPM, battery SoC, charging, HVAC, media playback, and diagnostic fault injection
  - Unit tests (`VehicleSimulatorTest`)

- **`:hmi-app`** (`com.demo.hmi.hmiapp` — *Apex Cockpit HMI*)
  - Landscape automotive infotainment & instrument cluster UI
  - Persistent top vehicle status bar (animated turn signals, headlights, door lock, gear/mode pill, battery & range, alert badge)
  - Vertical touchscreen navigation rail (`Cockpit`, `Climate`, `Media`, `Health`)
  - Custom Jetpack Compose `Canvas` gauges (`SpeedometerGauge`, `PowerRegenGauge`, `AdasLanePreview`)
  - Interactive drive simulator (Gear selector `P/R/N/D`, `Eco/Comfort/Sport` modes, brake/throttle pedal slider, Pilot Assist toggle, fast-charge simulation)
  - Dual-zone climate control (independent/synced temp steppers, fan speed slider, seat heaters, defrost)
  - Cabin media player & queue
  - 4-wheel TPMS telemetry & fault injection bench

- **`:mobile-app`** (`com.demo.hmi.mobileapp` — *Apex Companion*)
  - Standard Android Material 3 phone application demo
  - `Overview`: battery hero card, remote lock/unlock, climate pre-conditioning, charging controls, charge limit slider
  - `Trips`: KPI summary cards, Compose `Canvas` efficiency bar chart, interactive trip details dialog
  - `Alerts`: `FilterChip` severity filtering, fault simulation, and Android `Intent.ACTION_SEND` health report sharing
  - `Settings`: System/Light/Dark appearance switcher, Android 12+ Material You dynamic color toggle, and Android 13+ `POST_NOTIFICATIONS` channel demo

## Building & Testing

Open `/Users/vineeshkumar/Desktop/HmiAndroidDemo` in **Android Studio** and select either the `hmi-app` or `mobile-app` run configuration, or run via Gradle:

```bash
./gradlew testDebugUnitTest assembleDebug
```
