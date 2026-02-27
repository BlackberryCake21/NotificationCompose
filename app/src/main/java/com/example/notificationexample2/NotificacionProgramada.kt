package com.example.notificationexample2

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificacionProgramada: BroadcastReceiver() {
    companion object{
        const val NOTIFICACION_ID = 5
    }

    override fun onReceive(context: Context, intent: Intent) {
        crearNotificacion(context)
    }

    private fun crearNotificacion(context: Context){
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            flag
        )

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificacion = NotificationCompat.Builder(context, Constants.CANAL_ID)
            .setSmallIcon(R.drawable.alimento)
            .setContentTitle("Notificacion Programada")
            .setContentText("Primera notificacion programada")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Este es el primer ejemplo de notificacion programada. " +
                            "Este es el primer ejemplo de notificacion programada. " +
                            "Este es el primer ejemplo de notificacion programada. " +
                            "Este es el primer ejemplo de notificacion programada. " +
                            "Este es el primer ejemplo de notificacion programada."
                    )
            )
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICACION_ID, notificacion)
    }
}