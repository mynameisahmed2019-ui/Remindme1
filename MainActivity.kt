package com.amh.speakingalarm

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
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var messageInput: EditText
    private lateinit var setAlarmBtn: Button
    private lateinit var cancelAlarmBtn: Button
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ربط العناصر
        timePicker = findViewById(R.id.timePicker)
        messageInput = findViewById(R.id.messageInput)
        setAlarmBtn = findViewById(R.id.setAlarmBtn)
        cancelAlarmBtn = findViewById(R.id.cancelAlarmBtn)
        statusText = findViewById(R.id.statusText)

        // تعيين الوقت الحالي
        val calendar = Calendar.getInstance()
        timePicker.hour = calendar.get(Calendar.HOUR_OF_DAY)
        timePicker.minute = calendar.get(Calendar.MINUTE)

        // زر ضبط المنبه
        setAlarmBtn.setOnClickListener {
            val hour = timePicker.hour
            val minute = timePicker.minute
            val message = messageInput.text.toString().trim()

            if (message.isEmpty()) {
                Toast.makeText(this, "الرجاء كتابة رسالة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            setAlarm(hour, minute, message)
        }

        // زر إلغاء المنبه
        cancelAlarmBtn.setOnClickListener {
            cancelAlarm()
        }
    }

    private fun setAlarm(hour: Int, minute: Int, message: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("MESSAGE", message)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // إذا كان الوقت قد مضى اليوم، اضبطه لليوم التالي
            if (timeInMillis < System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // ضبط المنبه
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }

        statusText.text = "✅ تم ضبط المنبه لـ ${String.format("%02d:%02d", hour, minute)}"
        Toast.makeText(this, "تم ضبط المنبه بنجاح", Toast.LENGTH_SHORT).show()
    }

    private fun cancelAlarm() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        statusText.text = "❌ تم إلغاء المنبه"
        Toast.makeText(this, "تم إلغاء المنبه", Toast.LENGTH_SHORT).show()
    }
}
