package co.javier.mismatas;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;

/** Puente entre la página (JavaScript) y el teléfono: guarda las matas y el recordatorio. */
public class Bridge {
    private final Context ctx;

    Bridge(Context ctx) { this.ctx = ctx.getApplicationContext(); }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("mis_matas", Context.MODE_PRIVATE);
    }

    @JavascriptInterface
    public void save(String json) { prefs(ctx).edit().putString("plants", json).apply(); }

    @JavascriptInterface
    public String load() { return prefs(ctx).getString("plants", ""); }

    @JavascriptInterface
    public String getReminder() {
        SharedPreferences p = prefs(ctx);
        return (p.getBoolean("rem_on", true) ? "1" : "0") + "," + p.getInt("rem_h", 8) + "," + p.getInt("rem_m", 0);
    }

    @JavascriptInterface
    public void setReminder(boolean on, int hour, int minute) {
        prefs(ctx).edit().putBoolean("rem_on", on).putInt("rem_h", hour).putInt("rem_m", minute).apply();
        Reminder.schedule(ctx);
    }
}
