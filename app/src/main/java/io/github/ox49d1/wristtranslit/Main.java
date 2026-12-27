package io.github.ox49d1.wristtranslit;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.provider.Telephony;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import java.lang.Character.UnicodeScript;
import java.util.*;
import java.util.regex.Pattern;

public class Main extends Activity {
    private static final int HOME = 0, APPS = 1, GUIDE = 2;

    private static final Set<String> MESSENGERS = new HashSet<>(Arrays.asList(
            "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger", "org.telegram.messenger.web",
            "org.thunderdog.challegram", "com.facebook.orca", "com.facebook.mlite", "com.viber.voip",
            "org.thoughtcrime.securesms", "com.instagram.android", "com.google.android.apps.messaging",
            "com.samsung.android.messaging", "com.discord", "com.Slack", "com.microsoft.teams",
            "com.google.android.apps.dynamite", "com.snapchat.android", "jp.naver.line.android",
            "com.tencent.mm", "com.skype.raider", "im.vector.app", "io.element.android.x",
            "com.linkedin.android", "com.twitter.android"));

    /** What COROS lists as watch languages, beyond Latin: Russian, Chinese, Japanese, Korean, Thai. */
    private static final Set<String> COROS_DRAWS = new HashSet<>(Arrays.asList(
            "CYRILLIC", "HAN", "HIRAGANA", "KATAKANA", "HANGUL", "THAI"));

    /** From the 9 Peak Pro's language list. */
    private static final Set<String> SUUNTO_DRAWS = new HashSet<>(Arrays.asList(
            "CYRILLIC", "GREEK", "HEBREW", "HAN", "HIRAGANA", "KATAKANA", "HANGUL", "THAI"));

    private static final String[] GROUPS = {
        "Messaging", "Email", "Banking and payments", "Browsers", "Other apps"
    };

    /** Android has no category for banks: go by words in the package or name. */
    private static final Pattern MONEY = Pattern.compile(
            "bank|ბანკ|банк|wallet|paypal|paysera|revolut|transferwise|binance"
            + "|(^|[. _])(pay|tbc|bog|wise)([. _]|$)|walletnfcrel|paisa");

    /** From Garmin's language list for watches released since 2022: no Georgian. */
    private static final Set<String> GARMIN_DRAWS = new HashSet<>(Arrays.asList(
            "CYRILLIC", "GREEK", "HEBREW", "ARABIC", "HAN", "HIRAGANA", "KATAKANA", "HANGUL", "THAI"));

    /** Title and body of each tutorial page. */
    private static final String[][] PAGES = {
        {"⌚", "Your language, on your wrist",
         "Many watches can't draw Georgian, Armenian and other scripts, so messages arrive blank "
         + "or as boxes.\n\nWristTranslit posts a copy in Latin letters, which your watch can show:\n\n"
         + "გამარჯობა  →  gamarjoba"},
        {"🔐", "A special Android permission",
         "To rewrite a message, the app has to read it when it arrives. Android calls this "
         + "\"notification access\", and you can only switch it on yourself, in Settings.\n\n"
         + "Android will warn you that it lets the app read ALL notifications, including personal "
         + "messages. That's true of the permission, so here is what WristTranslit does with it:\n\n"
         + "• copies only the apps you tick\n"
         + "• for other apps, only notes which ones send messages, to list them first\n"
         + "• has no internet permission\n\n"
         + "Your watch app receives the copies. You can switch access off at any time."},
        {"🔔", "Turn it on",
         "1. Allow notifications, so the app can post the copies.\n\n"
         + "2. Allow reading: in the list Android opens, pick WristTranslit, switch it on and "
         + "confirm.\n\n"
         + "If Android says \"Restricted setting\" (usual for apps installed from a file): press OK, "
         + "open App info below, tap ⋮ at the top right, choose \"Allow restricted settings\", "
         + "then do step 2 again."},
        {"💬", "Choose your chat apps",
         "Only the apps you tick are copied. They're grouped into messaging, email, banking and "
         + "browsers, and you can search for any app."},
        {"✅", "One switch in your watch app",
         "In your watch's companion app, open notification settings:\n\n"
         + "• turn ON WristTranslit\n• turn OFF the apps you ticked\n\n"
         + "Otherwise each message arrives twice. Then send a test from the main screen."},
    };

    private Ui ui;
    private SharedPreferences prefs;
    private int screen, page, scrollHome;
    private ScrollView scroll;
    private boolean showSteps, showKeep;

    @Override protected void onCreate(Bundle state) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        ui = new Ui(this);
        prefs = getSharedPreferences("p", 0);
        screen = prefs.getBoolean("guided", false) ? HOME : GUIDE;
        if (state != null) {
            screen = state.getInt("screen");
            page = state.getInt("page");
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("screen", screen);
        out.putInt("page", page);
    }

    // back from a system settings screen: the checklist may have changed
    @Override protected void onResume() {
        super.onResume();
        render();
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] results) {
        render();
    }

    @Override public void onBackPressed() {
        if (screen == APPS) show(HOME);
        else if (screen == GUIDE && page > 0) { page--; render(); }
        else super.onBackPressed();
    }

    private void show(int next) {
        if (screen == HOME && scroll != null) scrollHome = scroll.getScrollY();
        screen = next;
        scroll = null;
        render();
    }

    private void render() {
        if (screen == HOME && scroll != null) scrollHome = scroll.getScrollY();
        LinearLayout root = ui.column();
        root.setBackgroundColor(ui.background);
        root.setFitsSystemWindows(true);
        root.setFocusableInTouchMode(true);   // takes the focus from text fields
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = ui.column();
        body.setPadding(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(16));
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        if (screen == GUIDE) guide(root, body);
        else if (screen == APPS) apps(body);
        else home(body);
        setContentView(root);
        WindowInsetsController bars = Build.VERSION.SDK_INT >= 30
                ? getWindow().getInsetsController() : null;
        if (bars != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            bars.setSystemBarsAppearance(ui.dark ? 0 : light, light);
        }
        getWindow().getDecorView().setBackgroundColor(ui.background);
        if (screen == HOME) scroll.post(() -> scroll.scrollTo(0, scrollHome));
    }

    // ---- tutorial

    private void guide(LinearLayout root, LinearLayout body) {
        String[] p = PAGES[page];
        body.setGravity(Gravity.CENTER_VERTICAL);
        ui.text(body, p[0], 56, ui.text).setGravity(Gravity.CENTER);
        TextView title = ui.title(body, p[1]);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        TextView text = ui.text(body, p[2], 16, ui.muted);
        // lists and steps read better from the left
        text.setGravity(p[2].contains("\n• ") || p[2].startsWith("1.") ? Gravity.START : Gravity.CENTER);
        text.setLineSpacing(0, 1.15f);
        text.setPadding(ui.dp(8), ui.dp(16), ui.dp(8), 0);
        if (p[1].equals("Turn it on")) permissions(body);

        LinearLayout foot = ui.column();
        foot.setPadding(ui.dp(24), 0, ui.dp(24), ui.dp(16));
        root.addView(foot);
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < PAGES.length; i++) dots.append(i == page ? "● " : "○ ");
        TextView d = ui.text(foot, dots.toString().trim(), 14, ui.accent);
        d.setGravity(Gravity.CENTER);
        d.setContentDescription("Page " + (page + 1) + " of " + PAGES.length);
        boolean last = page == PAGES.length - 1;
        ui.button(foot, last ? "Start setup" : "Next", true, v -> {
            if (!last) { page++; render(); }
            else finishGuide();
        });
        ui.button(foot, "Skip", false, v -> finishGuide())
                .setVisibility(last ? View.INVISIBLE : View.VISIBLE);
    }

    /** The buttons of the "Turn it on" page; each shows a tick once done. */
    private void permissions(LinearLayout body) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        boolean posts = nm.areNotificationsEnabled();
        boolean reads = nm.isNotificationListenerAccessGranted(new ComponentName(this, Listener.class));
        ui.button(body, posts ? "✓ Notifications allowed" : "1. Allow notifications", !posts,
                v -> askToPost());
        ui.button(body, reads ? "✓ Reading allowed" : "2. Allow reading", !reads,
                v -> openListenerSettings());
        if (!reads) ui.button(body, "Restricted? Open App info", false, v -> openAppInfo());
    }

    private void openListenerSettings() {
        startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
    }

    private void openAppInfo() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName())));
    }

    private void finishGuide() {
        prefs.edit().putBoolean("guided", true).apply();
        scrollHome = 0;
        show(HOME);
    }

    // ---- main screen

    private void home(LinearLayout body) {
        TextView name = ui.title(body, "WristTranslit");
        name.setTextSize(28);

        NotificationManager nm = getSystemService(NotificationManager.class);
        boolean posts = nm.areNotificationsEnabled();
        boolean reads = nm.isNotificationListenerAccessGranted(new ComponentName(this, Listener.class));
        int chosen = strings("apps").size();
        boolean watch = prefs.getBoolean("watch", false);
        int done = (posts ? 1 : 0) + (reads ? 1 : 0) + (chosen > 0 ? 1 : 0) + (watch ? 1 : 0);

        ui.text(body, done == 4 ? "Ready: copies are sent to your watch."
                : "Setup: " + done + " of 4 done", 15, done == 4 ? ui.ok : ui.muted)
                .setPadding(0, 0, 0, ui.dp(12));

        LinearLayout setup = ui.card(body);
        if (done == 4 && !showSteps) {
            ui.button(setup, "Show setup steps", false, v -> { showSteps = true; render(); });
        } else {
        step(setup, posts, 1, "Show notifications", null, "Allow", v -> askToPost());
        step(setup, reads, 2, "Read notifications", null, "Allow", v -> openListenerSettings());
        if (!reads) ui.button(setup, "Greyed out? Open app info", false, v -> openAppInfo());
        step(setup, chosen > 0, 3, "Choose apps",
                chosen == 0 ? "None chosen yet" : chosen + " chosen",
                chosen == 0 ? "Choose" : "Change", v -> show(APPS));
        step(setup, watch, 4, "Set up your watch app",
                "Turn on WristTranslit there, turn off the chosen apps.",
                watch ? "Undo" : "I've done it", v -> {
                    prefs.edit().putBoolean("watch", !watch).apply();
                    render();
                });
        }

        preview(body);

        LinearLayout lang = ui.card(body);
        ui.title(lang, "Languages");
        boolean coros = strings("original").equals(COROS_DRAWS);
        boolean suunto = strings("original").equals(SUUNTO_DRAWS);
        boolean garmin = strings("original").equals(GARMIN_DRAWS);
        boolean all = strings("original").isEmpty();
        ui.text(lang, "Pick your watch, and only what it can't draw becomes Latin letters.",
                14, ui.muted);
        ui.button(lang, (coros ? "✓ " : "") + "COROS", coros, v -> preset(COROS_DRAWS));
        ui.button(lang, (garmin ? "✓ " : "") + "Garmin", garmin,
                v -> preset(GARMIN_DRAWS));
        ui.button(lang, (suunto ? "✓ " : "") + "Suunto", suunto, v -> preset(SUUNTO_DRAWS));
        ui.button(lang, (all ? "✓ " : "") + "Other watch: convert everything", all,
                v -> preset(new HashSet<>()));
        ui.button(lang, "Test what my watch can draw", false, v -> send(true, "Watch test",
                "RU Привет\nEL Γειά\nZH 你好\nJA こんにちは\nKO 안녕\nTH สวัสดี\nHE שלום\nAR مرحبا\nKA გამარჯობა"));
        boolean custom = !coros && !suunto && !all && !strings("original").equals(GARMIN_DRAWS);
        ui.button(lang, showKeep ? "Hide languages ▴"
                : custom ? "Adjust by language (custom) ▾" : "Adjust by language ▾", false,
                v -> { showKeep = !showKeep; render(); });
        if (showKeep) {
            ui.text(lang, "Switch on what you can read on the watch. It stays in the original.",
                    14, ui.muted);
            for (UnicodeScript sc : Translit.SCRIPTS) {
                String label = sc.name().charAt(0) + sc.name().substring(1).toLowerCase(Locale.ROOT);
                if (sc == UnicodeScript.HAN) label = "Chinese characters";
                toggle(lang, label, strings("original").contains(sc.name()),
                        on -> member("original", sc.name(), on));
            }
        }

        LinearLayout emoji = ui.card(body);
        ui.title(emoji, "Emoji");
        toggle(emoji, "Write rare emoji as words, like [fire]", prefs.getBoolean("emoji", true),
                on -> {
            prefs.edit().putBoolean("emoji", on).apply();
            scroll.post(this::render);   // so the preview follows
        });
        ui.text(emoji, "Faces are always kept. Also keep these:", 14, ui.muted);
        EditText keep = field(emoji, prefs.getString("keep", Translit.DEFAULT_KEEP),
                s -> prefs.edit().putString("keep", s).apply());
        keep.setContentDescription("Emoji to keep");
        ui.button(emoji, "Send untouched emoji to the watch", false, v -> send(true, "Emoji test",
                "😂 👍🏽 ❤️ 🔥 🎉 🤣 🥰 ✅ 🇬🇪"));

        LinearLayout phone = ui.card(body);
        ui.title(phone, "On this phone");
        toggle(phone, "Clear each copy after 10 seconds", prefs.getBoolean("clear", true),
                on -> prefs.edit().putBoolean("clear", on).apply());
        ui.text(phone, "Your own notifications stay. If copies also vanish from the watch, "
                + "switch this off.", 14, ui.muted);

        ui.button(body, "Show the tutorial again", false, v -> { page = 0; show(GUIDE); });
        TextView version = ui.text(body, version(), 13, ui.muted);
        version.setGravity(Gravity.CENTER);
        version.setTextIsSelectable(true);     // testers can copy it into a report
    }

    private void preset(Set<String> original) {
        prefs.edit().putStringSet("original", new HashSet<>(original)).apply();
        render();
    }

    private String version() {
        try {
            android.content.pm.PackageInfo i = getPackageManager().getPackageInfo(getPackageName(), 0);
            return "Version " + i.versionName + " (" + i.getLongVersionCode() + ") · Android "
                    + Build.VERSION.RELEASE;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    /** One line of the checklist: a mark, what it is, and the button that does it. */
    private void step(LinearLayout into, boolean done, int number, String label,
            String detail, String action, View.OnClickListener l) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, ui.dp(6), 0, ui.dp(6));
        into.addView(row);
        TextView mark = new TextView(this);
        mark.setText(done ? "✓" : String.valueOf(number));
        mark.setGravity(Gravity.CENTER);
        mark.setTextColor(done ? ui.card : ui.muted);
        mark.setBackground(ui.round(done ? ui.ok : ui.background, 16));
        mark.setContentDescription(done ? "Done" : "To do");
        row.addView(mark, ui.dp(32), ui.dp(32));
        LinearLayout words = ui.column();
        words.setPadding(ui.dp(12), 0, ui.dp(8), 0);
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        ui.text(words, label, 16, ui.text);
        if (detail != null) ui.text(words, detail, 13, ui.muted).setPadding(0, 0, 0, 0);
        // finished permissions need no button
        if (!done || number > 2) {
            TextView b = ui.button(row, action, !done, l);
            b.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        }
    }

    private void preview(LinearLayout body) {
        LinearLayout card = ui.card(body);
        ui.title(card, "Try it");
        ui.text(card, "Type anything to see what the watch will get.", 14, ui.muted);
        TextView[] result = new TextView[1];
        EditText input = field(card, prefs.getString("sample", "გამარჯობა! როგორ ხარ? 🔥"), s -> {
            prefs.edit().putString("sample", s).apply();
            if (result[0] != null) result[0].setText(Translit.apply(s, prefs));
        });
        input.setContentDescription("Sample text");
        result[0] = ui.text(card, Translit.apply(input.getText(), prefs), 18, ui.accent);
        ui.button(card, "Send to watch", true, v ->
                send(false, "Test", input.getText().toString()));
        ui.button(card, "Send original, without converting", false, v ->
                send(true, "Test", input.getText().toString()));
    }

    private void askToPost() {
        if (Build.VERSION.SDK_INT >= 33 && !prefs.getBoolean("asked", false)) {
            prefs.edit().putBoolean("asked", true).apply();
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        } else {     // Android stops asking after a refusal: go to the settings
            startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
        }
    }

    private void send(boolean raw, String title, String text) {
        if (!getSystemService(NotificationManager.class).areNotificationsEnabled()) {
            Toast.makeText(this, "Allow notifications first (step 1)", Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, "Sending in 5 seconds: lock your phone", Toast.LENGTH_LONG).show();
        Context app = getApplicationContext();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (raw) Mirror.raw(app, "test-raw", title, text);
            else Mirror.post(app, "test", title, text, null);
        }, 5000);
    }

    // ---- app list

    private void apps(LinearLayout body) {
        ui.button(body, "← Done", false, v -> show(HOME))
                .setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        ui.title(body, "Apps to copy").setTextSize(26);
        LinearLayout list = ui.column();
        EditText search = field(body, "", null);
        search.setHint("Search apps");

        PackageManager pm = getPackageManager();
        Set<String> seen = strings("seen");
        String sms = Telephony.Sms.getDefaultSmsPackage(this);
        Set<String> mail = handlers(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")));
        Set<String> web = handlers(new Intent(Intent.ACTION_VIEW, Uri.parse("http://"))
                .addCategory(Intent.CATEGORY_BROWSABLE));
        List<TreeMap<String, ResolveInfo>> groups = new ArrayList<>();
        for (int i = 0; i < GROUPS.length; i++) groups.add(new TreeMap<>());
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : pm.queryIntentActivities(launcher, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            String label = r.loadLabel(pm).toString().toLowerCase(Locale.ROOT);
            int group = MESSENGERS.contains(pkg) || pkg.equals(sms) ? 0
                    : mail.contains(pkg) ? 1
                    : MONEY.matcher(pkg.toLowerCase(Locale.ROOT)).find()
                            || MONEY.matcher(label).find() ? 2
                    : web.contains(pkg) ? 3
                    : seen.contains(pkg) ? 0     // sends messages, though we didn't know it
                    : 4;
            groups.get(group).put(label + " " + pkg, r);
        }

        ui.text(body, "\"Hide message text\" sends only the title, such as the sender.",
                14, ui.muted);
        body.addView(list);
        List<View> headers = new ArrayList<>(), rows = new ArrayList<>();
        for (int i = 0; i < GROUPS.length; i++)
            section(list, GROUPS[i], groups.get(i), i < GROUPS.length - 1, headers, rows);
        search.addTextChangedListener(watcher(q -> {
            String needle = q.toLowerCase(Locale.ROOT).trim();
            for (View row : rows) row.setVisibility(
                    ((String) row.getTag()).contains(needle) ? View.VISIBLE : View.GONE);
            for (View h : headers) h.setVisibility(needle.isEmpty() ? View.VISIBLE : View.GONE);
        }));
    }

    private Set<String> handlers(Intent intent) {
        Set<String> packages = new HashSet<>();
        for (ResolveInfo r : getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_ALL))
            packages.add(r.activityInfo.packageName);
        return packages;
    }

    /** A heading, a switch for the whole group, and one for each app. */
    private void section(LinearLayout list, String name, Map<String, ResolveInfo> apps,
            boolean selectable, List<View> headers, List<View> rows) {
        if (apps.isEmpty()) return;
        headers.add(ui.title(list, name + " (" + apps.size() + ")"));
        PackageManager pm = getPackageManager();
        Set<String> chosen = strings("apps");
        List<Switch> members = new ArrayList<>();
        if (selectable) {
            boolean every = true;
            for (ResolveInfo r : apps.values()) every &= chosen.contains(r.activityInfo.packageName);
            TextView all = ui.button(list, every ? "Clear all" : "Select all", false, null);
            all.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
            all.setContentDescription((every ? "Clear all " : "Select all ") + name);
            all.setOnClickListener(v -> {
                boolean on = !"Clear all".contentEquals(all.getText());
                for (Switch s : members) s.setChecked(on);
                all.setText(on ? "Clear all" : "Select all");
                all.setContentDescription(all.getText() + " " + name);
            });
            headers.add(all);
        }
        for (ResolveInfo r : apps.values()) {
            String pkg = r.activityInfo.packageName, label = r.loadLabel(pm).toString();
            LinearLayout row = ui.column();
            list.addView(row);
            CheckBox hide = new CheckBox(this);
            Switch s = toggle(row, label, chosen.contains(pkg), on -> {
                member("apps", pkg, on);
                hide.setVisibility(on ? View.VISIBLE : View.GONE);
            });
            hide.setText("Hide message text");
            hide.setTextColor(ui.muted);
            hide.setContentDescription("Hide message text of " + label);
            hide.setChecked(strings("private").contains(pkg));
            hide.setVisibility(chosen.contains(pkg) ? View.VISIBLE : View.GONE);
            hide.setOnCheckedChangeListener((b, on) -> member("private", pkg, on));
            LinearLayout.LayoutParams indent = new LinearLayout.LayoutParams(-2, -2);
            indent.setMarginStart(ui.dp(46));
            row.addView(hide, indent);
            Drawable icon = r.loadIcon(pm);
            icon.setBounds(0, 0, ui.dp(36), ui.dp(36));
            s.setCompoundDrawables(icon, null, null, null);
            s.setCompoundDrawablePadding(ui.dp(14));
            row.setTag(label.toLowerCase(Locale.ROOT));
            members.add(s);
            rows.add(row);
        }
    }

    // ---- small parts

    private interface OnText { void set(String s); }
    private interface OnSwitch { void set(boolean on); }

    private Switch toggle(LinearLayout into, String label, boolean on, OnSwitch change) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(16);
        s.setTextColor(ui.text);
        s.setMinHeight(ui.dp(52));
        s.setChecked(on);
        s.setOnCheckedChangeListener((b, v) -> change.set(v));
        into.addView(s, new LinearLayout.LayoutParams(-1, -2));
        return s;
    }

    private EditText field(LinearLayout into, String value, OnText change) {
        EditText e = new EditText(this);
        e.setText(value);
        e.setTextColor(ui.text);
        e.setHintTextColor(ui.muted);
        into.addView(e, new LinearLayout.LayoutParams(-1, -2));
        if (change != null) e.addTextChangedListener(watcher(change));
        return e;
    }

    private TextWatcher watcher(OnText change) {
        return new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) { change.set(s.toString()); }
        };
    }

    /** A copy: the set SharedPreferences hands out must not be changed. */
    private Set<String> strings(String key) {
        return new HashSet<>(prefs.getStringSet(key, new HashSet<>()));
    }

    private void member(String key, String value, boolean in) {
        Set<String> set = strings(key);
        if (in) set.add(value); else set.remove(value);
        prefs.edit().putStringSet(key, set).apply();
        // the preview depends on these
        if (screen == HOME) scroll.post(this::render);
    }
}
