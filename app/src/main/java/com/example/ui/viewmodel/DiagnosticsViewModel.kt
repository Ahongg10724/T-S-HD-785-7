package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.TroubleshootingCodeEntity
import com.example.data.model.SeverityLevel
import com.example.data.model.SystemCategory
import com.example.data.repository.TroubleshootingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    data object Loading : SearchUiState
    data class Success(
        val codes: List<TroubleshootingCodeEntity>,
        val totalDatabaseCount: Int
    ) : SearchUiState
}

class DiagnosticsViewModel(
    private val repository: TroubleshootingRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<SystemCategory?>(null)
    val selectedCategory: StateFlow<SystemCategory?> = _selectedCategory.asStateFlow()

    private val _selectedSeverity = MutableStateFlow<SeverityLevel?>(null)
    val selectedSeverity: StateFlow<SeverityLevel?> = _selectedSeverity.asStateFlow()

    // null = follow system; true = dark workshop; false = daylight high-contrast
    private val _darkThemeOverride = MutableStateFlow<Boolean?>(true)
    val darkThemeOverride: StateFlow<Boolean?> = _darkThemeOverride.asStateFlow()

    private val _isSeeded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchUiState: StateFlow<SearchUiState> = combine(
        _isSeeded,
        _searchQuery,
        _selectedCategory,
        _selectedSeverity,
        repository.observeTotalCount()
    ) { seeded, query, category, severity, totalCount ->
        FilterParams(seeded, query, category, severity, totalCount)
    }.flatMapLatest { params ->
        repository.searchCodes(
            query = params.query,
            categoryDbKey = params.category?.dbKey,
            severityDbKey = params.severity?.dbKey
        ).combine(_isSeeded) { list, seeded ->
            if (!seeded && list.isEmpty()) {
                SearchUiState.Loading
            } else {
                SearchUiState.Success(
                    codes = list,
                    totalDatabaseCount = params.totalCount
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState.Loading
    )

    val bookmarkedCodes: StateFlow<List<TroubleshootingCodeEntity>> =
        repository.observeBookmarkedCodes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentCodes: StateFlow<List<TroubleshootingCodeEntity>> =
        repository.observeRecentlyViewedCodes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observeCodeById(id: Int): Flow<TroubleshootingCodeEntity?> =
        repository.observeCodeById(id)

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onPrefixQuickTap(prefix: String) {
        val current = _searchQuery.value.trim().uppercase()
        _searchQuery.value = if (current == prefix.uppercase()) "" else prefix
    }

    fun onSelectCategory(category: SystemCategory?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun onSelectSeverity(severity: SeverityLevel?) {
        _selectedSeverity.value = if (_selectedSeverity.value == severity) null else severity
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedSeverity.value = null
    }

    fun toggleTheme() {
        _darkThemeOverride.value = !(_darkThemeOverride.value ?: true)
    }

    fun toggleBookmark(id: Int, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.setBookmark(id, !currentlyBookmarked)
        }
    }

    fun saveTechNotes(id: Int, notes: String) {
        viewModelScope.launch {
            repository.saveTechNotes(id, notes.trim())
        }
    }

    fun markViewed(id: Int) {
        viewModelScope.launch {
            repository.markViewed(id)
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch {
            repository.clearRecentHistory()
        }
    }

    private data class FilterParams(
        val seeded: Boolean,
        val query: String,
        val category: SystemCategory?,
        val severity: SeverityLevel?,
        val totalCount: Int
    )
}

class DiagnosticsViewModelFactory(
    private val repository: TroubleshootingRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DiagnosticsViewModel::class.java)) {
            return DiagnosticsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
