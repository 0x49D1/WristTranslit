package io.github.ox49d1.wristtranslit;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.*;

public class Listener extends NotificationListenerService {
    private final Map<String, String> sent = new HashMap<>();

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        String pkg = sbn.getPackageName();
        if (pkg.equals(getPackageName())) return;
        Notification n = sbn.getNotification();
        SharedPreferences p = getSharedPreferences("p", 0);
        // remember who sends messages, so the app list can offer them first
        if (Notification.CATEGORY_MESSAGE.equals(n.category)) {
            Set<String> seen = new HashSet<>(p.getStringSet("seen", new HashSet<>()));
            if (seen.add(pkg)) p.edit().putStringSet("seen", seen).apply();
        }
        if (!p.getStringSet("apps", new HashSet<>()).contains(pkg)) return;
        if ((n.flags & (Notification.FLAG_ONGOING_EVENT | Notification.FLAG_GROUP_SUMMARY)) != 0) return;

        Bundle e = n.extras;
        CharSequence title = e.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = e.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (text == null) text = e.getCharSequence(Notification.EXTRA_TEXT);
        if (title == null && text == null) return;

        String app = pkg;
        try {
            PackageManager pm = getPackageManager();
            app = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException ignored) { }
        // the app is the heading; who wrote goes first in the message
        String body = title == null ? String.valueOf(text)
                : text == null ? title.toString() : title + ": " + text;

        // apps re-post unchanged notifications: don't buzz the wrist twice
        String content = app + "\n" + body;
        if (content.equals(sent.put(sbn.getKey(), content))) return;
        Mirror.post(this, sbn.getKey(), app, body, n.contentIntent);
    }

    @Override public void onNotificationRemoved(StatusBarNotification sbn) {
        if (sent.remove(sbn.getKey()) != null)
            getSystemService(NotificationManager.class).cancel(sbn.getKey(), 1);
    }
}
