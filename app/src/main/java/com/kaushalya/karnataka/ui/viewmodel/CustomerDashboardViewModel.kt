package com.kaushalya.karnataka.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaushalya.karnataka.data.db.entity.Review
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.data.repository.AuthRepository
import com.kaushalya.karnataka.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WorkerFilter(
    val query: String = "",
    val category: TradeCategory? = null,
    val district: String = "",
    val minRating: Float = 0f,
    val maxPrice: Double = 0.0,
    val sortBy: SortOption = SortOption.RATING
)

enum class SortOption(val labelEn: String, val labelKn: String) {
    RATING("Top Rated", "ಅತ್ಯುತ್ತಮ ರೇಟಿಂಗ್"),
    EXPERIENCE("Most Experienced", "ಹೆಚ್ಚು ಅನುಭವ"),
    JOBS("Most Jobs Done", "ಹೆಚ್ಚು ಕೆಲಸ"),
    NAME("Name A–Z", "ಹೆಸರು A–Z")
}

enum class ViewMode { GRID, LIST }

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class CustomerDashboardViewModel @Inject constructor(
    private val workerRepository: WorkerRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // Session
    val sessionUserId   = authRepository.sessionUserId
    val sessionUserName = authRepository.sessionUserName

    // Filter state
    private val _filter = MutableStateFlow(WorkerFilter())
    val filter: StateFlow<WorkerFilter> = _filter.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.LIST)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    // Filtered + sorted worker list
    val workers: StateFlow<List<Worker>> = _filter
        .debounce(280L)
        .flatMapLatest { f ->
            if (f.query.isBlank()) workerRepository.observeAllWorkers()
            else workerRepository.searchWorkers(f.query)
        }
        .map { list -> applyFilter(list, _filter.value) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Reviews for currently viewed worker
    private val _viewingWorkerId = MutableStateFlow<String?>(null)

    val viewingWorker: StateFlow<Worker?> = _viewingWorkerId
        .filterNotNull()
        .flatMapLatest { workerRepository.observeWorker(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val viewingReviews: StateFlow<List<Review>> = _viewingWorkerId
        .filterNotNull()
        .flatMapLatest { workerRepository.observeReviews(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun openWorker(workerId: String) { _viewingWorkerId.value = workerId }

    // Filter actions
    fun onQueryChange(q: String)         = _filter.update { it.copy(query = q) }
    fun onCategoryChange(c: TradeCategory?) = _filter.update { it.copy(category = c) }
    fun onDistrictChange(d: String)      = _filter.update { it.copy(district = d) }
    fun onMinRatingChange(r: Float)      = _filter.update { it.copy(minRating = r) }
    fun onMaxPriceChange(p: Double)      = _filter.update { it.copy(maxPrice = p) }
    fun onSortChange(s: SortOption)      = _filter.update { it.copy(sortBy = s) }
    fun resetFilters()                   { _filter.value = WorkerFilter() }
    fun toggleViewMode()                 = _viewMode.update { if (it == ViewMode.LIST) ViewMode.GRID else ViewMode.LIST }

    // Submit review
    fun submitReview(review: Review) {
        viewModelScope.launch { workerRepository.submitReview(review) }
    }

    private fun applyFilter(list: List<Worker>, f: WorkerFilter): List<Worker> {
        var result = list
        if (f.category != null)       result = result.filter { it.tradeCategory == f.category }
        if (f.district.isNotBlank())  result = result.filter { it.district.contains(f.district, ignoreCase = true) }
        if (f.minRating > 0)         result = result.filter { it.averageRating >= f.minRating }
        result = when (f.sortBy) {
            SortOption.RATING     -> result.sortedByDescending { it.averageRating }
            SortOption.EXPERIENCE -> result.sortedByDescending { it.yearsExperience }
            SortOption.JOBS       -> result.sortedByDescending { it.completedJobs }
            SortOption.NAME       -> result.sortedBy { it.name }
        }
        return result
    }
}
