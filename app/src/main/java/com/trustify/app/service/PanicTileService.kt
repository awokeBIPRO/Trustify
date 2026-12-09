package com.trustify.app.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.trustify.app.MainActivity
import com.trustify.app.security.SecurityManager
import com.trustify.app.security.TilePanicAction

class PanicTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.let { tile ->
            tile.state = Tile.STATE_INACTIVE
            tile.label = "Panic Mode"
            tile.updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val securityManager = SecurityManager(applicationContext)
        val action = when (securityManager.getTilePanicAction()) {
            TilePanicAction.DECOY_MODE -> MainActivity.ACTION_DECOY_MODE
            TilePanicAction.FAKE_DEAD -> MainActivity.ACTION_FAKE_DEAD
            TilePanicAction.LOCKSCREEN -> MainActivity.ACTION_LOCKSCREEN
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            this.action = action
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
