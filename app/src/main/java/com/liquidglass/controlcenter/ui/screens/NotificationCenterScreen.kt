package com.liquidglass.controlcenter.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val tokens = LocalGlassTokens.current
    val scroll = rememberScrollState()
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    var replyingKey by remember { mutableStateOf<String?>(null) }
    var replyingActionIdx by remember { mutableStateOf(0) }
    var replyDraft by remember { mutableStateOf("") }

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
                reason = "Enable Liquid Glass Notification Center to view posters, icons, quick-reply, open apps directly, and dismiss notifications locally.",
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
                        text = "Active notifications will appear here with app icons, posters, inline quick replies, and tap-to-open.",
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
                    GlassCard(
                        cornerRadius = 22.dp,
                        contentPadding = 12.dp,
                        modifier = Modifier.clickable {
                            NotificationRepository.openNotification(context, item.key, item.packageName)
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Header row with App Icon + App Name + Timestamp
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.appIcon != null) {
                                    Image(
                                        bitmap = item.appIcon.asImageBitmap(),
                                        contentDescription = item.appName,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = item.appName,
                                    color = tokens.accent,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = timeFmt.format(Date(item.timestamp)),
                                    color = tokens.secondaryText,
                                    fontSize = 11.sp
                                )
                            }

                            // Body row with optional Large Icon / Album Art / Avatar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        color = tokens.primaryText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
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
                                }
                                if (item.largeIcon != null) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Image(
                                        bitmap = item.largeIcon.asImageBitmap(),
                                        contentDescription = "Notification image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                                    )
                                }
                            }

                            // Optional Big Picture / Poster banner
                            if (item.bigPicture != null) {
                                Image(
                                    bitmap = item.bigPicture.asImageBitmap(),
                                    contentDescription = "Poster",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }

                            // Inline Quick Reply input when active
                            if (replyingKey == item.key) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = replyDraft,
                                        onValueChange = { replyDraft = it },
                                        placeholder = {
                                            Text(
                                                "Type reply…",
                                                color = tokens.secondaryText
                                            )
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = tokens.primaryText,
                                            unfocusedTextColor = tokens.primaryText,
                                            focusedBorderColor = tokens.accent,
                                            unfocusedBorderColor = tokens.glassBorderTop.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (replyDraft.isNotBlank()) {
                                                NotificationRepository.sendQuickReply(
                                                    context,
                                                    item.key,
                                                    replyingActionIdx,
                                                    replyDraft.trim()
                                                )
                                                replyDraft = ""
                                                replyingKey = null
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Send,
                                            contentDescription = "Send reply",
                                            tint = tokens.accent
                                        )
                                    }
                                }
                            }

                            // Actions row
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                            ) {
                                item.actions.take(3).forEach { act ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(tokens.accent.copy(alpha = 0.18f))
                                            .clickable {
                                                if (act.hasRemoteInput) {
                                                    replyingKey = item.key
                                                    replyingActionIdx = act.index
                                                    replyDraft = ""
                                                } else {
                                                    NotificationRepository.triggerAction(item.key, act.index)
                                                }
                                            }
                                            .padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = act.label,
                                            color = tokens.accent,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "Open",
                                    color = tokens.primaryText,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.clickable {
                                        NotificationRepository.openNotification(context, item.key, item.packageName)
                                    }
                                )
                                if (item.clearable) {
                                    Text(
                                        text = "Dismiss",
                                        color = tokens.secondaryText,
                                        fontSize = 11.5.sp,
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
