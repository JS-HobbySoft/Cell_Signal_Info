package org.jshobbysoft.cellsignalinfo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jshobbysoft.cellsignalinfo.model.SignalSample

/**
 * Custom Jetpack Compose graph plotting SS-RSRP, SS-RSRQ, and SS-SINR (SS-SNR)
 * over the last 2 minutes (120 seconds) with vertical axis numbers.
 */
@Composable
fun CellSignalGraph(
    history: List<SignalSample>,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val windowStart = now - 120_000L // 2 minutes ago

    val windowSamples = history.filter { it.timestampMs >= windowStart }
    val latestSample = windowSamples.lastOrNull()

    val rsrpColor = Color(0xFFE91E63) // Vibrant Pink/Red for RSRP
    val rsrqColor = Color(0xFF0288D1) // Vibrant Blue for RSRQ
    val snrColor = Color(0xFF388E3C)  // Vibrant Green for SNR

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header with title and active values legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Signal History (Last 2 Mins)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Legend indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(color = rsrpColor, label = "RSRP", value = latestSample?.rsrp?.let { "$it dBm" } ?: "N/A")
                Spacer(modifier = Modifier.width(12.dp))
                LegendChip(color = rsrqColor, label = "RSRQ", value = latestSample?.rsrq?.let { "$it dB" } ?: "N/A")
                Spacer(modifier = Modifier.width(12.dp))
                LegendChip(color = snrColor, label = "SNR", value = latestSample?.snr?.let { "$it dB" } ?: "N/A")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (windowSamples.size < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Collecting signal metrics (last 2 minutes)...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    val bottomPadding = 20f
                    val topPadding = 10f
                    val rightPadding = 55f // Space for Y-axis numeric labels
                    val chartWidth = width - rightPadding
                    val chartHeight = height - bottomPadding - topPadding

                    val textPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.DKGRAY
                        textSize = 22f
                        isAntiAlias = true
                    }

                    // Draw Horizontal Grid lines and Y-axis numeric labels (-50, -80, -110, -140 dBm)
                    val gridLines = 3
                    val minRsrp = -140f
                    val maxRsrp = -50f

                    for (i in 0..gridLines) {
                        val fraction = i / gridLines.toFloat()
                        val y = topPadding + chartHeight * fraction
                        val labelVal = (maxRsrp - fraction * (maxRsrp - minRsrp)).toInt()

                        drawLine(
                            color = Color.Gray.copy(alpha = 0.2f),
                            start = Offset(0f, y),
                            end = Offset(chartWidth, y),
                            strokeWidth = 1f
                        )

                        drawContext.canvas.nativeCanvas.drawText(
                            "$labelVal",
                            chartWidth + 6f,
                            y + 8f,
                            textPaint
                        )
                    }

                    // Map X coordinates based on timestamp relative to 120s window
                    fun getX(timestampMs: Long): Float {
                        val elapsed = (timestampMs - windowStart).coerceIn(0L, 120_000L)
                        return (elapsed / 120_000f) * chartWidth
                    }

                    // Normalization helpers for plotting
                    fun getRsrpY(valRsrp: Int): Float {
                        val norm = (valRsrp - minRsrp) / (maxRsrp - minRsrp)
                        val clamped = norm.coerceIn(0f, 1f)
                        return topPadding + (1f - clamped) * chartHeight
                    }

                    fun getRsrqY(valRsrq: Int): Float {
                        // RSRQ range -20 to 0 dB
                        val norm = (valRsrq - (-20f)) / (0f - (-20f))
                        val clamped = norm.coerceIn(0f, 1f)
                        return topPadding + (1f - clamped) * chartHeight
                    }

                    fun getSnrY(valSnr: Int): Float {
                        // SNR range -10 to +30 dB
                        val norm = (valSnr - (-10f)) / (30f - (-10f))
                        val clamped = norm.coerceIn(0f, 1f)
                        return topPadding + (1f - clamped) * chartHeight
                    }

                    val rsrpPath = Path()
                    val rsrqPath = Path()
                    val snrPath = Path()

                    var hasRsrp = false
                    var hasRsrq = false
                    var hasSnr = false

                    windowSamples.forEach { sample ->
                        val x = getX(sample.timestampMs)

                        sample.rsrp?.let { v ->
                            val y = getRsrpY(v)
                            if (!hasRsrp) {
                                rsrpPath.moveTo(x, y)
                                hasRsrp = true
                            } else {
                                rsrpPath.lineTo(x, y)
                            }
                        }

                        sample.rsrq?.let { v ->
                            val y = getRsrqY(v)
                            if (!hasRsrq) {
                                rsrqPath.moveTo(x, y)
                                hasRsrq = true
                            } else {
                                rsrqPath.lineTo(x, y)
                            }
                        }

                        sample.snr?.let { v ->
                            val y = getSnrY(v)
                            if (!hasSnr) {
                                snrPath.moveTo(x, y)
                                hasSnr = true
                            } else {
                                snrPath.lineTo(x, y)
                            }
                        }
                    }

                    // Draw Line Paths
                    if (hasRsrp) drawPath(rsrpPath, color = rsrpColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
                    if (hasRsrq) drawPath(rsrqPath, color = rsrqColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
                    if (hasSnr) drawPath(snrPath, color = snrColor, style = Stroke(width = 3f, cap = StrokeCap.Round))

                    // Draw last sample dots
                    latestSample?.let { s ->
                        val x = getX(s.timestampMs)
                        s.rsrp?.let { drawCircle(rsrpColor, radius = 5f, center = Offset(x, getRsrpY(it))) }
                        s.rsrq?.let { drawCircle(rsrqColor, radius = 5f, center = Offset(x, getRsrqY(it))) }
                        s.snr?.let { drawCircle(snrColor, radius = 5f, center = Offset(x, getSnrY(it))) }
                    }
                }

                // Time axis labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 55.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("-2m", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("-90s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("-60s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("-30s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("Now", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun LegendChip(
    color: Color,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
