package com.live.drooky.firebase

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.live.drooky.R
import org.json.JSONObject
import java.util.Date

class MyMessagingService : FirebaseMessagingService() {
    private lateinit var resultIntent: PendingIntent
    private lateinit var notificationChannel: NotificationChannel
    private lateinit var mNotificationManager: NotificationManager
    private lateinit var CHANNEL_ID: String

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.data["title"] ?: ""
        val body = remoteMessage.data["body"] ?: ""
        val intent = Intent()

        if (body.isNotEmpty()) {
            val obj = JSONObject(body)
            val message = obj.getString("message") ?: ""
            createNotification(title, message, intent)
        }else{
            createNotification(title, "", intent)

        }
    }
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }
    @SuppressLint("InvalidWakeLockTag")
    private fun createNotification(title: String, message: String, intent: Intent) {
        mNotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val intent1 = intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        CHANNEL_ID = applicationContext.packageName
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importanceHigh = NotificationManager.IMPORTANCE_HIGH
            notificationChannel = NotificationChannel(CHANNEL_ID, "Channel One", importanceHigh)
            notificationChannel.enableLights(true)
            notificationChannel.lightColor = Color.RED
            notificationChannel.setShowBadge(true)
            notificationChannel.description = message
            notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        val now = Date()
        val uniqueId = now.time

        resultIntent = PendingIntent.getActivity(
            this,
            uniqueId.toInt(),
            intent1,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )
        val mNotificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.login_signup_logo)
            .setContentTitle(title)
            .setOngoing(false)
            .setContentText(message)
            .setAutoCancel(true)
            .setSound(sound)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setContentIntent(resultIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mNotificationBuilder.setChannelId(CHANNEL_ID)
            mNotificationManager.createNotificationChannel(notificationChannel)
        }
        mNotificationManager.notify(uniqueId.toInt(), mNotificationBuilder.build())
    }
}
