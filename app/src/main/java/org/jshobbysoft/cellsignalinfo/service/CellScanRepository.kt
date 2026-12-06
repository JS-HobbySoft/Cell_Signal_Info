package org.jshobbysoft.cellsignalinfo.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jshobbysoft.cellsignalinfo.model.CellTowerInfo

object CellScanRepository {
    private val _backgroundTowers = MutableStateFlow<List<CellTowerInfo>>(emptyList())
    val backgroundTowers: StateFlow<List<CellTowerInfo>> = _backgroundTowers.asStateFlow()

    fun updateTowers(towers: List<CellTowerInfo>) {
        _backgroundTowers.value = towers
    }
}
