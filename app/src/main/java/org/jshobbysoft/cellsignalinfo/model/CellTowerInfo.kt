package org.jshobbysoft.cellsignalinfo.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Historical signal sample recorded within the 2-minute rolling graph window.
 */
data class SignalSample(
    val timestampMs: Long,
    val rsrp: Int?, // dBm
    val rsrq: Int?, // dB
    val snr: Int?   // dB
)

/**
 * Model representing a scanned cell tower and its signal metrics over time.
 */
data class CellTowerInfo(
    val id: String,
    val technology: String,            // "5G NR", "LTE", "GSM", "UMTS"
    val networkProvider: String,       // Provider name from MCC-MNC lookup or TelephonyManager
    val mcc: String?,
    val mnc: String?,
    val mccMnc: String,                // e.g. "310-260"
    val tac: Int?,                     // Tracking Area Code
    val cid: Long?,                    // Cell Identity
    val pci: Int?,                     // Physical Cell ID
    val channelNumber: Int?,           // EARFCN or NARFCN
    val channelType: String,           // "EARFCN", "NARFCN", "ARFCN", "UARFCN"
    val band: String,                  // e.g. "B66 (AWS)", "n77 (C-Band)"
    val frequencyMhz: String,          // e.g. "2120.0 MHz", "3750.0 MHz"
    val ta: Int?,                      // Timing Advance
    val rsrp: Int?,                    // SS-RSRP or RSRP (dBm)
    val rsrq: Int?,                    // SS-RSRQ or RSRQ (dB)
    val snr: Int?,                     // SS-SNR or SS-SINR (dB)
    val lastSeenMs: Long,
    val isServing: Boolean = false,
    val signalHistory: List<SignalSample> = emptyList()
) {
    val lastSeenFormatted: String
        get() {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return sdf.format(Date(lastSeenMs))
        }

    val channelDisplay: String
        get() = if (channelNumber != null) "$channelType $channelNumber" else "N/A"

    val rsrpDisplay: String
        get() = if (rsrp != null && rsrp != Int.MAX_VALUE) "$rsrp dBm" else "N/A"

    val rsrqDisplay: String
        get() = if (rsrq != null && rsrq != Int.MAX_VALUE) "$rsrq dB" else "N/A"

    val snrDisplay: String
        get() = if (snr != null && snr != Int.MAX_VALUE) "$snr dB" else "N/A"

    val taDisplay: String
        get() = if (ta != null && ta != Int.MAX_VALUE) "$ta" else "N/A"

    val pciDisplay: String
        get() = if (pci != null && pci != Int.MAX_VALUE) "$pci" else "N/A"

    val tacDisplay: String
        get() = if (tac != null && tac != Int.MAX_VALUE) "$tac" else "N/A"

    val cidDisplay: String
        get() = if (cid != null && cid != Long.MAX_VALUE) "$cid" else "N/A"
}
