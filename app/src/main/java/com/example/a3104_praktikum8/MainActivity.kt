package com.example.a3104_praktikum8

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var tvStatus: TextView
    private lateinit var etPesan: EditText

    private lateinit var pendingIntent: PendingIntent
    private var alarmManager: AlarmManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timePicker = findViewById(R.id.timePicker)
        tvStatus = findViewById(R.id.tv_status)
        etPesan = findViewById(R.id.et_pesan)

        val btnSetAlarm: Button = findViewById(R.id.btn_set_alarm)
        val btnCancelAlarm: Button = findViewById(R.id.btn_cancel_alarm)

        alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // ==========================
        // SET ALARM
        // ==========================
        btnSetAlarm.setOnClickListener {

            val pesan = etPesan.text.toString().trim()

            if (pesan.isEmpty()) {
                Toast.makeText(this, "Pesan tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
            calendar.set(Calendar.MINUTE, timePicker.minute)
            calendar.set(Calendar.SECOND, 0)

            val intent = Intent(this, AlarmReceiver::class.java)
            intent.putExtra("PESAN", pesan) // KIRIM PESAN KUSTOM

            pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            // Set alarm
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager!!.canScheduleExactAlarms()) {
                    alarmManager!!.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager!!.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager!!.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }

            tvStatus.text =
                "Alarm diatur pukul ${timePicker.hour}:${String.format("%02d", timePicker.minute)}\nPesan: $pesan"

            Toast.makeText(this, "Alarm berhasil diatur!", Toast.LENGTH_SHORT).show()
        }

        btnCancelAlarm.setOnClickListener {
            if (::pendingIntent.isInitialized) {
                alarmManager?.cancel(pendingIntent)
                tvStatus.text = "Alarm dibatalkan."
                Toast.makeText(this, "Alarm berhasil dibatalkan!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Belum ada alarm yang diatur!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
