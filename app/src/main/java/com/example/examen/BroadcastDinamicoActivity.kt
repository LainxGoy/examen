package com.example.examen

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BroadcastDinamicoActivity : AppCompatActivity() {
    private lateinit var tvEstado: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_broadcast_dinamico)
        tvEstado = findViewById(R.id.TvEstado)
    }

    private val airplaneReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val isAirplaneModeOn = intent.getBooleanExtra("state", false)
            var mensaje: String?
            // Verifica el estado del modo avión y crea el mensaje correspondiente
            if (isAirplaneModeOn)
            {
                mensaje = "Modo avión activado"
            }
            else
            {
                mensaje = "Modo avión desactivado"
            }
            tvEstado.text = "Estado modo avión: $mensaje"
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
            val jobInfo = getJobInfo(this@BroadcastDinamicoActivity)
            val scheduler = context.getSystemService(JOB_SCHEDULER_SERVICE) as JobScheduler?
            if (scheduler != null) {
                scheduler.cancel(JOB_ID)

                val result = scheduler.schedule(jobInfo)
                if (result == JobScheduler.RESULT_SUCCESS) {
                    tvEstado.text = "Job programado tras cambio de modo avión"
                    Toast.makeText(
                        context,
                        "Job programado al cambiar modo avión",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        "Fallo al programar el job en el servicio",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED)
        registerReceiver(airplaneReceiver, filter)
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(airplaneReceiver)
    }

    companion object {
        private const val JOB_ID = 1

        private fun getJobInfo(broadcastDinamicoActivity: BroadcastDinamicoActivity): JobInfo {
            val componentName =
                ComponentName(broadcastDinamicoActivity, JobNotificacion::class.java)

            return JobInfo.Builder(JOB_ID, componentName)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setMinimumLatency(2000)
                .setOverrideDeadline(5000)
                .setPersisted(false)
                .build()
        }
    }
}