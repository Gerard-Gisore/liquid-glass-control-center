package com.liquidglass.controlcenter

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.liquidglass.controlcenter.system.OverlayTriggerService
import com.liquidglass.controlcenter.ui.screens.LiquidGlassRoot

class MainActivity : ComponentActivity() {

    private val requestedTab = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        requestedTab.value = intent?.getStringExtra(OverlayTriggerService.EXTRA_OPEN_TAB)
        setContent {
            LiquidGlassRoot(
                requestedTabKey = requestedTab.value,
                onRequestedTabConsumed = { requestedTab.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTab.value = intent.getStringExtra(OverlayTriggerService.EXTRA_OPEN_TAB)
    }
}
