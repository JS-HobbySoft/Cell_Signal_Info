package org.jshobbysoft.cellsignalinfo.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

data class LteTermInfo(
    val term: String,
    val fullName: String,
    val description: String
)

val LTE_TERMS_LIST = listOf(
    LteTermInfo("MCC", "Mobile Country Code", "Unique country identifier for mobile networks."),
    LteTermInfo("MNC", "Mobile Network Code", "Unique network identifier within the country. Together the MCC and MNC represent a specific service provider (e.g. T-Mobile)."),
    LteTermInfo("TAC", "Tracking Area Code", "Identifier for a group of cell towers that is used for paging."),
    LteTermInfo("CID", "Cell Identity", "Identifier for a specific cell tower. Together the MCC, MNC, and CID uniquely identifies a specific LTE cell panel from all others in the world."),
    LteTermInfo("eNB ID", "eNodeB Identifier", "The cell tower identifier, which will contain one or more cell panels. This is the first 20 bits of the CID."),
    LteTermInfo("Sector ID", "Sector Identifier", "Identifies a sector (aka panel) within a cell tower. This is the last 8 bits of the CID."),
    LteTermInfo("EARFCN", "E-UTRA Absolute Radio Frequency Channel Number", "Number representing LTE carrier frequency."),
    LteTermInfo("Band", "LTE Operating Band", "The band number representing the frequency range the EARFCN falls in."),
    LteTermInfo("PCI", "Physical Cell ID", "A physical layer cell identifier that helps a mobile device differentiate two cells during cell selection/reselection that are using the same frequency. Valid range 0-503. The numbers in parenthesis represent the Primary Sync Sequence (PSS) and Secondary Sync Sequence (SSS)."),
    LteTermInfo("Bandwidth", "Signal Bandwidth", "Width of the signal."),
    LteTermInfo("TA", "Timing Advance", "The timing offset a mobile device uses to keep its transmissions in sync with the tower. Represents RF distance from the tower, which can be loosely translated to physical distance. Larger numbers indicate the device is further away from the tower."),
    LteTermInfo("CQI", "Channel Quality Indicator", "Used by the UE to notify the serving cell (eNodeB) about the quality of the downlink channel. Valid range 0-15 with 15 being the best."),
    LteTermInfo("RSRP", "Reference Signal Received Power", "Power of the reference signal in dBm as received by the mobile device. Valid range -44 to -140."),
    LteTermInfo("RSRQ", "Reference Signal Received Quality", "Measures the quality of the received reference signal. Valid range -3 to -19.5 with -3 being the best."),
    LteTermInfo("SNR", "Signal to Noise Ratio", "The Reference Signal Signal-to-Noise Ratio measured in dB. Full Range: -20 dB to +30 dB, with 30 being the best. Common range is 5 to 15 ish.")
)

@Composable
fun LteTermsDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "LTE Terms Info",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LTE Terms Info",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable List of Terms
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .height(450.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    LTE_TERMS_LIST.forEach { item ->
                        TermItemRow(item)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Close Button
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Button(onClick = onDismiss) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun TermItemRow(info: LteTermInfo) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = info.term,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = info.fullName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = info.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
