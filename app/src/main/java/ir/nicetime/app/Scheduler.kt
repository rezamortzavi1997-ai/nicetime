package ir.nicetime.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDate
import java.time.ZoneId

object Scheduler {
    private fun pi(c: Context, rc: Int, t: Task): PendingIntent {
        val i = Intent(c, AlarmReceiver::class.java)
            .putExtra("id", t.id).putExtra("title", t.title).putExtra("note", t.note)
        return PendingIntent.getBroadcast(c, rc, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun setAt(c: Context, at: Long, p: PendingIntent) {
        val am = c.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        }
    }

    fun cancel(c: Context, t: Task) {
        val am = c.getSystemService(AlarmManager::class.java)
        am.cancel(pi(c, (t.id * 2).toInt(), t))
        am.cancel(pi(c, (t.id * 2 + 1).toInt(), t))
    }

    fun schedule(c: Context, t: Task) {
        if (t.done) return
        val at = t.date.atTime(t.hour, t.minute).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (at <= System.currentTimeMillis()) return
        setAt(c, at, pi(c, (t.id * 2).toInt(), t))
    }

    fun snooze(c: Context, t: Task, minutes: Int) {
        setAt(c, System.currentTimeMillis() + minutes * 60_000L, pi(c, (t.id * 2 + 1).toInt(), t))
    }

    fun scheduleAll(c: Context, list: List<Task>) = list.forEach { cancel(c, it); schedule(c, it) }
}

object Actions {
    private fun advance(t: Task): Task = when (t.repeat) {
        "daily" -> t.copy(date = t.date.plusDays(1))
        "weekly" -> t.copy(date = t.date.plusDays(7))
        "monthly" -> t.copy(date = Jalali.addMonths(t.date, 1))
        "yearly" -> t.copy(date = Jalali.addMonths(t.date, 12))
        else -> t.copy(done = true)
    }

    fun done(c: Context, id: Long) {
        val list = Store.load(c).toMutableList()
        val i = list.indexOfFirst { it.id == id }
        if (i < 0) return
        val t = list[i]
        Scheduler.cancel(c, t)
        var n = advance(t)
        if (t.repeat == "daily" || t.repeat == "weekly") {
            while (!n.done && n.date <= LocalDate.now()) n = advance(n)
        }
        list[i] = n
        Store.save(c, list)
        Scheduler.schedule(c, n)
        c.getSystemService(NotificationManager::class.java).cancel(id.toInt())
    }

    fun snooze(c: Context, id: Long) {
        val t = Store.load(c).firstOrNull { it.id == id } ?: return
        Scheduler.snooze(c, t, 60)
        c.getSystemService(NotificationManager::class.java).cancel(id.toInt())
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val id = i.getLongExtra("id", 0)
        val title = i.getStringExtra("title") ?: return
        val note = i.getStringExtra("note") ?: ""
        val nid = id.toInt()
        val lang = Store.lang(c)
        curLang = lang
        val s = sFor(lang)
        val nm = c.getSystemService(NotificationManager::class.java)
        val ch = NotificationChannel("nicetime", s.channel, NotificationManager.IMPORTANCE_HIGH)
        ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        nm.createNotificationChannel(ch)

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val full = PendingIntent.getActivity(
            c, nid,
            Intent(c, AlertActivity::class.java).putExtra("id", id).putExtra("title", title).putExtra("note", note)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            flags
        )
        val open = PendingIntent.getActivity(c, nid, Intent(c, MainActivity::class.java), flags)
        val doneI = PendingIntent.getBroadcast(
            c, nid, Intent(c, ActionReceiver::class.java).setAction("ir.nicetime.app.DONE").putExtra("id", id), flags
        )
        val snoozeI = PendingIntent.getBroadcast(
            c, nid, Intent(c, ActionReceiver::class.java).setAction("ir.nicetime.app.SNOOZE").putExtra("id", id), flags
        )
        val text = if (note.isBlank()) s.dueNow else "${s.dueNow} · ${fa(note)}"
        val n = Notification.Builder(c, "nicetime")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title).setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setFullScreenIntent(full, true)
            .setContentIntent(open).setAutoCancel(true)
            .addAction(Notification.Action.Builder(0, s.done, doneI).build())
            .addAction(Notification.Action.Builder(0, s.snooze, snoozeI).build())
            .build()
        nm.notify(nid, n)
    }
}

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val id = i.getLongExtra("id", 0)
        when (i.action) {
            "ir.nicetime.app.DONE" -> Actions.done(c, id)
            "ir.nicetime.app.SNOOZE" -> Actions.snooze(c, id)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (i.action == Intent.ACTION_BOOT_COMPLETED) Scheduler.scheduleAll(c, Store.load(c))
    }
}
