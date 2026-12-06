package org.jshobbysoft.cellsignalinfo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jshobbysoft.cellsignalinfo.model.CellTowerInfo
import org.jshobbysoft.cellsignalinfo.model.ViewMode

@Composable
fun CellTowerCard(
    tower: CellTowerInfo,
    viewMode: ViewMode,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (tower.isServing) 1.5.dp else 0.5.dp,
                color = if (tower.isServing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Card Top Header: Network Provider, Tech Badge & Serving Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Network Provider Name
                Text(
                    text = tower.networkProvider,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                // Serving Tag
                if (tower.isServing) {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "SERVING",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                // Technology Badge (5G NR / LTE)
                Box(
                    modifier = Modifier
                        .background(
                            if (tower.technology.contains("5G")) Color(0xFF00796B) else MaterialTheme.colorScheme.secondaryContainer,
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tower.technology,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (tower.technology.contains("5G")) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (viewMode == ViewMode.COMPRESSED) {
                // COMPRESSED VIEW
                // Features: network provider, band, ss-rsrp, ss-rsrq, ss-snr
                CompressedTowerContent(tower)
            } else {
                // EXPANDED VIEW
                // Features: network provider, mcc-mnc, tac, cid, pci, narfcn/earfcn, band, frequency, ta, ss-rsrp, ss-rsrq, ss-snr, date and time last seen, plus 2-min graph
                ExpandedTowerContent(tower)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompressedTowerContent(tower: CellTowerInfo) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetricItem(label = "Band", value = tower.band)
        MetricItem(label = "SS-RSRP", value = tower.rsrpDisplay)
        MetricItem(label = "SS-RSRQ", value = tower.rsrqDisplay)
        MetricItem(label = "SS-SNR", value = tower.snrDisplay)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandedTowerContent(tower: CellTowerInfo) {
    Column(modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricItem(label = "MCC-MNC", value = tower.mccMnc)
            MetricItem(label = "TAC", value = tower.tacDisplay)
            MetricItem(label = "CID", value = tower.cidDisplay)
            MetricItem(label = "PCI", value = tower.pciDisplay)
            MetricItem(label = tower.channelType, value = tower.channelDisplay)
            MetricItem(label = "Band", value = tower.band)
            MetricItem(label = "Frequency", value = tower.frequencyMhz)
            MetricItem(label = "TA", value = tower.taDisplay)
            MetricItem(label = "SS-RSRP", value = tower.rsrpDisplay)
            MetricItem(label = "SS-RSRQ", value = tower.rsrqDisplay)
            MetricItem(label = "SS-SNR", value = tower.snrDisplay)
            MetricItem(label = "Last Seen", value = tower.lastSeenFormatted)
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(12.dp))

        // 2-Minute Signal History Graph
        CellSignalGraph(history = tower.signalHistory)
    }
}

@Composable
private fun MetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
