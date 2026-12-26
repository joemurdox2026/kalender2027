package com.joemurdox2026.kalender2027.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joemurdox2026.kalender2027.data.repository.CurrencyRepository
import com.joemurdox2026.kalender2027.data.repository.HolidayRepository
import com.joemurdox2026.kalender2027.data.repository.JakartaEventRepository
import com.joemurdox2026.kalender2027.data.repository.NoteRepository
import com.joemurdox2026.kalender2027.data.repository.TechSecurityRepository
import com.joemurdox2026.kalender2027.domain.model.CurrencyHistoryData
import com.joemurdox2026.kalender2027.domain.model.EventCategory
import com.joemurdox2026.kalender2027.domain.model.ExchangeRateInfo
import com.joemurdox2026.kalender2027.domain.model.Holiday
import com.joemurdox2026.kalender2027.domain.model.JakartaEvent
import com.joemurdox2026.kalender2027.domain.model.PolicyMetadata
import com.joemurdox2026.kalender2027.domain.model.PolicySyncResult
import com.joemurdox2026.kalender2027.domain.model.TechCategory
import com.joemurdox2026.kalender2027.domain.model.TechSecurityItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val isOfflineFallback: Boolean = false
)

data class DateSheetSelection(
    val date: String,
    val holiday: Holiday? = null
)

class MainViewModel(
    private val holidayRepository: HolidayRepository,
    private val noteRepository: NoteRepository,
    private val currencyRepository: CurrencyRepository,
    private val jakartaEventRepository: JakartaEventRepository,
    private val techSecurityRepository: TechSecurityRepository
) : ViewModel() {

    val holidays: StateFlow<List<Holiday>> = holidayRepository.holidaysFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notesByDate: StateFlow<Map<String, String>> = noteRepository.notesByDateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val policyMetadata: StateFlow<PolicyMetadata> = holidayRepository.policyMetadataFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            PolicyMetadata(
                version = "1.0.0",
                skbNumber = "SKB 3 Menteri No. 1205 Tahun 2026, No. 3 Tahun 2026, dan No. 2 Tahun 2026",
                updatedAt = "2026-09-15",
                source = "Kementerian Sekretariat Negara RI"
            )
        )

    val cachedExchangeRate: StateFlow<ExchangeRateInfo?> = currencyRepository.cachedRateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _selectedMonth = MutableStateFlow(1)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _selectedDateForSheet = MutableStateFlow<DateSheetSelection?>(null)
    val selectedDateForSheet: StateFlow<DateSheetSelection?> = _selectedDateForSheet.asStateFlow()

    private val _isSyncingPolicy = MutableStateFlow(false)
    val isSyncingPolicy: StateFlow<Boolean> = _isSyncingPolicy.asStateFlow()

    private val _policySyncMessage = MutableStateFlow<String?>(null)
    val policySyncMessage: StateFlow<String?> = _policySyncMessage.asStateFlow()

    private val _isRefreshingRate = MutableStateFlow(false)
    val isRefreshingRate: StateFlow<Boolean> = _isRefreshingRate.asStateFlow()

    private val _currencyHistory = MutableStateFlow<CurrencyHistoryData?>(null)
    val currencyHistory: StateFlow<CurrencyHistoryData?> = _currencyHistory.asStateFlow()

    private val _isLoadingHistory = MutableStateFlow(false)
    val isLoadingHistory: StateFlow<Boolean> = _isLoadingHistory.asStateFlow()

    private val _jakartaEventsState = MutableStateFlow(FeedUiState<JakartaEvent>())
    val jakartaEventsState: StateFlow<FeedUiState<JakartaEvent>> = _jakartaEventsState.asStateFlow()

    private val _jakartaFilter = MutableStateFlow(EventCategory.SEMUA)
    val jakartaFilter: StateFlow<EventCategory> = _jakartaFilter.asStateFlow()

    private val _techState = MutableStateFlow(FeedUiState<TechSecurityItem>())
    val techState: StateFlow<FeedUiState<TechSecurityItem>> = _techState.asStateFlow()

    private val _techFilter = MutableStateFlow(TechCategory.SEMUA)
    val techFilter: StateFlow<TechCategory> = _techFilter.asStateFlow()

    private var monthSyncJob: Job? = null

    init {
        viewModelScope.launch {
            holidayRepository.ensureSeededFromAssets()
        }
        refreshExchangeRate()
        syncAllForSelectedMonth(_selectedMonth.value)
    }

    fun selectMonth(month: Int) {
        val target = month.coerceIn(1, 12)
        if (target == _selectedMonth.value) return
        _selectedMonth.value = target
        syncAllForSelectedMonth(target)
    }

    fun previousMonth() {
        val target = if (_selectedMonth.value <= 1) 12 else _selectedMonth.value - 1
        selectMonth(target)
    }

    fun nextMonth() {
        val target = if (_selectedMonth.value >= 12) 1 else _selectedMonth.value + 1
        selectMonth(target)
    }

    private fun syncAllForSelectedMonth(month: Int) {
        monthSyncJob?.cancel()
        monthSyncJob = viewModelScope.launch {
            launch { refreshJakartaEvents(month) }
            launch { refreshTechSecurity(month) }
            launch { refreshCurrencyHistory(month) }
        }
    }

    fun openDateSheet(date: String, holiday: Holiday?) {
        _selectedDateForSheet.value = DateSheetSelection(date = date, holiday = holiday)
    }

    fun openHolidaySheet(holiday: Holiday) {
        _selectedDateForSheet.value = DateSheetSelection(date = holiday.date, holiday = holiday)
    }

    fun dismissDateSheet() {
        _selectedDateForSheet.value = null
    }

    fun saveManualNote(date: String, content: String) {
        viewModelScope.launch {
            noteRepository.saveNote(date, content)
        }
    }

    fun deleteManualNote(date: String) {
        viewModelScope.launch {
            noteRepository.deleteNote(date)
        }
    }

    fun checkSkbPolicyUpdate() {
        if (_isSyncingPolicy.value) return
        viewModelScope.launch {
            _isSyncingPolicy.value = true
            val message = when (val result = holidayRepository.checkPolicyUpdate()) {
                is PolicySyncResult.Updated ->
                    "Kebijakan Diperbarui! ${result.skbNumber} (v${result.version}, ${result.count} tanggal)."
                is PolicySyncResult.UpToDate ->
                    "Data sudah mutakhir sesuai ${result.skbNumber} (v${result.version})."
                is PolicySyncResult.FallbackLocal ->
                    result.reason
            }
            _policySyncMessage.value = message
            _isSyncingPolicy.value = false
        }
    }

    fun refreshExchangeRate() {
        if (_isRefreshingRate.value) return
        viewModelScope.launch {
            _isRefreshingRate.value = true
            currencyRepository.refreshUsdToIdr()
            _isRefreshingRate.value = false
        }
        refreshCurrencyHistory(_selectedMonth.value)
    }

    private fun refreshCurrencyHistory(month: Int) {
        viewModelScope.launch {
            _isLoadingHistory.value = true
            _currencyHistory.value = currencyRepository.fetchMonthlyHistory(month)
            _isLoadingHistory.value = false
        }
    }

    fun setJakartaFilter(category: EventCategory) {
        _jakartaFilter.value = category
    }

    fun refreshJakartaEvents(month: Int = _selectedMonth.value) {
        viewModelScope.launch {
            _jakartaEventsState.update { it.copy(isLoading = true) }
            val (items, isFallback) = jakartaEventRepository.fetchJakartaEvents(month)
            _jakartaEventsState.value = FeedUiState(
                items = items,
                isLoading = false,
                isOfflineFallback = isFallback
            )
        }
    }

    fun setTechFilter(category: TechCategory) {
        _techFilter.value = category
    }

    fun refreshTechSecurity(month: Int = _selectedMonth.value) {
        viewModelScope.launch {
            _techState.update { it.copy(isLoading = true) }
            val (items, isFallback) = techSecurityRepository.fetchTechSecurityFeed(month)
            _techState.value = FeedUiState(
                items = items,
                isLoading = false,
                isOfflineFallback = isFallback
            )
        }
    }

    class Factory(
        private val holidayRepository: HolidayRepository,
        private val noteRepository: NoteRepository,
        private val currencyRepository: CurrencyRepository,
        private val jakartaEventRepository: JakartaEventRepository,
        private val techSecurityRepository: TechSecurityRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                holidayRepository = holidayRepository,
                noteRepository = noteRepository,
                currencyRepository = currencyRepository,
                jakartaEventRepository = jakartaEventRepository,
                techSecurityRepository = techSecurityRepository
            ) as T
        }
    }
}
