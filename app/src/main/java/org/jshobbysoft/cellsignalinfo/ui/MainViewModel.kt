package org.jshobbysoft.cellsignalinfo.ui

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jshobbysoft.cellsignalinfo.data.CellScanner
import org.jshobbysoft.cellsignalinfo.model.CellTowerInfo
import org.jshobbysoft.cellsignalinfo.model.CellTowerSortOption
import org.jshobbysoft.cellsignalinfo.model.SortFeature
import org.jshobbysoft.cellsignalinfo.model.SortOrder
import org.jshobbysoft.cellsignalinfo.model.ViewMode
import org.jshobbysoft.cellsignalinfo.service.CellScanForegroundService
import org.jshobbysoft.cellsignalinfo.service.CellScanRepository

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val cellScanner = CellScanner(application)

    private val _isScanning = MutableStateFlow(true)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.COMPRESSED)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    private val _sortOption = MutableStateFlow(CellTowerSortOption(feature = SortFeature.RSRP, order = SortOrder.DESCENDING))
    val sortOption: StateFlow<CellTowerSortOption> = _sortOption.asStateFlow()

    private val _cellTowers = MutableStateFlow<List<CellTowerInfo>>(emptyList())
    val cellTowers: StateFlow<List<CellTowerInfo>> = _cellTowers.asStateFlow()

    private val _showLteTermsDialog = MutableStateFlow(false)
    val showLteTermsDialog: StateFlow<Boolean> = _showLteTermsDialog.asStateFlow()

    private var scanJob: Job? = null

    init {
        // Only start foreground service if permissions are already granted at startup
        if (cellScanner.hasPermissions()) {
            startForegroundService()
        }
        startScanningLoop()
        observeBackgroundTowers()
    }

    private fun startForegroundService() {
        if (!cellScanner.hasPermissions()) return
        val intent = Intent(getApplication(), CellScanForegroundService::class.java).apply {
            action = CellScanForegroundService.ACTION_START
        }
        try {
            ContextCompat.startForegroundService(getApplication(), intent)
        } catch (_: Exception) {}
    }

    private fun stopForegroundService() {
        val intent = Intent(getApplication(), CellScanForegroundService::class.java).apply {
            action = CellScanForegroundService.ACTION_STOP
        }
        try {
            getApplication<Application>().stopService(intent)
        } catch (_: Exception) {}
    }

    fun toggleScanning() {
        val newState = !_isScanning.value
        _isScanning.value = newState
        if (newState) {
            startForegroundService()
            startScanningLoop()
        } else {
            stopForegroundService()
            scanJob?.cancel()
            scanJob = null
        }
    }

    fun toggleViewMode() {
        _viewMode.value = if (_viewMode.value == ViewMode.COMPRESSED) ViewMode.EXPANDED else ViewMode.COMPRESSED
    }

    fun setViewMode(mode: ViewMode) {
        _viewMode.value = mode
    }

    fun updateSortFeature(feature: SortFeature) {
        _sortOption.value = _sortOption.value.copy(feature = feature)
        refreshSortedList()
    }

    fun toggleSortOrder() {
        val newOrder = if (_sortOption.value.order == SortOrder.ASCENDING) SortOrder.DESCENDING else SortOrder.ASCENDING
        _sortOption.value = _sortOption.value.copy(order = newOrder)
        refreshSortedList()
    }

    fun setShowLteTermsDialog(show: Boolean) {
        _showLteTermsDialog.value = show
    }

    fun exportCsv(context: android.content.Context) {
        org.jshobbysoft.cellsignalinfo.util.CsvExporter.saveCellTowersAsCsv(context, _cellTowers.value)
    }

    private fun startScanningLoop() {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            while (isActive && _isScanning.value) {
                performScan()
                delay(2000L)
            }
        }
    }

    private fun observeBackgroundTowers() {
        viewModelScope.launch {
            CellScanRepository.backgroundTowers.collect { towers ->
                if (towers.isNotEmpty() && !_isScanning.value) {
                    _cellTowers.value = _sortOption.value.sort(towers)
                }
            }
        }
    }

    private fun performScan() {
        val rawTowers = cellScanner.scanCells()
        _cellTowers.value = _sortOption.value.sort(rawTowers)
    }

    private fun refreshSortedList() {
        _cellTowers.value = _sortOption.value.sort(_cellTowers.value)
    }

    override fun onCleared() {
        super.onCleared()
        stopForegroundService()
    }
}
