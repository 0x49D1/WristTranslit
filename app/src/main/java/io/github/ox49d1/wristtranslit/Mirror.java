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
        NotificationChannel ch = new NotificationChannel(CHANNEL, c.getString(R.string.channel),
                NotificationManager.IMPORTANCE_DEFAULT);
        ch.setSound(null, null);          // the original already made its sound
        ch.enableVibration(false);
        nm.createNotificationChannel(ch);
        Notification.Builder b = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(head)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setTimeoutAfter(lifetime(p));
        if (open != null) b.setContentIntent(open);
        nm.notify(tag, 1, b.build());
    }

    /** The watch has its copy within seconds; the phone needn't keep a second one. */
    private static long lifetime(android.content.SharedPreferences p) {
        return p.getBoolean("clear", true) ? 10 * 1000 : 60 * 60 * 1000;
    }

    /** The untouched text, to see what the watch makes of Georgian by itself. */
    static void raw(Context c, String tag, CharSequence title, CharSequence text) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("test", c.getString(R.string.channel_tests),
                NotificationManager.IMPORTANCE_DEFAULT));
        nm.notify(tag, 1, new Notification.Builder(c, "test")
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title).setContentText(text)
                .setTimeoutAfter(lifetime(c.getSharedPreferences("p", 0))).build());
    }
}
