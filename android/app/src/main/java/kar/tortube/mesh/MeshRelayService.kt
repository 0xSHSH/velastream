package kar.tortube.mesh

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kar.tortube.MainActivity
import kar.tortube.R
import kar.tortube.WebtorApp

/**
 * Optional 24/7 foreground "Mesh Relay Node" service.
 * When enabled by the user in Mesh Status, keeps VelaStream's P2P mesh & WebRTC DataChannels
 * alive in the background so this device helps keep the global network online even with screen off.
 */
class MeshRelayService : Service() {

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            (applicationContext as? WebtorApp)?.mesh?.setRelayNodeEnabled(false)
            stopSelf()
            return START_NOT_STICKY
        }
        val notif = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
        } else {
            startForeground(NOTIFICATION_ID, notif)
        }
        (applicationContext as? WebtorApp)?.mesh?.setForegroundPresence(true)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun ensureChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val ch = NotificationChannel(
            CHANNEL_ID,
            "VelaStream 24/7 Mesh Relay",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Keeps the VelaStream P2P network & thumbnail cache online in the background"
            setShowBadge(false)
        }
        nm.createNotificationChannel(ch)
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = Intent(this, MeshRelayService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("VelaStream Mesh Relay Active")
            .setContentText("Helping keep the global P2P network online 24/7")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openPi)
            .addAction(0, "Stop Relay", stopPi)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "tortube_mesh_relay"
        private const val NOTIFICATION_ID = 4207
        private const val ACTION_STOP = "kar.tortube.mesh.STOP_RELAY"

        fun start(context: Context) {
            runCatching {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, MeshRelayService::class.java),
                )
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, MeshRelayService::class.java))
            }
        }
    }
}
