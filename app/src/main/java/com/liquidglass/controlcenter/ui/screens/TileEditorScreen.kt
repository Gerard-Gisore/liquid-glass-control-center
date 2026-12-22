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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.controlcenter.data.ControlId
import com.liquidglass.controlcenter.data.LiquidGlassPreferences
import com.liquidglass.controlcenter.ui.components.GlassCard
import com.liquidglass.controlcenter.ui.theme.LocalGlassTokens

@Composable
fun TileEditorScreen(
    prefs: LiquidGlassPreferences,
    onToggleFavorite: (String) -> Unit,
    onResetLayout: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    var query by remember { mutableStateOf("") }
    val scroll = rememberScrollState()

    val filtered = remember(query) {
        if (query.isBlank()) ControlId.entries
        else ControlId.entries.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.category.label.contains(query, ignoreCase = true) ||
                it.tier.badge.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Smart Tile Manager",
                color = tokens.primaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Reset Default",
                color = tokens.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onResetLayout() }
            )
        }

        // High-contrast search field readable over any blurred photo
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = tokens.accent
                )
            },
            placeholder = {
                Text(
                    "Search controls, apps, XOS tiles…",
                    color = tokens.secondaryText
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = tokens.primaryText,
                unfocusedTextColor = tokens.primaryText,
                focusedContainerColor = tokens.inactiveTileFill,
                unfocusedContainerColor = tokens.inactiveTileFill,
                focusedBorderColor = tokens.accent,
                unfocusedBorderColor = tokens.glassBorderTop.copy(alpha = 0.50f),
                cursorColor = tokens.accent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        filtered.forEach { control ->
            val pinned = control.name in prefs.favoriteTileIds
            GlassCard(
                cornerRadius = 20.dp,
                contentPadding = 12.dp,
                modifier = Modifier.clickable { onToggleFavorite(control.name) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = control.title,
                            color = tokens.primaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${control.category.label} • ${control.tier.badge}",
                            color = tokens.secondaryText,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = if (pinned) "Pinned" else "+ Add",
                        color = if (pinned) tokens.accent else tokens.secondaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
    }
}
