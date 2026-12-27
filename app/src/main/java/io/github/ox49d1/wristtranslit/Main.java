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

    private static final int[] GROUPS = {
        R.string.group_messaging, R.string.group_email, R.string.group_money,
        R.string.group_browsers, R.string.group_other
    };

    /** Android has no category for banks: go by words in the package or name. */
    private static final Pattern MONEY = Pattern.compile(
            "bank|ბანკ|банк|wallet|paypal|paysera|revolut|transferwise|binance"
            + "|(^|[. _])(pay|tbc|bog|wise)([. _]|$)|walletnfcrel|paisa");

    /** From Garmin's language list for watches released since 2022: no Georgian. */
    private static final Set<String> GARMIN_DRAWS = new HashSet<>(Arrays.asList(
            "CYRILLIC", "GREEK", "HEBREW", "ARABIC", "HAN", "HIRAGANA", "KATAKANA", "HANGUL", "THAI"));

    /** Emoji, title and body of each tutorial page. */
    private static final Object[][] PAGES = {
        {"⌚", R.string.intro_title, R.string.intro_text},
        {"🔐", R.string.why_title, R.string.why_text},
        {"🔔", R.string.on_title, R.string.on_text},
        {"💬", R.string.apps_page_title, R.string.apps_page_text},
        {"✅", R.string.watch_page_title, R.string.watch_page_text},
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
        Object[] p = PAGES[page];
        String words = getString((int) p[2]);
        body.setGravity(Gravity.CENTER_VERTICAL);
        ui.text(body, (String) p[0], 56, ui.text).setGravity(Gravity.CENTER);
        TextView title = ui.title(body, getString((int) p[1]));
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        TextView text = ui.text(body, words, 16, ui.muted);
        // lists and steps read better from the left
        text.setGravity(words.contains("\n• ") || words.startsWith("1.") ? Gravity.START : Gravity.CENTER);
        text.setLineSpacing(0, 1.15f);
        text.setPadding(ui.dp(8), ui.dp(16), ui.dp(8), 0);
        if ((int) p[1] == R.string.on_title) permissions(body);
        if (page == 0) languageButton(body);

        LinearLayout foot = ui.column();
        foot.setPadding(ui.dp(24), 0, ui.dp(24), ui.dp(16));
        root.addView(foot);
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < PAGES.length; i++) dots.append(i == page ? "● " : "○ ");
        TextView d = ui.text(foot, dots.toString().trim(), 14, ui.accent);
        d.setGravity(Gravity.CENTER);
        d.setContentDescription(getString(R.string.page_of, page + 1, PAGES.length));
        boolean last = page == PAGES.length - 1;
        ui.button(foot, getString(last ? R.string.start : R.string.next), true, v -> {
            if (!last) { page++; render(); }
            else finishGuide();
        });
        ui.button(foot, getString(R.string.skip), false, v -> finishGuide())
                .setVisibility(last ? View.INVISIBLE : View.VISIBLE);
    }

    /** The buttons of the "Turn it on" page; each shows a tick once done. */
    private void permissions(LinearLayout body) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        boolean posts = nm.areNotificationsEnabled();
        boolean reads = nm.isNotificationListenerAccessGranted(new ComponentName(this, Listener.class));
        ui.button(body, getString(posts ? R.string.posts_done : R.string.posts_do), !posts,
                v -> askToPost());
        ui.button(body, getString(reads ? R.string.reads_done : R.string.reads_do), !reads,
                v -> openListenerSettings());
        if (!reads) ui.button(body, getString(R.string.restricted), false, v -> openAppInfo());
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

        ui.text(body, done == 4 ? getString(R.string.ready)
                : getString(R.string.progress, done), 15, done == 4 ? ui.ok : ui.muted)
                .setPadding(0, 0, 0, ui.dp(12));

        LinearLayout setup = ui.card(body);
        if (done == 4 && !showSteps) {
            ui.button(setup, getString(R.string.show_steps), false, v -> { showSteps = true; render(); });
        } else {
        step(setup, posts, 1, getString(R.string.step_posts), null, getString(R.string.allow), v -> askToPost());
        step(setup, reads, 2, getString(R.string.step_reads), null, getString(R.string.allow), v -> openListenerSettings());
        if (!reads) ui.button(setup, getString(R.string.greyed), false, v -> openAppInfo());
        step(setup, chosen > 0, 3, getString(R.string.step_apps),
                chosen == 0 ? getString(R.string.none_chosen) : getString(R.string.chosen, chosen),
                getString(chosen == 0 ? R.string.choose : R.string.change), v -> show(APPS));
        step(setup, watch, 4, getString(R.string.step_watch),
                getString(R.string.step_watch_detail),
                getString(watch ? R.string.undo : R.string.did_it), v -> {
                    prefs.edit().putBoolean("watch", !watch).apply();
                    render();
                });
        }

        preview(body);

        LinearLayout lang = ui.card(body);
        ui.title(lang, getString(R.string.languages));
        boolean coros = strings("original").equals(COROS_DRAWS);
        boolean suunto = strings("original").equals(SUUNTO_DRAWS);
        boolean garmin = strings("original").equals(GARMIN_DRAWS);
        boolean all = strings("original").isEmpty();
        ui.text(lang, getString(R.string.pick_watch),
                14, ui.muted);
        ui.button(lang, (coros ? "✓ " : "") + "COROS", coros, v -> preset(COROS_DRAWS));
        ui.button(lang, (garmin ? "✓ " : "") + "Garmin", garmin,
                v -> preset(GARMIN_DRAWS));
        ui.button(lang, (suunto ? "✓ " : "") + "Suunto", suunto, v -> preset(SUUNTO_DRAWS));
        ui.button(lang, (all ? "✓ " : "") + getString(R.string.other_watch), all,
                v -> preset(new HashSet<>()));
        ui.button(lang, getString(R.string.test_watch), false, v -> send(true, getString(R.string.watch_test),
                "RU Привет\nEL Γειά\nZH 你好\nJA こんにちは\nKO 안녕\nTH สวัสดี\nHE שלום\nAR مرحبا\nKA გამარჯობა"));
        boolean custom = !coros && !suunto && !all && !strings("original").equals(GARMIN_DRAWS);
        ui.button(lang, getString(showKeep ? R.string.hide_languages
                : custom ? R.string.adjust_custom : R.string.adjust), false,
                v -> { showKeep = !showKeep; render(); });
        if (showKeep) {
            ui.text(lang, getString(R.string.adjust_text),
                    14, ui.muted);
            for (UnicodeScript sc : Translit.SCRIPTS) {
                String label = scriptName(sc);
                toggle(lang, label, strings("original").contains(sc.name()),
                        on -> member("original", sc.name(), on));
            }
        }

        toggle(lang, getString(R.string.schwa), prefs.getBoolean("schwa", true), on -> {
            prefs.edit().putBoolean("schwa", on).apply();
            scroll.post(this::render);
        });

        LinearLayout emoji = ui.card(body);
        ui.title(emoji, getString(R.string.emoji));
        toggle(emoji, getString(R.string.emoji_words), prefs.getBoolean("emoji", true),
                on -> {
            prefs.edit().putBoolean("emoji", on).apply();
            scroll.post(this::render);   // so the preview follows
        });
        ui.text(emoji, getString(R.string.emoji_keep_text), 14, ui.muted);
        EditText keep = field(emoji, prefs.getString("keep", Translit.DEFAULT_KEEP),
                s -> prefs.edit().putString("keep", s).apply());
        keep.setContentDescription(getString(R.string.emoji_keep));
        ui.button(emoji, getString(R.string.emoji_send), false, v -> send(true, getString(R.string.emoji_test),
                "😂 👍🏽 ❤️ 🔥 🎉 🤣 🥰 ✅ 🇬🇪"));

        LinearLayout phone = ui.card(body);
        ui.title(phone, getString(R.string.on_phone));
        toggle(phone, getString(R.string.clear), prefs.getBoolean("clear", true),
                on -> prefs.edit().putBoolean("clear", on).apply());
        ui.text(phone, getString(R.string.clear_text), 14, ui.muted);

        languageButton(body);
        ui.button(body, getString(R.string.tutorial_again), false, v -> { page = 0; show(GUIDE); });
        TextView version = ui.text(body, version(), 13, ui.muted);
        version.setGravity(Gravity.CENTER);
        version.setTextIsSelectable(true);     // testers can copy it into a report
    }

    /** Android 13 can set a language for one app; earlier ones follow the phone's. */
    private void languageButton(LinearLayout into) {
        if (Build.VERSION.SDK_INT >= 33) ui.button(into, getString(R.string.language_button)
                + " · " + getResources().getConfiguration().getLocales().get(0).getDisplayLanguage(
                        getResources().getConfiguration().getLocales().get(0)), false,
                v -> startActivity(new Intent(Settings.ACTION_APP_LOCALE_SETTINGS,
                        Uri.parse("package:" + getPackageName()))));
    }

    private String scriptName(UnicodeScript sc) {
        switch (sc) {
            case CYRILLIC: return getString(R.string.script_cyrillic);
            case GREEK: return getString(R.string.script_greek);
            case HAN: return getString(R.string.script_han);
            case HIRAGANA: return getString(R.string.script_hiragana);
            case KATAKANA: return getString(R.string.script_katakana);
            case HANGUL: return getString(R.string.script_hangul);
            case THAI: return getString(R.string.script_thai);
            case HEBREW: return getString(R.string.script_hebrew);
            case ARABIC: return getString(R.string.script_arabic);
            default: return sc.name();
        }
    }

    private void preset(Set<String> original) {
        prefs.edit().putStringSet("original", new HashSet<>(original)).apply();
        render();
    }

    private String version() {
        try {
            android.content.pm.PackageInfo i = getPackageManager().getPackageInfo(getPackageName(), 0);
            return getString(R.string.version, i.versionName, i.getLongVersionCode(),
                    Build.VERSION.RELEASE);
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
        mark.setContentDescription(getString(done ? R.string.done_mark : R.string.todo_mark));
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
        ui.title(card, getString(R.string.try_it));
        ui.text(card, getString(R.string.try_text), 14, ui.muted);
        TextView[] result = new TextView[1];
        EditText input = field(card, prefs.getString("sample", "გამარჯობა! როგორ ხარ? 🔥"), s -> {
            prefs.edit().putString("sample", s).apply();
            if (result[0] != null) result[0].setText(Translit.apply(s, prefs));
        });
        input.setContentDescription(getString(R.string.sample));
        result[0] = ui.text(card, Translit.apply(input.getText(), prefs), 18, ui.accent);
        ui.button(card, getString(R.string.send), true, v ->
                send(false, getString(R.string.test), input.getText().toString()));
        ui.button(card, getString(R.string.send_raw), false, v ->
                send(true, getString(R.string.test), input.getText().toString()));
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
            Toast.makeText(this, R.string.allow_first, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, R.string.sending, Toast.LENGTH_LONG).show();
        Context app = getApplicationContext();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (raw) Mirror.raw(app, "test-raw", title, text);
            else Mirror.post(app, "test", title, text, null);
        }, 5000);
    }

    // ---- app list

    private void apps(LinearLayout body) {
        ui.button(body, getString(R.string.back), false, v -> show(HOME))
                .setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        ui.title(body, getString(R.string.apps_title)).setTextSize(26);
        LinearLayout list = ui.column();
        EditText search = field(body, "", null);
        search.setHint(R.string.search);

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

        ui.text(body, getString(R.string.hide_note),
                14, ui.muted);
        body.addView(list);
        List<View> headers = new ArrayList<>(), rows = new ArrayList<>();
        for (int i = 0; i < GROUPS.length; i++)
            section(list, getString(GROUPS[i]), groups.get(i), i < GROUPS.length - 1, headers, rows);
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
            TextView all = ui.button(list, getString(every ? R.string.clear_all : R.string.select_all), false, null);
            all.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
            all.setContentDescription(all.getText() + " " + name);
            all.setOnClickListener(v -> {
                boolean on = !getString(R.string.clear_all).contentEquals(all.getText());
                for (Switch s : members) s.setChecked(on);
                all.setText(on ? R.string.clear_all : R.string.select_all);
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
            hide.setText(R.string.hide_text);
            hide.setTextColor(ui.muted);
            hide.setContentDescription(getString(R.string.hide_text_of, label));
            hide.setChecked(strings("private").contains(pkg));
            hide.setVisibility(chosen.contains(pkg) ? View.VISIBLE : View.GONE);
            hide.setOnCheckedChangeListener((b, on) -> member("private", pkg, on));
            LinearLayout.LayoutParams indent = new LinearLayout.LayoutParams(-2, -2);
            indent.setMarginStart(ui.dp(46));
            row.addView(hide, indent);
            Drawable icon = r.loadIcon(pm);
            icon.setBounds(0, 0, ui.dp(36), ui.dp(36));
            s.setCompoundDrawablesRelative(icon, null, null, null);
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
