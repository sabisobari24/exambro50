package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExamColors
import com.example.util.ConnectionType
import com.example.util.NetworkStatus

@Composable
fun SignalBarsMeter(
    signalBars: Int,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        modifier = modifier
    ) {
        val barHeights = listOf(5.dp, 8.dp, 12.dp, 16.dp)
        barHeights.forEachIndexed { index, targetHeight ->
            val isLit = index < signalBars
            val barColor by animateColorAsState(
                targetValue = if (isLit) activeColor else inactiveColor,
                animationSpec = tween(250),
                label = "signal_bar_color_$index"
            )
            val animatedHeight by animateDpAsState(
                targetValue = if (isLit) targetHeight else targetHeight * 0.85f,
                animationSpec = tween(250),
                label = "signal_bar_height_$index"
            )
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(animatedHeight)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun NetworkStatusCard(
    status: NetworkStatus,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExamColors.current
    val toneColor = when {
        !status.isConnected -> ext.dangerContent
        !status.isValidated || status.signalBars <= 1 -> ext.warningContent
        status.signalBars == 2 -> ext.accentPrimary
        else -> ext.successContent
    }
    val badgeBg = when {
        !status.isConnected -> ext.dangerContainer
        !status.isValidated || status.signalBars <= 1 -> ext.warningContainer
        status.signalBars == 2 -> MaterialTheme.colorScheme.primaryContainer
        else -> ext.successContainer
    }
    val connectionIcon = when (status.connectionType) {
        ConnectionType.WIFI -> Icons.Default.Wifi
        ConnectionType.CELLULAR -> Icons.Default.SignalCellularAlt
        ConnectionType.ETHERNET -> Icons.Default.Lan
        ConnectionType.OTHER -> Icons.Default.Wifi
        ConnectionType.OFFLINE -> Icons.Default.SignalWifiOff
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ext.cardContainer,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, toneColor.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onRefresh)
            .testTag("network_status_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeBg,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = connectionIcon,
                        contentDescription = "Status Jaringan ${status.typeLabel}",
                        tint = toneColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Sinyal ${status.typeLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = badgeBg
                    ) {
                        Text(
                            text = status.strengthLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = toneColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = status.detailText,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                SignalBarsMeter(
                    signalBars = status.signalBars,
                    activeColor = toneColor,
                    inactiveColor = ext.cardBorder
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Segarkan Sinyal",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun CompactSignalPill(
    status: NetworkStatus,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = LocalExamColors.current
    val toneColor = when {
        !status.isConnected -> ext.dangerContent
        !status.isValidated || status.signalBars <= 1 -> ext.warningContent
        status.signalBars == 2 -> ext.accentPrimary
        else -> ext.successContent
    }
    val pillBg = when {
        !status.isConnected -> ext.dangerContainer
        !status.isValidated || status.signalBars <= 1 -> ext.warningContainer
        else -> ext.subtleChipBg
    }

    Surface(
        shape = CircleShape,
        color = pillBg,
        modifier = modifier
            .height(36.dp)
            .testTag("compact_signal_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = if (compact) 10.dp else 10.dp)
        ) {
            if (!status.isConnected) {
                Icon(
                    imageVector = Icons.Default.SignalWifiOff,
                    contentDescription = "Tidak Ada Koneksi",
                    tint = toneColor,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                SignalBarsMeter(
                    signalBars = status.signalBars,
                    activeColor = toneColor,
                    inactiveColor = ext.cardBorder
                )
            }
            if (!compact) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (status.isConnected) status.typeLabel else "Offline",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
