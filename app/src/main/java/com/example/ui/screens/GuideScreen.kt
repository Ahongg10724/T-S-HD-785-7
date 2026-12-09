package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SeverityLevel
import com.example.data.model.SystemCategory
import com.example.ui.components.rememberSeverityVisuals
import com.example.ui.theme.JetBrainsMonoFontFamily

private data class ActionLevelGuide(
    val code: String,
    val severity: SeverityLevel,
    val meaning: String,
    val action: String
)

private data class PrefixDecoderItem(
    val prefix: String,
    val controller: String,
    val category: SystemCategory,
    val examples: String
)

private val ACTION_GUIDE_ITEMS = listOf(
    ActionLevelGuide(
        code = "E04",
        severity = SeverityLevel.CRITICAL,
        meaning = "Critical Machine / Safety Failure",
        action = "Stop truck safely and SHUT OFF ENGINE IMMEDIATELY. Do not restart until repaired."
    ),
    ActionLevelGuide(
        code = "E03",
        severity = SeverityLevel.WARNING,
        meaning = "Serious Controller / Drivetrain / Fuel Fault",
        action = "Move truck safely out of haul lane, park, and inspect Failure History in Service Mode."
    ),
    ActionLevelGuide(
        code = "E02",
        severity = SeverityLevel.WARNING,
        meaning = "Overheat or Engine Overspeed Protection",
        action = "Stop hauling load; run engine at mid-idle (1200–1500 RPM) in Neutral to cool fluid."
    ),
    ActionLevelGuide(
        code = "E01",
        severity = SeverityLevel.CAUTION,
        meaning = "Minor Sensor / Maintenance Caution",
        action = "Continue operation carefully and inspect before next shift."
    )
)

private val PREFIX_DECODER_ITEMS = listOf(
    PrefixDecoderItem("CA*", "Engine Controller (SAA12V140E-3 ECM)", SystemCategory.ENGINE, "CA415, CA559, CA115, CA322"),
    PrefixDecoderItem("DW* / DF* / DH* / DX* / 15S*", "Transmission Controller (TM / ECMV)", SystemCategory.TRANSMISSION, "DW45KA, DH23KA, DF10KB, 15SALH"),
    PrefixDecoderItem("DK* / DB* / DGH* / DW7*", "Retarder, Brake & ARSC Controller", SystemCategory.BRAKE_RETARDER, "DK30KZ, DH40KA, DK10KA, DW7BKA"),
    PrefixDecoderItem("DD* / DWN*", "Hoist Body & Steering Hydraulic", SystemCategory.HYDRAULIC_HOIST, "DD15KA, DD18KA, DWN2KA"),
    PrefixDecoderItem("DAF* / DB2* / D19*", "Machine Monitor, CAN Bus, VHMS & PLM", SystemCategory.MONITOR_VHMS, "DAFRKR, DB20KT, D191KA")
)

private val SERVICE_MODE_STEPS = listOf(
    "Turn starting key switch to ON (engine off or running safely in Park).",
    "On the Machine Monitor panel, press and HOLD the Display Mode switch (□ / 4) while pressing the '>' and '<' selector switches together (or enter service password 6491 / 0000 depending on monitor version).",
    "Navigate menu using '<' and '>' to select '02 Abnormality Record (Electrical & Mechanical)' to read stored 6-digit failure codes and occurrence hour-meter.",
    "Use '01 Real-Time Monitoring' to check live Boost Pressure, Rail Pressure, Coolant Temp, Battery 24V, and Shift Lever bits."
)

@Composable
fun GuideScreen(
    isDark: Boolean,
    onQuickSearchPrefix: (String) -> Unit,
    onSelectSystemCategory: (SystemCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("guide_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "guide_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "HD785-7 Monitor & Service Guide",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Field quick-reference for cab Machine Monitor operation and fault prefix decoding",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Action Code Matrix
        item(key = "action_matrix_title") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Action Code Severity Matrix (E01 – E04)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        items(ACTION_GUIDE_ITEMS, key = { it.code }) { item ->
            val visuals = rememberSeverityVisuals(severity = item.severity, isDark = isDark)
            Card(
                onClick = { onQuickSearchPrefix(item.code) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guide_action_${item.code}"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = visuals.containerColor),
                border = BorderStroke(1.dp, visuals.accentColor.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(visuals.accentColor.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.code,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = visuals.accentColor
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = item.meaning,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.action,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "View ${item.code} details",
                        tint = visuals.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Service Mode Access Card
        item(key = "service_mode") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DisplaySettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Accessing Monitor Service Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    SERVICE_MODE_STEPS.forEachIndexed { idx, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Code Prefix Decoder
        item(key = "decoder_title") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Engineering,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Error Code Prefix Decoder (Tap to Filter)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        items(PREFIX_DECODER_ITEMS, key = { it.prefix }) { decoder ->
            Surface(
                onClick = { onSelectSystemCategory(decoder.category) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = decoder.prefix,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = decoder.controller,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Examples: ${decoder.examples}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Filter ${decoder.category.shortLabel}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        item(key = "guide_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
