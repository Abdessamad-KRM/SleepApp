package com.example.sleepapp.service

import android.util.Log
import com.example.sleepapp.utils.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    // Appelé quand un message arrive et que l'app est au premier plan
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Si le message contient une notification
        remoteMessage.notification?.let {
            val title = it.title ?: "Sleep App"
            val body = it.body ?: "Nouveau message"
            NotificationHelper.showNotification(applicationContext, title, body)
        }
    }

    // Appelé quand le token FCM change (à envoyer à votre serveur si vous en aviez un)
    override fun onNewToken(token: String) {
        Log.d("FCM", "Nouveau token: $token")
        // Ici, on pourrait sauvegarder le token dans les SharedPrefs si besoin
    }
}