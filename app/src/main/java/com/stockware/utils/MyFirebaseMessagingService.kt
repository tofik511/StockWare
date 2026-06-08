package com.stockware.utils



import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.stockware.R
import com.stockware.activities.MainActivity
import java.util.*


class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val randomInt = Random().nextInt(1000)
        val intent = Intent(this, MainActivity::class.java)
            .apply {
                // extra
                putExtra(Constants.EXTRA_PUSH_TYPE,1)
                putExtra(Constants.PUSH_NOTIFICATION, Constants.ON_RECEIVED)
//                // flags
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }

        val intentFilter = Intent(Constants.INTENT_FILTER_NOTIFICATION)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intentFilter)

        val pendingIntent = PendingIntent.getActivity(
            this, randomInt, intent,
            PendingIntent.FLAG_ONE_SHOT
        )

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // set notification to display
        val notification = NotificationCompat
            .Builder(this, getString(R.string.app_name))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(ContextCompat.getColor(this, R.color.colorAccent))
            .setContentTitle(remoteMessage.notification?.title)
            .setContentText(remoteMessage.notification?.body)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel(
                getString(R.string.app_name),
                getString(R.string.app_name),
                NotificationManager.IMPORTANCE_HIGH
            ).let {
                it.description = remoteMessage.notification?.body
                it.enableLights(true)
                it.lightColor = ContextCompat.getColor(applicationContext, R.color.colorPrimary)
                notificationManager.createNotificationChannel(it)
            }
        }

        notificationManager.notify(randomInt, notification)

    }

}