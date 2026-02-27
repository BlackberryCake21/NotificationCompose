package com.example.notificationexample2

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.notificationexample2.ui.theme.NotificationExample2Theme
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotificationExample2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        Notificaciones()
                    }
                }
            }
        }
    }
}

@Composable
fun Notificaciones() {
    val context = LocalContext.current
    val idCanal = Constants.CANAL_ID
    val idNotification = 0
    val textoLargo = "Este es un ejemplo de notificación con texto largo. " +
            "Debe aparecer un icono a la derecha. Y el texto " +
            "puede ser mas largo. El tamaño de la notificacion " +
            "puede colapsar y expandeser. Gracias. Hasta pronto owo"
    val iconoGrande = BitmapFactory.decodeResource(context.resources, R.drawable.alimento)
    val imagenGrande = BitmapFactory.decodeResource(context.resources, R.drawable.tartamora)

    // Pedir permiso de notificaciones (requerido en Android 13+)
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                crearCanalNotificacion(idCanal, context)
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            crearCanalNotificacion(idCanal, context)
        }
    }

    val modifier = Modifier
        .padding(18.dp)
        .fillMaxWidth()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .padding(18.dp)
            .fillMaxSize()
    ) {
        Text(
            text = "Notificaciones",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 100.dp),
        )

        Button(onClick = {
            notificacionBasica(
                context,
                idCanal,
                idNotification,
                textTitle = "Notificacion simple",
                textContent = "Ejemplo de notificacion basica con prioridad por defecto"
            )
        }) {
            Text(text = "Notificación simple")
        }


        Button(onClick = {
            notificacionTextoLargoIconoGrande(
                context,
                idCanal,
                idNotification + 1,
                "NotificacionConTextoLarg",
                textoLargo,
                iconoGrande
            )
        }, modifier = modifier) {
            Text(text = "Notificación con texto largo")
        }



        Button(onClick = {

            notificacionImagenGrande(
                context,
                idCanal,
                idNotification + 2,
                "NotificacionConImagen",
                textoLargo,
                iconoGrande,
                imagenGrande
            )

        }, modifier = modifier) {
            Text(text = "Notificación con imagen")
        }




        Button(onClick = {
            notificacionProgramada(context)
        }, modifier = modifier) {
            Text(text = "Notificación programada")
        }
    }
}

private fun getPendingIntent(context: Context): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    } else {
        PendingIntent.FLAG_UPDATE_CURRENT
    }
    return PendingIntent.getActivity(context, 0, intent, flag)
}

fun notificacionProgramada(context: Context) {
    val intent = Intent(context, NotificacionProgramada::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        NotificacionProgramada.NOTIFICACION_ID,
        intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    // Usamos set() en lugar de setExact() para evitar la SecurityException en Android 12+
    alarmManager.set(
        AlarmManager.RTC_WAKEUP,
        Calendar.getInstance().timeInMillis + 10000,
        pendingIntent
    )
}

fun notificacionImagenGrande(
    context: Context,
    idCanal: String,
    idNotification: Int,
    textTitle: String,
    textoLargo: String,
    iconoGrande: Bitmap,
    imagenGrande: Bitmap,
    priority: Int = NotificationCompat.PRIORITY_DEFAULT
    ){
    val builder = NotificationCompat.Builder(context, idCanal)
        .setSmallIcon(android.R.drawable.alert_dark_frame)
        .setContentTitle(textTitle)
        .setContentText(textoLargo)
        .setLargeIcon(iconoGrande)
        .setStyle(
            NotificationCompat.BigPictureStyle()
                .bigPicture(imagenGrande)
        )
        .setPriority(priority)
        .setContentIntent(getPendingIntent(context))
        .setAutoCancel(true)

    with(NotificationManagerCompat.from(context)) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notify(idNotification, builder.build())
        }
    }
}

fun notificacionTextoLargoIconoGrande(
    context: Context,
    idCanal: String,
    idNotification: Int,
    textTitle: String,
    textoLargo: String,
    iconoGrande: Bitmap,
    priority: Int = NotificationCompat.PRIORITY_DEFAULT
){
    val builder = NotificationCompat.Builder(context, idCanal)
        .setSmallIcon(android.R.drawable.alert_dark_frame)
        .setContentTitle(textTitle)
        .setContentText(textoLargo)
        .setLargeIcon(iconoGrande)
        .setStyle(
            NotificationCompat.BigTextStyle()
                .bigText(textoLargo)
        )
        .setPriority(priority)
        .setContentIntent(getPendingIntent(context))
        .setAutoCancel(true)

    with(NotificationManagerCompat.from(context)) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notify(idNotification, builder.build())
        }
    }
}

fun notificacionBasica(
    context: Context,
    idCanal: String,
    idNotification: Int,
    textTitle: String,
    textContent: String,
    priority: Int = NotificationCompat.PRIORITY_DEFAULT
) {
    val builder = NotificationCompat.Builder(context, idCanal)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(textTitle)
        .setContentText(textContent)
        .setPriority(priority)
        .setContentIntent(getPendingIntent(context))
        .setAutoCancel(true)

    with(NotificationManagerCompat.from(context)) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        notify(idNotification, builder.build())
    }
}

fun crearCanalNotificacion(
    idCanal: String,
    context: Context
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val nombre = "CanalMascotas"
        val descripcion = "Notificaciones de mascotas"
        val importancia = NotificationManager.IMPORTANCE_DEFAULT
        val canal = NotificationChannel(idCanal, nombre, importancia).apply {
            description = descripcion
        }
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(canal)
    }
}
