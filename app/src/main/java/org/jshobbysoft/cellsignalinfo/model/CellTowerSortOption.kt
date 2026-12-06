package org.jshobbysoft.cellsignalinfo.model

enum class SortFeature(val label: String) {
    NETWORK_PROVIDER("Network Provider"),
    MCC_MNC("MCC-MNC"),
    TAC("TAC"),
    CID("CID"),
    PCI("PCI"),
    CHANNEL("EARFCN / NARFCN"),
    BAND("Band"),
    FREQUENCY("Frequency"),
    TA("Timing Advance"),
    RSRP("SS-RSRP"),
    RSRQ("SS-RSRQ"),
    SNR("SS-SNR"),
    LAST_SEEN("Last Seen")
}

enum class SortOrder(val label: String) {
    ASCENDING("Ascending (▲)"),
    DESCENDING("Descending (▼)")
}

data class CellTowerSortOption(
    val feature: SortFeature = SortFeature.RSRP,
    val order: SortOrder = SortOrder.DESCENDING
) {
    fun sort(towers: List<CellTowerInfo>): List<CellTowerInfo> {
        val comparator: Comparator<CellTowerInfo> = when (feature) {
            SortFeature.NETWORK_PROVIDER -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.networkProvider }
            SortFeature.MCC_MNC -> compareBy { it.mccMnc }
            SortFeature.TAC -> compareBy { it.tac ?: -1 }
            SortFeature.CID -> compareBy { it.cid ?: -1L }
            SortFeature.PCI -> compareBy { it.pci ?: -1 }
            SortFeature.CHANNEL -> compareBy { it.channelNumber ?: -1 }
            SortFeature.BAND -> compareBy { it.band }
            SortFeature.FREQUENCY -> compareBy { it.frequencyMhz }
            SortFeature.TA -> compareBy { it.ta ?: -1 }
            SortFeature.RSRP -> compareBy { it.rsrp ?: -999 }
            SortFeature.RSRQ -> compareBy { it.rsrq ?: -999 }
            SortFeature.SNR -> compareBy { it.snr ?: -999 }
            SortFeature.LAST_SEEN -> compareBy { it.lastSeenMs }
        }

        return if (order == SortOrder.ASCENDING) {
            towers.sortedWith(comparator)
        } else {
            towers.sortedWith(comparator.reversed())
        }
    }
}
