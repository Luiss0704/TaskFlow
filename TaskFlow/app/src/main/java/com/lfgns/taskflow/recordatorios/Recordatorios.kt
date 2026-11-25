package com.lfgns.taskflow.recordatorios

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lfgns.taskflow.R
import com.lfgns.taskflow.data.BaseDeDatos
import com.lfgns.taskflow.data.EstadoTarea
import com.lfgns.taskflow.data.TareaEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId


object ProgramadorRecordatorios {

    private const val CANAL_ID = "recordatorios_tareas"
    private const val EXTRA_ID = "id_tarea"
    private const val EXTRA_TITULO = "titulo"
    private const val EXTRA_MATERIA = "materia"
    private const val EXTRA_HORA = "hora"
    private const val EXTRA_MINUTOS = "minutos"

    // Canal con el sonido de notificaciones del sistema.
    private fun crearCanal(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CANAL_ID) != null) return

        val sonido = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val atributos = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val canal = NotificationChannel(
            CANAL_ID,
            context.getString(R.string.notif_canal_nombre),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_canal_desc)
            setSound(sonido, atributos)
            enableVibration(true)
        }
        manager.createNotificationChannel(canal)
    }

    // Momento exacto del aviso: fecha y hora límite menos los minutos de anticipación.
    private fun momentoDelAviso(tarea: TareaEntity): Long? = runCatching {
        LocalDateTime.of(LocalDate.parse(tarea.fechaLimite), LocalTime.parse(tarea.horaLimite))
            .minusMinutes(tarea.tiempoRecordatorio.toLong())
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }.getOrNull()

    private fun intentDelAviso(context: Context): Intent =
        Intent(context, RecordatorioReceiver::class.java)

    // Programa el aviso de una tarea. Si ya no aplica, cancela cualquier aviso anterior de esa tarea.
    fun programar(context: Context, tarea: TareaEntity, nombreMateria: String) {
        val momento = momentoDelAviso(tarea)
        if (!tarea.recordatorioActivo ||
            tarea.estado != EstadoTarea.PENDIENTE ||
            momento == null ||
            momento <= System.currentTimeMillis()
        ) {
            cancelar(context, tarea.idTarea)
            return
        }

        crearCanal(context)

        val intent = intentDelAviso(context).apply {
            putExtra(EXTRA_ID, tarea.idTarea)
            putExtra(EXTRA_TITULO, tarea.titulo)
            putExtra(EXTRA_MATERIA, nombreMateria)
            putExtra(EXTRA_HORA, tarea.horaLimite)
            putExtra(EXTRA_MINUTOS, tarea.tiempoRecordatorio)
        }
        val pendiente = PendingIntent.getBroadcast(
            context,
            tarea.idTarea.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmas = context.getSystemService(AlarmManager::class.java)
        if (alarmas.canScheduleExactAlarms()) {
            alarmas.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, momento, pendiente)
        } else {
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, momento, pendiente)
        }
    }

    fun cancelar(context: Context, idTarea: Long) {
        val existente = PendingIntent.getBroadcast(
            context,
            idTarea.toInt(),
            intentDelAviso(context),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        context.getSystemService(AlarmManager::class.java).cancel(existente)
        existente.cancel()
    }

    // Muestra la notificación.
    @SuppressLint("MissingPermission")
    internal fun mostrar(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        val idTarea = intent.getLongExtra(EXTRA_ID, -1L)
        if (idTarea == -1L) return
        val titulo = intent.getStringExtra(EXTRA_TITULO).orEmpty()
        val materia = intent.getStringExtra(EXTRA_MATERIA).orEmpty()
        val hora = intent.getStringExtra(EXTRA_HORA).orEmpty()
        val minutos = intent.getIntExtra(EXTRA_MINUTOS, 0)

        crearCanal(context)

        val abrirApp = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(
                context,
                idTarea.toInt(),
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val texto = context.getString(
            R.string.notif_texto,
            textoAnticipacion(context, minutos),
            hora,
            materia
        )

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(context.getString(R.string.notif_titulo, titulo))
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(abrirApp)
            .build()

        NotificationManagerCompat.from(context).notify(idTarea.toInt(), notificacion)
    }

    private fun textoAnticipacion(context: Context, minutos: Int): String = when (minutos) {
        5 -> context.getString(R.string.notif_en_5_min)
        15 -> context.getString(R.string.notif_en_15_min)
        30 -> context.getString(R.string.notif_en_30_min)
        60 -> context.getString(R.string.notif_en_1_hora)
        1440 -> context.getString(R.string.notif_manana)
        else -> context.getString(R.string.notif_en_n_min, minutos)
    }
}

// Se ejecuta cuando llega la hora de un aviso.
class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ProgramadorRecordatorios.mostrar(context, intent)
    }
}

class ArranqueReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendiente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = BaseDeDatos.obtener(context)
                val materias = db.materiaDao().observarTodas().first().associateBy { it.idMateria }
                db.tareaDao().obtenerConRecordatorio(EstadoTarea.PENDIENTE).forEach { tarea ->
                    ProgramadorRecordatorios.programar(
                        context,
                        tarea,
                        materias[tarea.idMateria]?.nombre.orEmpty()
                    )
                }
            } finally {
                pendiente.finish()
            }
        }
    }
}