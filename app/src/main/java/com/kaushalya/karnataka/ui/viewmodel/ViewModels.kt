package com.kaushalya.karnataka.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.data.repository.WorkerRepository
import com.kaushalya.karnataka.util.BackupManager
import com.kaushalya.karnataka.util.QrCodeEngine
import com.kaushalya.karnataka.util.VoiceEvent
import com.kaushalya.karnataka.util.VoiceInputManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── LandingViewModel ──────────────────────────────────────────
@HiltViewModel
class LandingViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    companion object {
        val KEY_DARK_MODE  = booleanPreferencesKey("dark_mode")
        val KEY_IS_KANNADA = booleanPreferencesKey("is_kannada")
    }

    val isDarkTheme: StateFlow<Boolean> = dataStore.data
        .map { it[KEY_DARK_MODE] ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val isKannada: StateFlow<Boolean> = dataStore.data
        .map { it[KEY_IS_KANNADA] ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun toggleDarkMode() = viewModelScope.launch {
        dataStore.edit { it[KEY_DARK_MODE] = !(it[KEY_DARK_MODE] ?: false) }
    }

    fun toggleLanguage() = viewModelScope.launch {
        dataStore.edit { it[KEY_IS_KANNADA] = !(it[KEY_IS_KANNADA] ?: false) }
    }
}

// ── WorkerProfileViewModel ────────────────────────────────────
sealed class BackupState {
    data object Loading : BackupState()
    data class Success(val zipUri: String) : BackupState()
    data class Error(val message: String) : BackupState()
}

@HiltViewModel
class WorkerProfileViewModel @Inject constructor(
    private val repository: WorkerRepository,
    private val qrCodeEngine: QrCodeEngine,
    private val backupManager: BackupManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _workerId = MutableStateFlow<String?>(null)

    val worker: StateFlow<Worker?> = _workerId
        .filterNotNull()
        .flatMapLatest { repository.observeWorker(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val serviceCards: StateFlow<List<ServiceCard>> = _workerId
        .filterNotNull()
        .flatMapLatest { repository.observeServiceCards(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reviews = _workerId
        .filterNotNull()
        .flatMapLatest { repository.observeReviews(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val qrPath: StateFlow<String?> = worker
        .map { it?.qrCodePath }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _backupState = MutableStateFlow<BackupState?>(null)
    val backupState: StateFlow<BackupState?> = _backupState.asStateFlow()

    fun loadWorker(workerId: String) { _workerId.value = workerId }

    fun addPhoto(uri: String) {
        val w = worker.value ?: return
        viewModelScope.launch { repository.addPhotoUri(w, uri) }
    }

    fun generateQrCode(workerId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            qrCodeEngine.generateAndSave(workerId)
                .onSuccess { path -> repository.updateQrPath(workerId, path) }
        }
    }

    fun deleteService(card: ServiceCard) {
        viewModelScope.launch { repository.deleteServiceCard(card) }
    }

    fun createBackup() {
        _backupState.value = BackupState.Loading
        viewModelScope.launch {
            backupManager.createBackupZip()
                .onSuccess { uri ->
                    _backupState.value = BackupState.Success(uri.toString())
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Backup to…")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                .onFailure { _backupState.value = BackupState.Error(it.message ?: "Backup failed") }
        }
    }

    fun dismissBackupState() { _backupState.value = null }
}

// ── AddServiceViewModel ───────────────────────────────────────
@HiltViewModel
class AddServiceViewModel @Inject constructor(
    private val repository: WorkerRepository,
    private val voiceInputManager: VoiceInputManager
) : ViewModel() {

    private val _serviceCard = MutableStateFlow<ServiceCard?>(null)
    val serviceCard: StateFlow<ServiceCard?> = _serviceCard.asStateFlow()

    private val _voiceState = MutableStateFlow<VoiceEvent?>(null)
    val voiceState: StateFlow<VoiceEvent?> = _voiceState.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private var voiceJob: Job? = null

    fun loadServiceCard(id: String) {
        viewModelScope.launch {
            _serviceCard.value = repository.getServiceCardById(id)
        }
    }

    fun saveServiceCard(card: ServiceCard) {
        viewModelScope.launch { repository.saveServiceCard(card) }
    }

    fun startVoiceInput(language: String = VoiceInputManager.LANG_KANNADA) {
        voiceJob?.cancel()
        _isListening.value = true
        voiceJob = viewModelScope.launch {
            voiceInputManager.listen(language).collect { event ->
                _voiceState.value = event
                if (event is VoiceEvent.Result || event is VoiceEvent.Error) {
                    _isListening.value = false
                }
            }
        }
    }

    fun stopVoiceInput() {
        voiceJob?.cancel(); voiceJob = null
        _isListening.value = false; _voiceState.value = null
    }

    override fun onCleared() { super.onCleared(); stopVoiceInput() }
}

// ── RegisterWorkerViewModel ───────────────────────────────────
@HiltViewModel
class RegisterWorkerViewModel @Inject constructor(
    private val repository: WorkerRepository
) : ViewModel() {
    fun registerWorker(worker: Worker) {
        viewModelScope.launch { repository.saveWorker(worker) }
    }
}

// ── WorkerListViewModel ───────────────────────────────────────
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class WorkerListViewModel @Inject constructor(
    private val repository: WorkerRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val workers: StateFlow<List<Worker>> = _searchQuery
        .debounce(300L)
        .flatMapLatest { q ->
            if (q.isBlank()) repository.observeAllWorkers()
            else             repository.searchWorkers(q)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun deleteWorker(worker: Worker) {
        viewModelScope.launch { repository.deleteWorker(worker) }
    }
}
