package com.example.a211794_srehari_norizal_project2.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.sqrt

data class MotionReading(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 9.81f,
    val totalMagnitude: Float = 9.81f,
    val dynamicAcceleration: Float = 0f,
    val riskLevel: String = "LOW",
    val statusLabel: String = "Stationary — Quiet Listening",
    val recommendation: String = "Device is steady. Safe to listen at low-to-moderate volume (<= 75 dB).",
    val sensorAvailable: Boolean = true,
    val isListening: Boolean = false
)

class MotionSensorManager(
    context: Context,
    private val onReadingChanged: (MotionReading) -> Unit
) : SensorEventListener {

    companion object {
        // Quick Q&A edit points: adjust thresholds live when requested
        const val MODERATE_MOTION_THRESHOLD = 1.5f  // m/s^2 above gravity
        const val HIGH_MOTION_THRESHOLD = 3.5f      // m/s^2 above gravity
    }

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var registered = false

    val hasAccelerometer: Boolean
        get() = accelerometer != null

    fun startListening() {
        if (registered) return
        val sensor = accelerometer
        if (sensor == null) {
            onReadingChanged(
                MotionReading(
                    sensorAvailable = false,
                    isListening = false,
                    statusLabel = "No Accelerometer Detected",
                    recommendation = "Switch to POCO X5 Pro 5G or open Emulator Extended Controls > Virtual Sensors."
                )
            )
            return
        }
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        registered = true
    }

    fun stopListening() {
        if (!registered) return
        sensorManager.unregisterListener(this)
        registered = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val magnitude = sqrt(x * x + y * y + z * z)
        val delta = abs(magnitude - SensorManager.GRAVITY_EARTH)

        val (risk, status, advice) = when {
            delta >= HIGH_MOTION_THRESHOLD -> Triple(
                "HIGH",
                "High Motion / Transit Jolts",
                "Strong vibration detected! Commuters often push headphones past 85 dB to mask noise. Lower volume or pause playback briefly."
            )
            delta >= MODERATE_MOTION_THRESHOLD -> Triple(
                "MODERATE",
                "Walking / Moderate Movement",
                "Steady movement detected. Keep volume under 80 dB and rely on snug IEM seal instead of raising gain."
            )
            else -> Triple(
                "LOW",
                "Stationary — Quiet Study",
                "Device is steady. Maintain comfortable volume below 75 dB for healthy extended listening."
            )
        }

        onReadingChanged(
            MotionReading(
                x = x,
                y = y,
                z = z,
                totalMagnitude = magnitude,
                dynamicAcceleration = delta,
                riskLevel = risk,
                statusLabel = status,
                recommendation = advice,
                sensorAvailable = true,
                isListening = true
            )
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op for accelerometer demo
    }
}
