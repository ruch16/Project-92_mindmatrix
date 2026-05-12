package com.kaushalya.karnataka.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.data.repository.WorkerRepository
import com.kaushalya.karnataka.util.BackupManager
import com.kaushalya.karnataka.util.QrCodeEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class DashboardTab { HOME, SERVICES, PROFILE, AI }

data class DashboardUiState(
    val activeTab: DashboardTab = DashboardTab.HOME,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WorkerDashboardViewModel @Inject constructor(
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

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    // ── Form states for editing ───────────────────────────────
    private val _editingService = MutableStateFlow<ServiceCard?>(null)
    val editingService: StateFlow<ServiceCard?> = _editingService.asStateFlow()

    // ── Init ──────────────────────────────────────────────────

    fun loadWorker(workerId: String) { _workerId.value = workerId }

    fun setTab(tab: DashboardTab) { _uiState.update { it.copy(activeTab = tab) } }

    // ── Worker profile updates ────────────────────────────────

    fun saveWorkerProfile(worker: Worker) {
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                repository.saveWorker(worker.copy(updatedAt = System.currentTimeMillis()))
                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun updateProfileImage(uri: String) {
        val w = worker.value ?: return
        viewModelScope.launch {
            repository.saveWorker(w.copy(profileImageUri = uri, updatedAt = System.currentTimeMillis()))
        }
    }

    fun addSkill(skill: String) {
        val w = worker.value ?: return
        if (skill.isBlank() || w.skills.contains(skill.trim())) return
        viewModelScope.launch {
            repository.saveWorker(w.copy(skills = w.skills + skill.trim()))
        }
    }

    fun removeSkill(skill: String) {
        val w = worker.value ?: return
        viewModelScope.launch {
            repository.saveWorker(w.copy(skills = w.skills - skill))
        }
    }

    fun addPhoto(uri: String) {
        val w = worker.value ?: return
        viewModelScope.launch { repository.addPhotoUri(w, uri) }
    }

    // ── Service card operations ───────────────────────────────

    fun startNewService() {
        _editingService.value = ServiceCard(
            workerId = _workerId.value ?: return,
            title = "", description = ""
        )
        setTab(DashboardTab.SERVICES)
    }

    fun startEditService(card: ServiceCard) { _editingService.value = card }

    fun cancelEditService() { _editingService.value = null }

    fun saveService(card: ServiceCard) {
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                repository.saveServiceCard(card)
                _editingService.value = null
                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun deleteService(card: ServiceCard) {
        viewModelScope.launch { repository.deleteServiceCard(card) }
    }

    // ── QR & Backup ───────────────────────────────────────────

    fun generateQr() {
        val wId = _workerId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            qrCodeEngine.generateAndSave(wId).onSuccess { path ->
                repository.updateQrPath(wId, path)
            }
        }
    }

    fun createBackup() {
        viewModelScope.launch {
            backupManager.createBackupZip().onSuccess { uri ->
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/zip"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(intent, "Backup to…")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun clearError()   { _uiState.update { it.copy(errorMessage = null) } }
    fun clearSuccess() { _uiState.update { it.copy(saveSuccess = false) } }
}
