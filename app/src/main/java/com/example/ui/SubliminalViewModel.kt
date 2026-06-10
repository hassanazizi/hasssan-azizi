package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Affirmation
import com.example.data.AffirmationDatabase
import com.example.data.AffirmationRepository
import com.example.data.SettingsManager
import com.example.service.SubliminalService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Random

class SubliminalViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AffirmationDatabase.getDatabase(application)
    private val repository = AffirmationRepository(database.affirmationDao())
    val settingsManager = SettingsManager(application)

    // Reactive database stream
    val allAffirmations: StateFlow<List<Affirmation>> = repository.allAffirmations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI state mirrored from SettingsManager to make Composable reactive
    private val _isServiceActive = MutableStateFlow(settingsManager.isServiceActive)
    val isServiceActive = _isServiceActive.asStateFlow()

    private val _flashDurationMs = MutableStateFlow(settingsManager.flashDurationMs)
    val flashDurationMs = _flashDurationMs.asStateFlow()

    private val _opacityPercent = MutableStateFlow(settingsManager.opacityPercent)
    val opacityPercent = _opacityPercent.asStateFlow()

    private val _minIntervalSeconds = MutableStateFlow(settingsManager.minIntervalSeconds)
    val minIntervalSeconds = _minIntervalSeconds.asStateFlow()

    private val _maxIntervalSeconds = MutableStateFlow(settingsManager.maxIntervalSeconds)
    val maxIntervalSeconds = _maxIntervalSeconds.asStateFlow()

    private val _textSizeSp = MutableStateFlow(settingsManager.textSizeSp)
    val textSizeSp = _textSizeSp.asStateFlow()

    private val _positionMode = MutableStateFlow(settingsManager.positionMode)
    val positionMode = _positionMode.asStateFlow()

    // In-app practice simulator loop state
    private val _simulatedAffirmation = MutableStateFlow<String?>(null)
    val simulatedAffirmation = _simulatedAffirmation.asStateFlow()

    private val _isSimulatorRunning = MutableStateFlow(false)
    val isSimulatorRunning = _isSimulatorRunning.asStateFlow()

    private var simulatorJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensurePresets()
        }
    }

    // Toggle the background system alert-window service
    fun toggleService() {
        val newState = !_isServiceActive.value
        _isServiceActive.value = newState
        settingsManager.isServiceActive = newState
        
        if (newState) {
            SubliminalService.start(getApplication())
        } else {
            SubliminalService.stop(getApplication())
        }
    }

    fun setFlashDuration(duration: Long) {
        _flashDurationMs.value = duration
        settingsManager.flashDurationMs = duration
        restartServiceIfRunning()
    }

    fun setOpacity(percent: Int) {
        _opacityPercent.value = percent
        settingsManager.opacityPercent = percent
        restartServiceIfRunning()
    }

    fun setIntervalRange(min: Int, max: Int) {
        val finalMin = min.coerceAtLeast(1)
        val finalMax = max.coerceAtLeast(finalMin + 1)
        _minIntervalSeconds.value = finalMin
        _maxIntervalSeconds.value = finalMax
        settingsManager.minIntervalSeconds = finalMin
        settingsManager.maxIntervalSeconds = finalMax
        restartServiceIfRunning()
    }

    fun setTextSize(size: Int) {
        _textSizeSp.value = size
        settingsManager.textSizeSp = size
        restartServiceIfRunning()
    }

    fun setPositionMode(mode: String) {
        _positionMode.value = mode
        settingsManager.positionMode = mode
        restartServiceIfRunning()
    }

    private fun restartServiceIfRunning() {
        if (_isServiceActive.value) {
            SubliminalService.start(getApplication())
        }
    }

    // Interactive In-App Subliminal Flash Simulator
    fun toggleSimulator() {
        if (_isSimulatorRunning.value) {
            stopSimulator()
        } else {
            startSimulator()
        }
    }

    private fun startSimulator() {
        _isSimulatorRunning.value = true
        simulatorJob?.cancel()
        simulatorJob = viewModelScope.launch {
            val random = Random()
            while (_isSimulatorRunning.value) {
                // Get all active user enabled phrases
                val enabledList = allAffirmations.value.filter { it.isEnabled }
                val sentence = if (enabledList.isNotEmpty()) {
                    enabledList[random.nextInt(enabledList.size)].text
                } else {
                    "من در کمال شادمانی و اقتدار هستم."
                }

                // Display Flash (brief, transparent overlay simulated on view)
                _simulatedAffirmation.value = sentence
                delay(_flashDurationMs.value)
                _simulatedAffirmation.value = null

                // Delay with randomized range intervals
                val minSec = _minIntervalSeconds.value
                val maxSec = _maxIntervalSeconds.value
                val diff = (maxSec - minSec).coerceAtLeast(1)
                val delayTime = random.nextInt(diff + 1) + minSec
                delay(delayTime * 1000L)
            }
        }
    }

    fun stopSimulator() {
        _isSimulatorRunning.value = false
        _simulatedAffirmation.value = null
        simulatorJob?.cancel()
        simulatorJob = null
    }

    // CRUD Functions
    fun addAffirmation(text: String, category: String) {
        viewModelScope.launch {
            repository.insert(Affirmation(text = text, category = category))
        }
    }

    fun updateAffirmation(affirmation: Affirmation) {
        viewModelScope.launch {
            repository.update(affirmation)
        }
    }

    fun deleteAffirmation(affirmation: Affirmation) {
        viewModelScope.launch {
            repository.delete(affirmation)
        }
    }

    override fun onCleared() {
        stopSimulator()
        super.onCleared()
    }
}
