package io.github.ox49d1.wristtranslit;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.os.*;
import android.provider.Settings;
import android.provider.Telephony;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.lang.Character.UnicodeScript;
import java.util.*;

public class Main extends Activity {
    private static final Set<String> MESSENGERS = new HashSet<>(Arrays.asList(
            "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger", "org.telegram.messenger.web",
            "org.thunderdog.challegram", "com.facebook.orca", "com.facebook.mlite", "com.viber.voip",
            "org.thoughtcrime.securesms", "com.instagram.android", "com.google.android.apps.messaging",
            "com.samsung.android.messaging", "com.discord", "com.Slack", "com.microsoft.teams",
            "com.google.android.apps.dynamite", "com.snapchat.android", "jp.naver.line.android",
            "com.tencent.mm", "com.skype.raider", "im.vector.app", "io.element.android.x",
            "com.linkedin.android", "com.twitter.android"));

    private SharedPreferences prefs;
    private LinearLayout list;
    private int pad;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("p", 0);
        pad = (int) (16 * getResources().getDisplayMetrics().density);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(pad, pad, pad, pad);
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        setContentView(scroll);
        fill();
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
    }

    private void fill() {
        list.removeAllViews();
        button("Allow notification access", v ->
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));

        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        Set<String> seen = prefs.getStringSet("seen", new HashSet<>());
        String sms = Telephony.Sms.getDefaultSmsPackage(this);
        TreeMap<String, String[]> messaging = new TreeMap<>(), other = new TreeMap<>();
        for (ResolveInfo r : getPackageManager().queryIntentActivities(launcher, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            String label = r.loadLabel(getPackageManager()).toString();
            boolean chat = MESSENGERS.contains(pkg) || seen.contains(pkg) || pkg.equals(sms);
            (chat ? messaging : other).put(label.toLowerCase() + pkg, new String[]{label, pkg});
        }

        heading("Messaging apps");
        button("Select all messaging apps", v -> {
            Set<String> set = new HashSet<>(prefs.getStringSet("apps", new HashSet<>()));
            for (String[] a : messaging.values()) set.add(a[1]);
            prefs.edit().putStringSet("apps", set).apply();
            fill();
        });
        for (String[] a : messaging.values()) check(a[0], "apps", a[1], new HashSet<>());
        note("In your watch's app, turn notifications on for WristTranslit and off for the ticked apps.");

        Button more = button("Show other apps", null);
        LinearLayout rest = new LinearLayout(this);
        rest.setOrientation(LinearLayout.VERTICAL);
        rest.setVisibility(View.GONE);
        list.addView(rest);
        for (String[] a : other.values()) rest.addView(box(a[0], "apps", a[1], new HashSet<>()));
        more.setOnClickListener(v -> rest.setVisibility(
                rest.getVisibility() == View.GONE ? View.VISIBLE : View.GONE));

        heading("Languages");
        note("Everything is written in Latin letters. Tick what your watch shows well, to keep it as is.");
        for (UnicodeScript sc : Translit.SCRIPTS)
            check(sc.name().charAt(0) + sc.name().substring(1).toLowerCase(Locale.ROOT),
                    "original", sc.name(), new HashSet<>());

        heading("Emoji");
        CheckBox words = new CheckBox(this);
        words.setText("Write rare emoji as words, like [fire]");
        words.setChecked(prefs.getBoolean("emoji", true));
        words.setOnCheckedChangeListener((b, on) -> prefs.edit().putBoolean("emoji", on).apply());
        list.addView(words);
        note("Faces are always kept. Other emoji your watch can show:");
        EditText keep = new EditText(this);
        keep.setText(prefs.getString("keep", Translit.DEFAULT_KEEP));
        keep.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) {
                prefs.edit().putString("keep", s.toString()).apply();
            }
        });
        list.addView(keep);

        heading("Test (sends after 5 seconds: lock the phone)");
        button("Languages", v -> test(false, "\u10d2\u10d0\u10db\u10d0\u10e0\u10ef\u10dd\u10d1\u10d0 / "
                + "\u0532\u0561\u0580\u0587 / \u05e9\u05dc\u05d5\u05dd / \u041f\u0440\u0438\u0432\u0435\u0442"));
        String emoji = "\uD83D\uDE02 \uD83D\uDC4D\uD83C\uDFFD \u2764\uFE0F \uD83D\uDD25 \uD83C\uDF89 "
                + "\uD83E\uDD23 \uD83E\uDD70 \u2705 \uD83C\uDDEC\uD83C\uDDEA";
        button("Emoji, converted", v -> test(false, emoji));
        button("Emoji, untouched (see what the watch draws)", v -> test(true, emoji));
    }

    private void heading(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(20);
        t.setPadding(0, pad, 0, pad / 2);
        list.addView(t);
    }

    private void note(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setPadding(0, pad / 2, 0, pad / 2);
        list.addView(t);
    }

    private Button button(String label, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(l);
        list.addView(b);
        return b;
    }

    private void check(String label, String key, String value, Set<String> defaults) {
        list.addView(box(label, key, value, defaults));
    }

    /** A checkbox that keeps value in or out of the string set under key. */
    private CheckBox box(String label, String key, String value, Set<String> defaults) {
        CheckBox box = new CheckBox(this);
        box.setText(label);
        box.setChecked(prefs.getStringSet(key, defaults).contains(value));
        box.setOnCheckedChangeListener((b, on) -> {
            Set<String> set = new HashSet<>(prefs.getStringSet(key, defaults));
            if (on) set.add(value); else set.remove(value);
            prefs.edit().putStringSet(key, set).apply();
        });
        return box;
    }

    private void test(boolean raw, String text) {
        Toast.makeText(this, "Sending in 5 seconds", Toast.LENGTH_SHORT).show();
        Context app = getApplicationContext();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (raw) Mirror.raw(app, "test-raw", "Test", text);
            else Mirror.post(app, "test", "Test", text, null);
        }, 5000);
    }
}
