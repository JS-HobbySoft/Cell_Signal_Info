package org.jshobbysoft.cellsignalinfo.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import org.jshobbysoft.cellsignalinfo.model.CellTowerInfo
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    fun saveCellTowersAsCsv(context: Context, towers: List<CellTowerInfo>) {
        if (towers.isEmpty()) {
            Toast.makeText(context, "No cell towers to export", Toast.LENGTH_SHORT).show()
            return
        }

        val csvBuilder = StringBuilder()
        // Header
        csvBuilder.append("NetworkProvider,Technology,MCC-MNC,TAC,CID,PCI,ChannelType,ChannelNumber,Band,Frequency,TA,RSRP,RSRQ,SNR,IsServing,LastSeen\n")

        for (t in towers) {
            val line = listOf(
                escapeCsv(t.networkProvider),
                escapeCsv(t.technology),
                escapeCsv(t.mccMnc),
                t.tac?.toString() ?: "",
                t.cid?.toString() ?: "",
                t.pci?.toString() ?: "",
                escapeCsv(t.channelType),
                t.channelNumber?.toString() ?: "",
                escapeCsv(t.band),
                escapeCsv(t.frequencyMhz),
                t.ta?.toString() ?: "",
                t.rsrp?.toString() ?: "",
                t.rsrq?.toString() ?: "",
                t.snr?.toString() ?: "",
                t.isServing.toString(),
                escapeCsv(t.lastSeenFormatted)
            ).joinToString(",")
            csvBuilder.append(line).append("\n")
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "CellSignalInfo_$timestamp.csv"

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/CellSignalInfo")
                }
                val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        outputStream.write(csvBuilder.toString().toByteArray())
                    }
                    Toast.makeText(context, "Saved to Documents/CellSignalInfo/$fileName", Toast.LENGTH_LONG).show()
                } else {
                    saveToCacheOrFilesDir(context, fileName, csvBuilder.toString())
                }
            } else {
                val docsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                val appDir = File(docsDir, "CellSignalInfo")
                if (!appDir.exists()) appDir.mkdirs()
                val file = File(appDir, fileName)
                FileOutputStream(file).use { it.write(csvBuilder.toString().toByteArray()) }
                Toast.makeText(context, "Saved to ${file.absolutePath}", Toast.LENGTH_LONG).show()
            }
        } catch (_: Exception) {
            saveToCacheOrFilesDir(context, fileName, csvBuilder.toString())
        }
    }

    private fun saveToCacheOrFilesDir(context: Context, fileName: String, content: String) {
        try {
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            file.outputStream().use { it.write(content.toByteArray()) }
            Toast.makeText(context, "Saved to ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to save CSV: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }
}
