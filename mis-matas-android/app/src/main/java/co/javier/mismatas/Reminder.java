package co.javier.mismatas;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Recordatorio diario: revisa qué matas necesitan agua y avisa con una notificación. */
public class Reminder extends BroadcastReceiver {
    static final String CHANNEL = "riego";

    static void createChannel(Context c) {
        NotificationChannel ch = new NotificationChannel(CHANNEL, "Recordatorio de riego", NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription("Avisa cuando alguna mata necesita agua");
        c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    private static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, Reminder.class);
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void schedule(Context c) {
        SharedPreferences p = Bridge.prefs(c);
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = alarmIntent(c);
        am.cancel(pi);
        if (!p.getBoolean("rem_on", true)) return;

        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, p.getInt("rem_h", 8));
        next.set(Calendar.MINUTE, p.getInt("rem_m", 0));
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR, 1);
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
    }

    private static long midnight(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    static List<String> plantsNeedingWater(Context c) {
        List<String> names = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(Bridge.prefs(c).getString("plants", "[]"));
            long today = midnight(System.currentTimeMillis());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String name = o.optString("name", "Mata");
                if (o.isNull("last") || !o.has("last")) { names.add(name); continue; }
                Calendar due = Calendar.getInstance();
                due.setTimeInMillis(midnight(o.getLong("last")));
                due.add(Calendar.DAY_OF_YEAR, Math.max(1, o.optInt("every", 7)));
                if (due.getTimeInMillis() <= today) names.add(name);
            }
        } catch (Exception ignored) { }
        return names;
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        if (Build.VERSION.SDK_INT >= 33
                && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        List<String> names = plantsNeedingWater(c);
        if (names.isEmpty()) return;

        String title = names.size() == 1 ? "Hoy toca regar 1 mata" : "Hoy toca regar " + names.size() + " matas";
        String text = String.join(", ", names);
        PendingIntent open = PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_drop)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
        c.getSystemService(NotificationManager.class).notify(1, n);
    }
}
