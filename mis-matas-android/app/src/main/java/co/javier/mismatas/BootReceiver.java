package co.javier.mismatas;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Vuelve a programar el recordatorio cuando el teléfono se reinicia. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Reminder.createChannel(c);
            Reminder.schedule(c);
        }
    }
}
