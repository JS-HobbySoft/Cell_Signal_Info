package org.jshobbysoft.cellsignalinfo.data

import android.content.Context
import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.regex.Pattern

/**
 * Parser for the mcc-mnc.html Wikipedia dump saved in assets.
 * Maps (MCC, MNC) combinations to Network Provider names (Brand or Operator).
 */
object MccMncParser {

    private const val TAG = "MccMncParser"
    private val mccMncMap = mutableMapOf<String, String>()
    private var isLoaded = false

    // Fallback dictionary for common carrier codes to ensure instantaneous match
    private val fallbackMap = mapOf(
        "310-260" to "T-Mobile US",
        "310-26" to "T-Mobile US",
        "310-280" to "AT&T Mobility",
        "310-410" to "AT&T Mobility",
        "311-480" to "Verizon Wireless",
        "310-120" to "Sprint",
        "302-720" to "Rogers Wireless",
        "302-220" to "Telus Mobility",
        "302-610" to "Bell Mobility",
        "302-490" to "Freedom Mobile",
        "234-10" to "O2 UK",
        "234-15" to "Vodafone UK",
        "234-20" to "Three UK",
        "234-30" to "EE UK",
        "262-01" to "Telekom Deutschland",
        "262-02" to "Vodafone Germany",
        "262-03" to "Telefónica O2 Germany"
    )

    fun loadIfNeeded(context: Context) {
        if (isLoaded) return

        try {
            context.assets.open("mcc-mnc.html").use { inputStream ->
                val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
                val rowPattern = Pattern.compile("<td>(\\d{3})</td>\\s*<td>(\\d{2,3})</td>|<td>(\\d{3})<td>(\\d{2,3})<td>", Pattern.CASE_INSENSITIVE)
                val htmlLinePattern = Pattern.compile("<td>(\\d{3})<td>(\\d{2,3})<td>(.*)", Pattern.CASE_INSENSITIVE)

                reader.forEachLine { line ->
                    if (line.contains("<td>")) {
                        val matcher = htmlLinePattern.matcher(line)
                        if (matcher.find()) {
                            val mcc = matcher.group(1)
                            val mnc = matcher.group(2)
                            val remainder = matcher.group(3) ?: ""

                            val name = extractOperatorName(remainder)
                            if (mcc != null && mnc != null && name.isNotBlank()) {
                                addMapping(mcc, mnc, name)
                            }
                        }
                    }
                }
            }
            Log.d(TAG, "Successfully loaded ${mccMncMap.size} MCC-MNC entries from assets/mcc-mnc.html")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse mcc-mnc.html from assets", e)
        }

        // Add fallbacks if missing
        for ((key, name) in fallbackMap) {
            if (!mccMncMap.containsKey(key)) {
                mccMncMap[key] = name
            }
        }
        isLoaded = true
    }

    private fun addMapping(mcc: String, mnc: String, name: String) {
        val mccInt = mcc.toIntOrNull() ?: return
        val mncInt = mnc.toIntOrNull() ?: return

        val keyStandard = "$mccInt-$mncInt"
        val keyFormatted = "$mcc-$mnc"
        val keyRaw = "$mcc$mnc"

        if (!mccMncMap.containsKey(keyStandard)) mccMncMap[keyStandard] = name
        if (!mccMncMap.containsKey(keyFormatted)) mccMncMap[keyFormatted] = name
        if (!mccMncMap.containsKey(keyRaw)) mccMncMap[keyRaw] = name

        // Also add trimmed 0s key if MNC has leading zero (e.g. 050 -> 50)
        val mncTrimmed = mnc.trimStart('0')
        if (mncTrimmed.isNotEmpty()) {
            val keyTrimmed = "$mcc-$mncTrimmed"
            if (!mccMncMap.containsKey(keyTrimmed)) mccMncMap[keyTrimmed] = name
        }
    }

    private fun extractOperatorName(htmlSnippet: String): String {
        // Split by <td> tags to get Brand (index 0) and Operator (index 1)
        val cells = htmlSnippet.split("<td>")
        for (cell in cells) {
            val clean = cleanHtml(cell)
            if (clean.isNotBlank() && !clean.contains("http", ignoreCase = true) && clean.length > 1) {
                return clean
            }
        }
        return ""
    }

    private fun cleanHtml(raw: String): String {
        var text = raw
        // Remove <tr> </tr> and tail tags
        val endTdIndex = text.indexOf("</td>")
        if (endTdIndex != -1) text = text.substring(0, endTdIndex)
        val endTrIndex = text.indexOf("</tr>")
        if (endTrIndex != -1) text = text.substring(0, endTrIndex)

        // Strip HTML tags e.g. <a ...>, <sup>...</sup>
        text = text.replaceAll("<sup[^>]*>.*?</sup>", "")
        text = text.replaceAll("<[^>]+>", "")
        text = text.replace("&amp;", "&")
            .replace("&nbsp;", " ")
            .replace("&#39;", "'")
            .replace("&quot;", "\"")
            .trim()

        return text
    }

    private fun String.replaceAll(regex: String, replacement: String): String {
        return this.replace(Regex(regex), replacement)
    }

    fun lookup(mccStr: String?, mncStr: String?): String? {
        if (mccStr.isNull_or_blank() || mncStr.isNull_or_blank()) return null
        val mcc = mccStr ?: return null
        val mnc = mncStr ?: return null

        val mccInt = mcc.toIntOrNull() ?: return null
        val mncInt = mnc.toIntOrNull() ?: return null

        val keyStandard = "$mccInt-$mncInt"
        val keyFormatted = "$mcc-$mnc"
        val keyRaw = "$mcc$mnc"
        val keyTrimmed = "$mcc-${mnc.trimStart('0')}"

        return mccMncMap[keyStandard]
            ?: mccMncMap[keyFormatted]
            ?: mccMncMap[keyTrimmed]
            ?: mccMncMap[keyRaw]
            ?: fallbackMap[keyStandard]
            ?: fallbackMap[keyFormatted]
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this == null || this.isBlank() || this == "null" || this == "2147483647"
    }
}
