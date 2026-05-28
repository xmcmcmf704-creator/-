package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    private const val CHANNEL_ID = "midnight_horror_stories_channel"
    private const val CHANNEL_NAME = "أخبار رعب منتصف الليل"
    private const val CHANNEL_DESC = "تنبيهات عند نشر قصص غامضة وحلقات مرعبة جديدة"
    private const val NOTIFICATION_ID = 666

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 100, 250, 200, 500)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNewStoryNotification(context: Context, storyTitle: String, author: String = "علي شحاتة") {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val spookyTitles = listOf(
            "تم استحضار حكاية مرعبة جديدة الآن! 💡",
            "طقوس منتصف الليل تقرع أبواب الغموض... 🚪",
            "خطوط مرسومة بالدم بانتظار عيونك المتعبة... 🩸",
            "حذرناك من قبل... قصة جديدة انبعثت من السرداب! 💀"
        )
        val titleSelection = spookyTitles.random()

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titleSelection)
            .setContentText("قلم $author خطَّ فصلاً جديداً: \"$storyTitle\".")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("قلم الكاتب المبدع $author خطَّ فصلاً جديداً ليلة منتصف الليل:\n\"$storyTitle\"\nاحبس أنفاسك وافتح السرداب، فالقراءة لا تجوز إلا في عتمة الليل الدامسة..."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 250, 100, 250, 200, 500))

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID + storyTitle.hashCode(), builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
