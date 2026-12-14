package com.demo.hmi.core.model

/**
 * Transmission gear positions supported by the simulated EV powertrain.
 */
enum class Gear(val label: String) {
    PARK("P"),
    REVERSE("R"),
    NEUTRAL("N"),
    DRIVE("D")
}

/**
 * Driving dynamics presets affecting acceleration curve, top speed, and regenerative braking.
 */
enum class DriveMode(
    val label: String,
    val powerMultiplier: Float,
    val regenMultiplier: Float,
    val maxSpeedKmh: Float
) {
    ECO("Eco", powerMultiplier = 0.72f, regenMultiplier = 1.25f, maxSpeedKmh = 140f),
    COMFORT("Comfort", powerMultiplier = 1.0f, regenMultiplier = 1.0f, maxSpeedKmh = 180f),
    SPORT("Sport", powerMultiplier = 1.35f, regenMultiplier = 0.85f, maxSpeedKmh = 215f)
}

/**
 * Diagnostic severity levels displayed across both the cockpit HMI and companion mobile app.
 */
enum class AlertSeverity(val label: String) {
    INFO("Info"),
    WARNING("Warning"),
    CRITICAL("Critical")
}

/**
 * Represents an active diagnostic trouble code (DTC) or vehicle status alert.
 */
data class VehicleAlert(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val timestampLabel: String
)

/**
 * Tire pressure readings in PSI for all four wheels.
 */
data class TirePressures(
    val frontLeftPsi: Float = 36.0f,
    val frontRightPsi: Float = 36.2f,
    val rearLeftPsi: Float = 35.8f,
    val rearRightPsi: Float = 36.1f
)

/**
 * Dual-zone HVAC and cabin comfort settings.
 */
data class ClimateState(
    val driverTempC: Int = 21,
    val passengerTempC: Int = 22,
    val fanSpeed: Int = 3,
    val isAcOn: Boolean = true,
    val isAuto: Boolean = true,
    val isRecirculate: Boolean = false,
    val isFrontDefrost: Boolean = false,
    val isRearDefrost: Boolean = false,
    val driverSeatHeat: Int = 0,
    val passengerSeatHeat: Int = 0,
    val isSync: Boolean = false
)

/**
 * Audio track metadata for the infotainment media player.
 */
data class MediaTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSec: Int,
    val accentHex: Long
)

/**
 * Current playback state for the HMI media module.
 */
data class MediaState(
    val tracks: List<MediaTrack> = defaultTracks(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionSec: Int = 42,
    val volume: Int = 45
) {
    val currentTrack: MediaTrack
        get() = tracks.getOrElse(currentIndex) { tracks.first() }

    companion object {
        fun defaultTracks(): List<MediaTrack> = listOf(
            MediaTrack(
                id = "trk-1",
                title = "Midnight Autobahn",
                artist = "Nordic Pulse",
                album = "Electric Horizon",
                durationSec = 214,
                accentHex = 0xFF38BDF8
            ),
            MediaTrack(
                id = "trk-2",
                title = "Silicon Coastline",
                artist = "Kairo & The Synths",
                album = "Night Drive Vol. 2",
                durationSec = 196,
                accentHex = 0xFFA855F7
            ),
            MediaTrack(
                id = "trk-3",
                title = "Zero Emission",
                artist = "Solaris Ensemble",
                album = "Telemetry",
                durationSec = 248,
                accentHex = 0xFF34D399
            )
        )
    }
}

/**
 * Historical trip summary shown in the mobile companion app analytics screen.
 */
data class TripRecord(
    val id: String,
    val title: String,
    val dateLabel: String,
    val distanceKm: Float,
    val durationMin: Int,
    val avgEfficiencyWhPerKm: Int,
    val energyUsedKwh: Float
)

/**
 * Snapshot of all vehicle telemetry, controls, media, climate, and diagnostics.
 */
data class VehicleTelemetryState(
    val vehicleName: String = "Apex EV-01 Concept",
    val speedKmh: Float = 0f,
    val powerKw: Float = 0f,
    val rpm: Int = 0,
    val gear: Gear = Gear.PARK,
    val driveMode: DriveMode = DriveMode.COMFORT,
    val batteryPercent: Float = 82.0f,
    val estimatedRangeKm: Int = 384,
    val outsideTempC: Int = 22,
    val odometerKm: Float = 14826.4f,
    val tripDistanceKm: Float = 42.8f,
    val isLocked: Boolean = false,
    val isCharging: Boolean = false,
    val chargeLimitPercent: Int = 80,
    val headlightsOn: Boolean = true,
    val leftTurnSignal: Boolean = false,
    val rightTurnSignal: Boolean = false,
    val adasActive: Boolean = true,
    val cruiseTargetKmh: Int = 80,
    val throttleInput: Float = 0f,
    val tirePressures: TirePressures = TirePressures(),
    val batteryTempC: Int = 31,
    val motorTempC: Int = 46,
    val climate: ClimateState = ClimateState(),
    val media: MediaState = MediaState(),
    val alerts: List<VehicleAlert> = defaultAlerts(),
    val recentTrips: List<TripRecord> = defaultTrips(),
    val lastStatusBanner: String? = null
) {
    companion object {
        fun defaultAlerts(): List<VehicleAlert> = listOf(
            VehicleAlert(
                id = "alt-info-1",
                code = "SYS-001",
                title = "OTA Firmware 4.2 Ready",
                description = "Infotainment & ADAS calibration update is staged for install while parked.",
                severity = AlertSeverity.INFO,
                timestampLabel = "Today, 09:15"
            )
        )

        fun defaultTrips(): List<TripRecord> = listOf(
            TripRecord(
                id = "trp-1",
                title = "Tech Park Commute",
                dateLabel = "Today, 08:40",
                distanceKm = 24.6f,
                durationMin = 34,
                avgEfficiencyWhPerKm = 148,
                energyUsedKwh = 3.64f
            ),
            TripRecord(
                id = "trp-2",
                title = "Coastal Highway Loop",
                dateLabel = "Yesterday, 18:10",
                distanceKm = 68.2f,
                durationMin = 58,
                avgEfficiencyWhPerKm = 162,
                energyUsedKwh = 11.05f
            ),
            TripRecord(
                id = "trp-3",
                title = "Downtown Supercharger",
                dateLabel = "Dec 12, 14:20",
                distanceKm = 12.4f,
                durationMin = 19,
                avgEfficiencyWhPerKm = 139,
                energyUsedKwh = 1.72f
            ),
            TripRecord(
                id = "trp-4",
                title = "Hilltop Observatory",
                dateLabel = "Dec 10, 10:05",
                distanceKm = 41.0f,
                durationMin = 49,
                avgEfficiencyWhPerKm = 174,
                energyUsedKwh = 7.13f
            )
        )
    }
}
