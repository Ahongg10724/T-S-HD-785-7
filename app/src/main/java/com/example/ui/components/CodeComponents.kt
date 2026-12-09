package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TroubleshootingCodeEntity
import com.example.data.model.SeverityLevel
import com.example.data.model.SystemCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SeverityCaution
import com.example.ui.theme.SeverityCautionBgDark
import com.example.ui.theme.SeverityCautionBgLight
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityCriticalBgDark
import com.example.ui.theme.SeverityCriticalBgLight
import com.example.ui.theme.SeverityInfo
import com.example.ui.theme.SeverityInfoBgDark
import com.example.ui.theme.SeverityInfoBgLight
import com.example.ui.theme.SeverityWarning
import com.example.ui.theme.SeverityWarningBgDark
import com.example.ui.theme.SeverityWarningBgLight

data class SeverityVisuals(
    val accentColor: Color,
    val containerColor: Color,
    val icon: ImageVector
)

@Composable
fun rememberSeverityVisuals(
    severity: SeverityLevel,
    isDark: Boolean = isSystemInDarkTheme()
): SeverityVisuals {
    return when (severity) {
        SeverityLevel.CRITICAL -> SeverityVisuals(
            accentColor = SeverityCritical,
            containerColor = if (isDark) SeverityCriticalBgDark else SeverityCriticalBgLight,
            icon = Icons.Filled.Error
        )
        SeverityLevel.WARNING -> SeverityVisuals(
            accentColor = SeverityWarning,
            containerColor = if (isDark) SeverityWarningBgDark else SeverityWarningBgLight,
            icon = Icons.Filled.Warning
        )
        SeverityLevel.CAUTION -> SeverityVisuals(
            accentColor = SeverityCaution,
            containerColor = if (isDark) SeverityCautionBgDark else SeverityCautionBgLight,
            icon = Icons.Filled.Warning
        )
        SeverityLevel.INFO -> SeverityVisuals(
            accentColor = SeverityInfo,
            containerColor = if (isDark) SeverityInfoBgDark else SeverityInfoBgLight,
            icon = Icons.Filled.Info
        )
    }
}

@Composable
fun SeverityBadge(
    severity: SeverityLevel,
    actionCode: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val visuals = rememberSeverityVisuals(severity = severity, isDark = isDark)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = visuals.containerColor,
        border = BorderStroke(1.dp, visuals.accentColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = visuals.icon,
                contentDescription = null,
                tint = visuals.accentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "${severity.label} • $actionCode",
                style = MaterialTheme.typography.labelSmall,
                color = visuals.accentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CodeResultCard(
    codeItem: TroubleshootingCodeEntity,
    isDark: Boolean,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onBookmarkToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val severity = SeverityLevel.fromDbKey(codeItem.severity)
    val category = SystemCategory.fromDbKey(codeItem.systemCategory)
    val visuals = rememberSeverityVisuals(severity = severity, isDark = isDark)

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("code_card_${codeItem.code}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left severity stripe
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(visuals.accentColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Monospace Error Code Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = codeItem.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        SeverityBadge(
                            severity = severity,
                            actionCode = codeItem.actionCode,
                            isDark = isDark
                        )
                    }

                    IconButton(
                        onClick = onBookmarkToggle,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bookmark_btn_${codeItem.code}")
                    ) {
                        Icon(
                            imageVector = if (codeItem.isBookmarked) {
                                Icons.Filled.Bookmark
                            } else {
                                Icons.Outlined.BookmarkBorder
                            },
                            contentDescription = stringResource(
                                if (codeItem.isBookmarked) R.string.bookmark_remove else R.string.bookmark_add
                            ),
                            tint = if (codeItem.isBookmarked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                Text(
                    text = codeItem.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = codeItem.titleId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = "${category.shortLabel.uppercase()} • ${codeItem.controllerName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    if (codeItem.techNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = "Has field notes",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "NOTE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyDiagnosticState(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAction,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("empty_state_action_button")
            ) {
                Text(actionLabel)
            }
        }
    }
}
