package com.example.a211794_srehari_norizal_project2.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ListenerRegistration
import com.example.a211794_srehari_norizal_project2.data.cloud.CommunitySession
import com.example.a211794_srehari_norizal_project2.data.cloud.FirestoreRepository
import com.example.a211794_srehari_norizal_project2.data.local.AcousticDatabase
import com.example.a211794_srehari_norizal_project2.data.local.AcousticRepository
import com.example.a211794_srehari_norizal_project2.data.local.AcousticSessionEntity
import com.example.a211794_srehari_norizal_project2.data.remote.AcousticLocationPreset
import com.example.a211794_srehari_norizal_project2.data.remote.AcousticLocationPresets
import com.example.a211794_srehari_norizal_project2.data.remote.AmbientGuidanceMapper
import com.example.a211794_srehari_norizal_project2.data.remote.AmbientNoiseGuidance
import com.example.a211794_srehari_norizal_project2.data.remote.RetrofitClient
import com.example.a211794_srehari_norizal_project2.data.remote.WeatherResponse
import com.example.a211794_srehari_norizal_project2.sensor.MotionReading
import com.example.a211794_srehari_norizal_project2.sensor.MotionSensorManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.pow

data class WeatherUiState(
    val isLoading: Boolean = false,
    val selectedLocation: AcousticLocationPreset = AcousticLocationPresets.ALL.first(),
    val response: WeatherResponse? = null,
    val guidance: AmbientNoiseGuidance? = null,
    val errorMessage: String? = null
)

data class CloudUiState(
    val isConnecting: Boolean = true,
    val sessions: List<CommunitySession> = emptyList(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

data class SafetyCalcResult(
    val volumeDb: Int = 85,
    val plannedMins: Int = 60,
    val maxSafeMins: Double = 480.0,
    val dailyDosePercent: Double = 12.5,
    val riskLabel: String = "SAFE",
    val recommendation: String = "Within WHO 85 dB / 8-hour reference threshold."
)

class AcousticViewModel(application: Application) : AndroidViewModel(application) {

    // Local Room Repository
    private val localRepo: AcousticRepository = AcousticRepository(
        AcousticDatabase.getDatabase(application).acousticSessionDao()
    )

    // Cloud Firebase Repository
    private val firestoreRepo = FirestoreRepository()
    private var firestoreListener: ListenerRegistration? = null

    // Hardware Sensor Wrapper
    private val motionSensorManager: MotionSensorManager = MotionSensorManager(application) { reading ->
        _motionReading.value = reading
    }

    // 1. Room Flow -> StateFlow for Compose
    val sessions: StateFlow<List<AcousticSessionEntity>> = localRepo.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observeSessionById(sessionId: Int): Flow<AcousticSessionEntity?> =
        localRepo.getSessionById(sessionId)

    // 2. Live Accelerometer State
    private val _motionReading: MutableStateFlow<MotionReading> = MutableStateFlow(
        MotionReading(sensorAvailable = motionSensorManager.hasAccelerometer)
    )
    val motionReading: StateFlow<MotionReading> = _motionReading.asStateFlow()

    // 3. Open-Meteo Retrofit State
    private val _weatherState = MutableStateFlow(WeatherUiState())
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    // 4. Firebase Firestore Community Feed State
    private val _cloudState = MutableStateFlow(CloudUiState())
    val cloudState: StateFlow<CloudUiState> = _cloudState.asStateFlow()

    // 5. WHO Safe-Exposure Calculator State
    private val _calcState = MutableStateFlow(calculateSafety(82, 45))
    val calcState: StateFlow<SafetyCalcResult> = _calcState.asStateFlow()

    // 6. Temporary Toast/Banner Feedback
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        fetchWeather(AcousticLocationPresets.ALL.first())
        startCloudListener()
    }

    // --- Sensor Lifecycle Control ---
    fun startMotionSensor() {
        motionSensorManager.startListening()
    }

    fun stopMotionSensor() {
        motionSensorManager.stopListening()
        _motionReading.value = _motionReading.value.copy(isListening = false)
    }

    // --- Room CRUD Actions ---
    fun saveSession(
        title: String,
        eqPreset: String,
        outputDevice: String,
        durationMins: Int,
        estimatedDb: Int,
        shareToCloud: Boolean,
        author: String = "Sre Hari (A211794)",
        note: String = "",
        onDone: () -> Unit = {}
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            _feedbackMessage.value = "Please enter a session title."
            return
        }

        val currentRisk = _motionReading.value.riskLevel
        val entity = AcousticSessionEntity(
            title = cleanTitle,
            eqPreset = eqPreset.trim().ifEmpty { "Flat Reference" },
            outputDevice = outputDevice.trim().ifEmpty { "Simgot EW200" },
            durationMins = durationMins.coerceIn(1, 720),
            estimatedDb = estimatedDb.coerceIn(50, 115),
            motionRiskLevel = currentRisk,
            isCompleted = false,
            syncedToCloud = false
        )

        viewModelScope.launch {
            val insertedId = localRepo.insert(entity).toInt()
            if (shareToCloud) {
                firestoreRepo.publishSession(
                    author = author,
                    title = entity.title,
                    eqPreset = entity.eqPreset,
                    outputDevice = entity.outputDevice,
                    durationMins = entity.durationMins,
                    estimatedDb = entity.estimatedDb,
                    motionRiskLevel = entity.motionRiskLevel,
                    note = note.ifBlank { "Shared from Acoustic Wellness Project 2" },
                    onSuccess = {
                        viewModelScope.launch {
                            localRepo.update(entity.copy(id = insertedId, syncedToCloud = true))
                        }
                        _feedbackMessage.value = "Saved to Room and shared to Firestore!"
                        onDone()
                    },
                    onFailure = { error ->
                        _feedbackMessage.value = "Saved to Room. Cloud sync failed: $error"
                        onDone()
                    }
                )
            } else {
                _feedbackMessage.value = "Session saved locally to Room SQLite."
                onDone()
            }
        }
    }

    fun toggleSessionCompleted(session: AcousticSessionEntity) {
        viewModelScope.launch {
            localRepo.update(session.copy(isCompleted = !session.isCompleted))
        }
    }

    fun updateSessionDetails(
        session: AcousticSessionEntity,
        title: String,
        eqPreset: String,
        outputDevice: String,
        durationMins: Int,
        estimatedDb: Int
    ) {
        viewModelScope.launch {
            localRepo.update(
                session.copy(
                    title = title.trim().ifEmpty { session.title },
                    eqPreset = eqPreset.trim().ifEmpty { session.eqPreset },
                    outputDevice = outputDevice.trim().ifEmpty { session.outputDevice },
                    durationMins = durationMins.coerceIn(1, 720),
                    estimatedDb = estimatedDb.coerceIn(50, 115)
                )
            )
            _feedbackMessage.value = "Updated record in Room SQLite."
        }
    }

    fun deleteSession(session: AcousticSessionEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            localRepo.delete(session)
            _feedbackMessage.value = "Deleted from Room SQLite."
            onDone()
        }
    }

    fun shareExistingSessionToCloud(
        session: AcousticSessionEntity,
        author: String = "Sre Hari (A211794)",
        note: String = "Verified safe-listening log"
    ) {
        firestoreRepo.publishSession(
            author = author,
            title = session.title,
            eqPreset = session.eqPreset,
            outputDevice = session.outputDevice,
            durationMins = session.durationMins,
            estimatedDb = session.estimatedDb,
            motionRiskLevel = session.motionRiskLevel,
            note = note,
            onSuccess = {
                viewModelScope.launch {
                    localRepo.update(session.copy(syncedToCloud = true))
                }
                _feedbackMessage.value = "Synced '${session.title}' to Firebase Firestore!"
            },
            onFailure = { error ->
                _feedbackMessage.value = "Cloud share failed: $error"
            }
        )
    }

    fun seedDemoSessions() {
        viewModelScope.launch {
            val demoList = listOf(
                AcousticSessionEntity(
                    title = "Evening FLAC Study",
                    eqPreset = "Crinacle 711 AutoEQ",
                    outputDevice = "Simgot EW200 + KA11",
                    durationMins = 45,
                    estimatedDb = 74,
                    motionRiskLevel = "LOW",
                    isCompleted = true,
                    syncedToCloud = false
                ),
                AcousticSessionEntity(
                    title = "Campus Shuttle Commute",
                    eqPreset = "Warm Balanced",
                    outputDevice = "Simgot EW200 + JM21",
                    durationMins = 30,
                    estimatedDb = 82,
                    motionRiskLevel = "MODERATE",
                    isCompleted = false,
                    syncedToCloud = false
                ),
                AcousticSessionEntity(
                    title = "Night Focus Mix",
                    eqPreset = "MSEB Reference",
                    outputDevice = "Moondrop Dawn Pro 2",
                    durationMins = 60,
                    estimatedDb = 76,
                    motionRiskLevel = "LOW",
                    isCompleted = false,
                    syncedToCloud = false
                )
            )
            demoList.forEach { localRepo.insert(it) }
            _feedbackMessage.value = "Loaded 3 sample sessions into Room SQLite."
        }
    }

    // --- Quick Sensor Check-In to Room ---
    fun logSensorSnapshotToRoom() {
        val reading = _motionReading.value
        val suggestedDb = when (reading.riskLevel) {
            "HIGH" -> 78
            "MODERATE" -> 80
            else -> 74
        }
        saveSession(
            title = "Motion Check-In (${reading.riskLevel})",
            eqPreset = "Safe Cap Auto",
            outputDevice = "POCO X5 Pro 5G / Sensor",
            durationMins = 15,
            estimatedDb = suggestedDb,
            shareToCloud = false
        )
    }

    // --- Retrofit Weather API ---
    fun fetchWeather(location: AcousticLocationPreset = _weatherState.value.selectedLocation) {
        _weatherState.value = _weatherState.value.copy(
            isLoading = true,
            selectedLocation = location,
            errorMessage = null
        )
        viewModelScope.launch {
            try {
                val res = RetrofitClient.weatherApi.getCurrentWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
                val guidance = AmbientGuidanceMapper.evaluate(res.current)
                _weatherState.value = WeatherUiState(
                    isLoading = false,
                    selectedLocation = location,
                    response = res,
                    guidance = guidance,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _weatherState.value = _weatherState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Unable to fetch Open-Meteo data. Check internet connection."
                )
            }
        }
    }

    // --- Firebase Firestore Community Actions ---
    fun startCloudListener() {
        firestoreListener?.remove()
        _cloudState.value = _cloudState.value.copy(isConnecting = true, errorMessage = null)
        firestoreListener = firestoreRepo.observeCommunitySessions(
            onUpdate = { list ->
                _cloudState.value = CloudUiState(
                    isConnecting = false,
                    sessions = list,
                    statusMessage = "Live (${list.size} posts)",
                    errorMessage = null
                )
            },
            onError = { err ->
                _cloudState.value = _cloudState.value.copy(
                    isConnecting = false,
                    errorMessage = err
                )
            }
        )
    }

    fun publishCommunityPledge(
        author: String,
        title: String,
        eqPreset: String,
        estimatedDb: Int,
        durationMins: Int,
        note: String,
        onDone: () -> Unit = {}
    ) {
        if (title.trim().isEmpty()) {
            _feedbackMessage.value = "Enter a pledge or track title before posting."
            return
        }
        firestoreRepo.publishSession(
            author = author,
            title = title,
            eqPreset = eqPreset,
            outputDevice = "Simgot EW200",
            durationMins = durationMins,
            estimatedDb = estimatedDb,
            motionRiskLevel = _motionReading.value.riskLevel,
            note = note,
            onSuccess = {
                _feedbackMessage.value = "Published live to Firebase Firestore!"
                onDone()
            },
            onFailure = { error ->
                _feedbackMessage.value = "Publish failed: $error"
            }
        )
    }

    fun cheerCommunityPost(docId: String) {
        firestoreRepo.incrementLike(docId) { err ->
            _feedbackMessage.value = err
        }
    }

    fun deleteCommunityPost(docId: String) {
        firestoreRepo.deleteSession(
            docId = docId,
            onSuccess = { _feedbackMessage.value = "Removed post from Firestore." },
            onFailure = { err -> _feedbackMessage.value = err }
        )
    }

    // --- WHO 85 dB Safe Exposure Calculator ---
    fun updateCalculator(volumeDb: Int, plannedMins: Int) {
        _calcState.value = calculateSafety(volumeDb, plannedMins)
    }

    private fun calculateSafety(volumeDb: Int, plannedMins: Int): SafetyCalcResult {
        // WHO / NIOSH 3 dB exchange rate: 85 dB allows 480 minutes (8 hours)
        val clampedDb = volumeDb.coerceIn(60, 110)
        val clampedMins = plannedMins.coerceIn(5, 480)
        val maxSafeMins = 480.0 * 2.0.pow((85.0 - clampedDb) / 3.0)
        val dosePercent = (clampedMins / maxSafeMins) * 100.0

        val (risk, advice) = when {
            dosePercent >= 100.0 -> "DANGER" to
                "Exceeds daily safe noise dose! Lower volume by at least 3-6 dB or cut listening time immediately."
            dosePercent >= 60.0 -> "CAUTION" to
                "Approaching WHO daily exposure limit. Take a 10-minute silent recovery break before continuing."
            else -> "SAFE" to
                "Comfortably within WHO safe-listening guidelines (85 dB / 8h reference)."
        }

        return SafetyCalcResult(
            volumeDb = clampedDb,
            plannedMins = clampedMins,
            maxSafeMins = maxSafeMins,
            dailyDosePercent = dosePercent,
            riskLabel = risk,
            recommendation = advice
        )
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        firestoreListener?.remove()
        motionSensorManager.stopListening()
    }
}
