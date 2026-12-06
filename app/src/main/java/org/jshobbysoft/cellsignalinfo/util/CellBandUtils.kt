package org.jshobbysoft.cellsignalinfo.util

/**
 * Ported band tables and frequency conversion helpers based on 3GPP standards
 * and android-network-survey.
 */
object CellBandUtils {

    // Downlink EARFCN ranges for LTE bands {Band, MinEARFCN, MaxEARFCN}
    private val DOWNLINK_LTE_BANDS = arrayOf(
        intArrayOf(1, 0, 599),
        intArrayOf(2, 600, 1199),
        intArrayOf(3, 1200, 1949),
        intArrayOf(4, 1950, 2399),
        intArrayOf(5, 2400, 2649),
        intArrayOf(6, 2650, 2749),
        intArrayOf(7, 2750, 3449),
        intArrayOf(8, 3450, 3799),
        intArrayOf(9, 3800, 4149),
        intArrayOf(10, 4150, 4749),
        intArrayOf(11, 4750, 4949),
        intArrayOf(12, 5010, 5179),
        intArrayOf(13, 5180, 5279),
        intArrayOf(14, 5280, 5379),
        intArrayOf(17, 5730, 5849),
        intArrayOf(18, 5850, 5999),
        intArrayOf(19, 6000, 6149),
        intArrayOf(20, 6150, 6449),
        intArrayOf(21, 6450, 6599),
        intArrayOf(22, 6600, 7399),
        intArrayOf(23, 7500, 7699),
        intArrayOf(24, 7700, 8039),
        intArrayOf(25, 8040, 8689),
        intArrayOf(26, 8690, 9039),
        intArrayOf(27, 9040, 9209),
        intArrayOf(28, 9210, 9659),
        intArrayOf(29, 9660, 9769),
        intArrayOf(30, 9770, 9869),
        intArrayOf(31, 9870, 9919),
        intArrayOf(32, 9920, 10359),
        intArrayOf(33, 36000, 36199),
        intArrayOf(34, 36200, 36349),
        intArrayOf(35, 36350, 36949),
        intArrayOf(36, 36950, 37549),
        intArrayOf(37, 37550, 37749),
        intArrayOf(38, 37750, 38249),
        intArrayOf(39, 38250, 38649),
        intArrayOf(40, 38650, 39649),
        intArrayOf(41, 39650, 41589),
        intArrayOf(42, 41590, 43589),
        intArrayOf(43, 43590, 45589),
        intArrayOf(44, 45590, 46589),
        intArrayOf(45, 46590, 46789),
        intArrayOf(46, 46790, 54539),
        intArrayOf(47, 54540, 55239),
        intArrayOf(48, 55240, 56739),
        intArrayOf(49, 56740, 58239),
        intArrayOf(50, 58240, 59089),
        intArrayOf(51, 59090, 59139),
        intArrayOf(52, 59140, 60139),
        intArrayOf(53, 60140, 60254),
        intArrayOf(54, 60255, 60304),
        intArrayOf(65, 65536, 66435),
        intArrayOf(66, 66436, 67335),
        intArrayOf(67, 67336, 67535),
        intArrayOf(68, 67536, 67835),
        intArrayOf(69, 67836, 68335),
        intArrayOf(70, 68336, 68585),
        intArrayOf(71, 68586, 68935),
        intArrayOf(72, 68936, 68985),
        intArrayOf(73, 68986, 69035),
        intArrayOf(74, 69036, 69465),
        intArrayOf(75, 69466, 70315),
        intArrayOf(76, 70316, 70365),
        intArrayOf(85, 70366, 70545),
        intArrayOf(87, 70546, 70595),
        intArrayOf(88, 70596, 70645),
        intArrayOf(103, 70646, 70655),
        intArrayOf(106, 70656, 70705),
        intArrayOf(111, 73386, 73485)
    )

    // Common 5G NR Downlink NARFCN ranges {Band, MinNARFCN, MaxNARFCN}
    private val DOWNLINK_NR_BANDS = arrayOf(
        intArrayOf(1, 422000, 434000),
        intArrayOf(2, 386000, 398000),
        intArrayOf(3, 361000, 376000),
        intArrayOf(5, 173800, 178800),
        intArrayOf(7, 524000, 538000),
        intArrayOf(8, 185000, 192000),
        intArrayOf(12, 145800, 149200),
        intArrayOf(14, 151600, 153600),
        intArrayOf(20, 158200, 164200),
        intArrayOf(25, 386000, 398000),
        intArrayOf(28, 151600, 160600),
        intArrayOf(38, 514000, 524000),
        intArrayOf(40, 460000, 480000),
        intArrayOf(41, 499200, 537999),
        intArrayOf(48, 710000, 740000),
        intArrayOf(66, 422000, 440000),
        intArrayOf(71, 123400, 130400),
        intArrayOf(77, 620000, 680000),
        intArrayOf(78, 620000, 653333),
        intArrayOf(79, 693334, 733333),
        intArrayOf(257, 2054166, 2104165),
        intArrayOf(258, 2016667, 2054165),
        intArrayOf(260, 2229166, 2279165),
        intArrayOf(261, 2070833, 2084999)
    )

    fun earfcnToBand(earfcn: Int): Int {
        if (earfcn < 0) return -1
        for (row in DOWNLINK_LTE_BANDS) {
            if (earfcn >= row[1] && earfcn <= row[2]) {
                return row[0]
            }
        }
        return -1
    }

    fun narfcnToBand(narfcn: Int): Int {
        if (narfcn < 0) return -1
        for (row in DOWNLINK_NR_BANDS) {
            if (narfcn >= row[1] && narfcn <= row[2]) {
                return row[0]
            }
        }
        return -1
    }

    fun getLteBandName(bandNumber: Int): String? {
        return when (bandNumber) {
            1 -> "2100 MHz"
            2 -> "1900 PCS"
            3 -> "1800+"
            4 -> "AWS-1"
            5 -> "850"
            7 -> "2600"
            8 -> "900 GSM"
            12 -> "700 a"
            13 -> "700 c"
            14 -> "700 PS"
            17 -> "700 b"
            20 -> "800 DD"
            25 -> "1900+"
            26 -> "850+"
            28 -> "700 APT"
            30 -> "2300 WCS"
            38 -> "2600 TDD"
            40 -> "2300 TDD"
            41 -> "2500 TDD"
            48 -> "3550 CBRS"
            66 -> "AWS"
            71 -> "600"
            else -> null
        }
    }

    fun getNrBandName(bandNumber: Int): String? {
        return when (bandNumber) {
            1 -> "2100 MHz"
            2 -> "1900 PCS"
            3 -> "1800 MHz"
            5 -> "850 MHz"
            7 -> "2600 MHz"
            8 -> "900 MHz"
            12 -> "700 MHz"
            14 -> "700 PS"
            20 -> "800 MHz"
            25 -> "1900 PCS"
            28 -> "700 APT"
            41 -> "2.5 GHz"
            48 -> "CBRS"
            66 -> "AWS"
            71 -> "600 MHz"
            77 -> "C-Band"
            78 -> "3.5 GHz"
            79 -> "4.7 GHz"
            257 -> "28 GHz mmWave"
            258 -> "26 GHz mmWave"
            260 -> "39 GHz mmWave"
            261 -> "28 GHz mmWave"
            else -> null
        }
    }

    fun narfcnToFrequencyMhz(narfcn: Int): Double {
        if (narfcn < 0) return -1.0
        return when {
            narfcn <= 599999 -> narfcn * 0.005
            narfcn <= 2016666 -> 3000.0 + (narfcn - 600000) * 0.015
            narfcn <= 3279165 -> 24250.08 + (narfcn - 2016667) * 0.060
            else -> -1.0
        }
    }

    fun earfcnToFrequencyMhz(earfcn: Int): Double {
        if (earfcn < 0) return -1.0
        val band = earfcnToBand(earfcn)
        if (band == -1) return -1.0

        // Approximate DL center frequency calculation for main bands
        return when (band) {
            1 -> 2110.0 + (earfcn - 0) * 0.1
            2 -> 1930.0 + (earfcn - 600) * 0.1
            3 -> 1805.0 + (earfcn - 1200) * 0.1
            4 -> 2110.0 + (earfcn - 1950) * 0.1
            5 -> 869.0 + (earfcn - 2400) * 0.1
            7 -> 2620.0 + (earfcn - 2750) * 0.1
            8 -> 925.0 + (earfcn - 3450) * 0.1
            12 -> 729.0 + (earfcn - 5010) * 0.1
            13 -> 746.0 + (earfcn - 5180) * 0.1
            14 -> 758.0 + (earfcn - 5280) * 0.1
            25 -> 1930.0 + (earfcn - 8040) * 0.1
            41 -> 2496.0 + (earfcn - 39650) * 0.1
            48 -> 3550.0 + (earfcn - 55240) * 0.1
            66 -> 2110.0 + (earfcn - 66436) * 0.1
            71 -> 617.0 + (earfcn - 68586) * 0.1
            else -> 1000.0 + earfcn * 0.1
        }
    }

    fun formatLteBandDisplay(earfcn: Int): String {
        val band = earfcnToBand(earfcn)
        if (band == -1) return "EARFCN $earfcn"
        val name = getLteBandName(band)
        return if (name != null) "B$band ($name)" else "B$band"
    }

    fun formatNrBandDisplay(narfcn: Int): String {
        val band = narfcnToBand(narfcn)
        if (band == -1) return "NARFCN $narfcn"
        val name = getNrBandName(band)
        return if (name != null) "n$band ($name)" else "n$band"
    }
}
