package com.liquidglass.controlcenter.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.controlcenter.data.NotificationGroupCategory
import com.liquidglass.controlcenter.system.LiveNotificationItem
import com.liquidglass.controlcenter.system.NotificationRepository
import com.liquidglass.controlcenter.ui.components.GlassCard
import com.liquidglass.controlcenter.ui.components.GlassPermissionCard
import com.liquidglass.controlcenter.ui.theme.LocalGlassTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationCenterScreen(
    hasAccess: Boolean,
    notifications: List<LiveNotificationItem>,
    onRequestAccess: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val scroll = rememberScrollState()
    val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!hasAccess) {
            GlassPermissionCard(
                title = "Notification Access Required",
                reason = "Enable Liquid Glass Notification Center to view, group, and dismiss real notifications locally. Nothing is ever sent off-device.",
                granted = false,
                onGrantClick = onRequestAccess
            )
        } else if (notifications.isEmpty()) {
            GlassCard(cornerRadius = 24.dp, contentPadding = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "All caught up",
                        color = tokens.primaryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Active notifications will appear here grouped by Conversations, Social, Media, Productivity, and System.",
                        color = tokens.secondaryText,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            val grouped = notifications.groupBy { it.groupCategory }
            NotificationGroupCategory.entries.forEach { cat ->
                val items = grouped[cat].orEmpty()
                if (items.isEmpty()) return@forEach

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${cat.label} (${items.size})",
                        color = tokens.primaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (items.any { it.clearable }) {
                        Text(
                            text = "Clear group",
                            color = tokens.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable {
                                NotificationRepository.dismissCategory(cat)
                            }
                        )
                    }
                }

                items.forEach { item ->
                    GlassCard(cornerRadius = 22.dp, contentPadding = 12.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.appName,
                                    color = tokens.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = timeFmt.format(Date(item.timestamp)),
                                    color = tokens.secondaryText,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = item.title,
                                color = tokens.primaryText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.text.isNotBlank()) {
                                Text(
                                    text = item.text,
                                    color = tokens.secondaryText,
                                    fontSize = 12.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                item.actionLabels.take(2).forEachIndexed { idx, label ->
                                    Text(
                                        text = label,
                                        color = tokens.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.clickable {
                                            NotificationRepository.triggerAction(item.key, idx)
                                        }
                                    )
                                }
                                if (item.clearable) {
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "Dismiss",
                                        color = tokens.secondaryText,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable {
                                            NotificationRepository.dismiss(item.key)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
    }
}
