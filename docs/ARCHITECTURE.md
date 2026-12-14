# HmiAndroidDemo — Architecture, Flow Diagrams & Documentation

## 1. What This Project Mainly Does

**HmiAndroidDemo** is a dual-application Android demonstration project built with **Kotlin** and **Jetpack Compose** that showcases how a single shared vehicle telemetry & simulation engine (`:core`) powers two distinct Android user experiences:

1. **An Automotive Cockpit HMI (`:hmi-app` — *Apex Cockpit HMI*)**:
   Simulates an in-vehicle infotainment (IVI) and digital instrument cluster touchscreen interface in landscape orientation. It renders real-time Canvas gauges (speedometer, power/regen meter, ADAS lane preview), interactive drive physics controls (`P/R/N/D` gears, `Eco/Comfort/Sport` modes, throttle/brake pedal slider), dual-zone HVAC controls, cabin media playback, and TPMS/BMS fault diagnostics.

2. **A Standard Android Companion App (`:mobile-app` — *Apex Companion*)**:
   Demonstrates standard Material 3 mobile Android engineering patterns for a connected EV owner app: remote vehicle lock/climate/charging controls, trip efficiency analytics with a Compose `Canvas` bar chart, severity-filtered diagnostic alerts with Android `Intent.ACTION_SEND` report sharing, Material You dynamic theming, and Android 13+ runtime notification permissions.

> [!NOTE]
> Each app instantiates its own in-process [`VehicleSimulator`](../core/src/main/java/com/demo/hmi/core/simulator/VehicleSimulator.kt) instance from `:core`, allowing both apps to run independently on any emulator or device without external hardware, CAN bus adapters, or backend servers.

---

## 2. Multi-Module Architecture & Data Flow

```mermaid
flowchart LR
    subgraph Core[":core (Android Library)"]
        Models["VehicleModels.kt\n(VehicleTelemetryState, Gear, DriveMode,\nClimateState, MediaState, VehicleAlert)"]
        Sim["VehicleSimulator\n(10 Hz Coroutine Loop + Physics Engine)"]
        Sim -->|"StateFlow<VehicleTelemetryState>"| Models
    end

    subgraph HmiApp[":hmi-app (Landscape Cockpit HMI)"]
        HmiVM["HmiViewModel"]
        HmiUI["MainActivity -> HmiRootScreen"]
        Gauges["Canvas Gauges\n(SpeedometerGauge, PowerRegenGauge, AdasLanePreview)"]
        HmiScreens["Cockpit | Climate | Media | Health"]
        HmiVM --> HmiUI
        HmiUI --> Gauges
        HmiUI --> HmiScreens
    end

    subgraph MobileApp[":mobile-app (Material 3 Companion)"]
        MobVM["MobileViewModel"]
        MobUI["MainActivity -> MobileCompanionRoot"]
        MobScreens["Overview | Trips | Alerts | Settings"]
        AndroidAPIs["Android Platform APIs\n(NotificationChannel, POST_NOTIFICATIONS,\nACTION_SEND Share, Dynamic Color)"]
        MobVM --> MobUI
        MobUI --> MobScreens
        MobUI --> AndroidAPIs
    end

    Sim <-->|"Commands & Telemetry Flow"| HmiVM
    Sim <-->|"Commands & Telemetry Flow"| MobVM
```

---

## 3. End-to-End Interaction & Simulation Flow

```mermaid
sequenceDiagram
    actor User
    participant UI as "Compose Screen (HMI or Mobile)"
    participant VM as "HmiViewModel / MobileViewModel"
    participant Sim as "VehicleSimulator (:core)"
    participant Loop as "10 Hz Coroutine Tick"

    VM->>Sim: start(viewModelScope)
    loop Every 100 ms (deltaSeconds = 0.1f)
        Loop->>Sim: stepSimulation(0.1f)
        Sim-->>VM: Emits updated VehicleTelemetryState
        VM-->>UI: collectAsState() recomposes UI
    end

    User->>UI: Shifts to Drive (D) & sets Throttle +0.65
    UI->>VM: selectGear(Gear.DRIVE) / setThrottle(0.65f)
    VM->>Sim: Updates gear & throttleInput
    Sim-->>UI: Speedometer, kW Power, RPM & Range animate live

    User->>UI: Taps "Low Tire" Fault Demo
    UI->>VM: injectLowTireFault()
    VM->>Sim: Adds TPMS-04 alert & sets rearRightPsi = 26.4f
    Sim-->>UI: Status bar badge & Diagnostics/Alerts feed update
```

---

## 4. Powertrain & Gear Safety State Machine

```mermaid
stateDiagram-v2
    [*] --> PARK
    PARK --> DRIVE : "selectGear(D)"
    PARK --> REVERSE : "selectGear(R)"
    PARK --> NEUTRAL : "selectGear(N)"

    DRIVE --> NEUTRAL : "selectGear(N)"
    DRIVE --> PARK : "selectGear(P) when speed <= 5 km/h"
    DRIVE --> REVERSE : "selectGear(R) when speed <= 5 km/h"
    DRIVE --> DRIVE : "Blocked if speed > 5 km/h (sets status banner)"

    REVERSE --> NEUTRAL : "selectGear(N)"
    REVERSE --> PARK : "selectGear(P) when speed <= 5 km/h"
    REVERSE --> DRIVE : "selectGear(D)"

    NEUTRAL --> DRIVE : "selectGear(D)"
    NEUTRAL --> PARK : "selectGear(P) when speed <= 5 km/h"

    state PARK {
        [*] --> Idle
        Idle --> Charging : "toggleCharging() -> +0.45%/s up to chargeLimitPercent"
        Charging --> Idle : "Reaches chargeLimitPercent or leaves PARK"
    }
```

---

## 5. Module Breakdown

### `:core` (`com.demo.hmi.core`)
- **Models** (`VehicleModels.kt`):
  - `Gear`: `PARK` (`P`), `REVERSE` (`R`), `NEUTRAL` (`N`), `DRIVE` (`D`)
  - `DriveMode`: `ECO` (0.72x power, 1.25x regen, 140 km/h cap), `COMFORT` (1.0x / 1.0x / 180 km/h), `SPORT` (1.35x / 0.85x / 215 km/h)
  - `ClimateState`: Dual-zone temperatures (`16°C–28°C`), fan speed (`0–7`), A/C, Auto, Sync, Recirculation, Front/Rear Defrost, 3-level driver & passenger seat heaters
  - `MediaState`: 3 built-in tracks, play/pause, seek, auto-advance, and cabin volume (`0–100%`)
  - `TirePressures`, `VehicleAlert` (`INFO`, `WARNING`, `CRITICAL`), `TripRecord`
- **Simulator** (`VehicleSimulator.kt`):
  - Deterministic `stepSimulation(deltaSeconds)` method so physics can be stepped both at 10 Hz in live apps and synchronously in JUnit tests.
  - Updates `speedKmh`, `powerKw`, `rpm`, `batteryPercent` (`5%–100%`), `estimatedRangeKm`, `odometerKm`, `tripDistanceKm`, and `motorTempC`.

### `:hmi-app` (*Apex Cockpit HMI*)
- **Persistent Chrome**: `HmiStatusBar` (blinking turn signals, headlights, door lock, gear/mode pill, ambient temp, alert badge, battery/range) + `HmiNavRail` (large touch targets for automotive ergonomics).
- **Screens**:
  1. `CockpitScreen`: Custom Canvas `SpeedometerGauge`, `AdasLanePreview`, `PowerRegenGauge`, bottom metrics strip, and right-hand Drive Simulator panel.
  2. `ClimateScreen`: Driver/passenger zone cards with steppers, seat heat cyclers, fan slider, and HVAC mode pills.
  3. `MediaScreen`: Now-playing card, progress scrubber, transport controls, volume slider, and audio queue.
  4. `DiagnosticsScreen`: 4-wheel TPMS cards, fault injection buttons (`Low Tire`, `BMS Temp`, `Reset`), and dismissible DTC alerts.

### `:mobile-app` (*Apex Companion*)
- **Material 3 Navigation**: `TopAppBar` + 4-destination `NavigationBar` (`Overview`, `Trips`, `Alerts`, `Settings`) with alert badge count.
- **Screens**:
  1. `OverviewScreen`: Battery/range hero card, Lock/Unlock, Climate Pre-condition, Charge Start/Stop, Flash/Horn, Charge Limit slider (`50%–100%`), cabin temp stepper.
  2. `TripsScreen`: Distance/Efficiency/Energy KPI cards, Canvas `EfficiencyBarChart`, and clickable trip detail `AlertDialog`.
  3. `AlertsScreen`: `FilterChip` severity filters, tire fault simulator, and `Intent.ACTION_SEND` vehicle health report exporter.
  4. `SettingsDemoScreen`: `System`/`Light`/`Dark` theme selector, Android 12+ Material You dynamic color toggle, and Android 13+ `POST_NOTIFICATIONS` notification demo via `DemoNotificationHelper`.

---

## 6. Build & Test Commands

```bash
# Run unit tests across :core, :hmi-app, and :mobile-app and build both debug APKs
./gradlew testDebugUnitTest assembleDebug
```

Generated debug APKs:
- `hmi-app/build/outputs/apk/debug/hmi-app-debug.apk`
- `mobile-app/build/outputs/apk/debug/mobile-app-debug.apk`
