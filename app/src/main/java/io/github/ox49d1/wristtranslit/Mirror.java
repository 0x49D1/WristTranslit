package io.github.ox49d1.wristtranslit;

import android.app.*;
import android.content.Context;

/** Posts the Latin copy that the watch's companion app forwards. */
final class Mirror {
    private static final String CHANNEL = "mirror";

    static void post(Context c, String tag, CharSequence title, CharSequence text, PendingIntent open) {
        android.content.SharedPreferences p = c.getSharedPreferences("p", 0);
        String head = Translit.apply(title, p), body = Translit.apply(text, p);
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CHANNEL, "Latin copies",
                NotificationManager.IMPORTANCE_DEFAULT);
        ch.setSound(null, null);          // the original already made its sound
        ch.enableVibration(false);
        nm.createNotificationChannel(ch);
        Notification.Builder b = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(android.R.drawable.sym_action_chat)
                .setContentTitle(head)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setTimeoutAfter(5 * 60 * 1000);
        if (open != null) b.setContentIntent(open);
        nm.notify(tag, 1, b.build());
    }

    /** The untouched text, to see what the watch makes of Georgian by itself. */
    static void raw(Context c, String tag, CharSequence title, CharSequence text) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("test", "Tests",
                NotificationManager.IMPORTANCE_DEFAULT));
        nm.notify(tag, 1, new Notification.Builder(c, "test")
                .setSmallIcon(android.R.drawable.sym_action_chat)
                .setContentTitle(title).setContentText(text).build());
    }
}
