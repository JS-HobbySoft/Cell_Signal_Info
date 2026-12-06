package org.jshobbysoft.cellsignalinfo

import org.jshobbysoft.cellsignalinfo.model.CellTowerInfo
import org.jshobbysoft.cellsignalinfo.model.CellTowerSortOption
import org.jshobbysoft.cellsignalinfo.model.SortFeature
import org.jshobbysoft.cellsignalinfo.model.SortOrder
import org.jshobbysoft.cellsignalinfo.ui.dialogs.LTE_TERMS_LIST
import org.jshobbysoft.cellsignalinfo.util.CellBandUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CellSignalInfoUnitTest {

    @Test
    fun testLteBandConversion() {
        val band66 = CellBandUtils.earfcnToBand(66436)
        assertEquals(66, band66)

        val band12 = CellBandUtils.earfcnToBand(5010)
        assertEquals(12, band12)

        val display = CellBandUtils.formatLteBandDisplay(66436)
        assertTrue(display.contains("B66"))
    }

    @Test
    fun testNrBandAndFrequencyConversion() {
        val band77 = CellBandUtils.narfcnToBand(620000)
        assertEquals(77, band77)

        val freqMhz = CellBandUtils.narfcnToFrequencyMhz(620000)
        assertEquals(3300.0, freqMhz, 1.0)
    }

    @Test
    fun testCellTowerSorting() {
        val now = System.currentTimeMillis()
        val towerA = CellTowerInfo(
            id = "1",
            technology = "5G NR",
            networkProvider = "T-Mobile US",
            mcc = "310",
            mnc = "260",
            mccMnc = "310-260",
            tac = 100,
            cid = 1000L,
            pci = 10,
            channelNumber = 620000,
            channelType = "NARFCN",
            band = "n77",
            frequencyMhz = "3700 MHz",
            ta = 1,
            rsrp = -90,
            rsrq = -10,
            snr = 20,
            lastSeenMs = now
        )

        val towerB = CellTowerInfo(
            id = "2",
            technology = "LTE",
            networkProvider = "AT&T Mobility",
            mcc = "310",
            mnc = "410",
            mccMnc = "310-410",
            tac = 200,
            cid = 2000L,
            pci = 20,
            channelNumber = 5010,
            channelType = "EARFCN",
            band = "B12",
            frequencyMhz = "729 MHz",
            ta = 5,
            rsrp = -110,
            rsrq = -15,
            snr = 5,
            lastSeenMs = now - 5000L
        )

        val towers = listOf(towerB, towerA)

        // Sort by RSRP Descending -> towerA (-90) first, then towerB (-110)
        val sortedRsrpDesc = CellTowerSortOption(feature = SortFeature.RSRP, order = SortOrder.DESCENDING).sort(towers)
        assertEquals(towerA.id, sortedRsrpDesc[0].id)
        assertEquals(towerB.id, sortedRsrpDesc[1].id)

        // Sort by Provider Ascending -> AT&T first, then T-Mobile
        val sortedProviderAsc = CellTowerSortOption(feature = SortFeature.NETWORK_PROVIDER, order = SortOrder.ASCENDING).sort(towers)
        assertEquals(towerB.id, sortedProviderAsc[0].id)
        assertEquals(towerA.id, sortedProviderAsc[1].id)
    }

    @Test
    fun testLteTermsListContent() {
        assertTrue(LTE_TERMS_LIST.isNotEmpty())
        val termsMap = LTE_TERMS_LIST.associateBy { it.term }

        assertNotNull(termsMap["MCC"])
        assertNotNull(termsMap["MNC"])
        assertNotNull(termsMap["TAC"])
        assertNotNull(termsMap["CID"])
        assertNotNull(termsMap["eNB ID"])
        assertNotNull(termsMap["Sector ID"])
        assertNotNull(termsMap["EARFCN"])
        assertNotNull(termsMap["Band"])
        assertNotNull(termsMap["PCI"])
        assertNotNull(termsMap["TA"])
        assertNotNull(termsMap["RSRP"])
        assertNotNull(termsMap["RSRQ"])
        assertNotNull(termsMap["SNR"])
    }
}
