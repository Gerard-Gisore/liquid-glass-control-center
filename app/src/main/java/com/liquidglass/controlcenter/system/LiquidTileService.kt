package com.liquidglass.controlcenter.system

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.liquidglass.controlcenter.MainActivity

class LiquidTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_ACTIVE
            label = "Liquid Glass"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivityAndCollapse(intent)
    }
}
