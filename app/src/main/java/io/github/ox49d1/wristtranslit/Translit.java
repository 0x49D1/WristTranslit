package io.github.ox49d1.wristtranslit;

import android.content.SharedPreferences;
import android.icu.lang.UCharacter;
import android.icu.text.Transliterator;
import java.lang.Character.UnicodeScript;
import java.util.*;
import java.util.regex.Pattern;

/** Rewrites what the watch can't draw: other scripts into Latin, rare emoji into words. */
final class Translit {
    /** Scripts that can be exempted, for watches that draw them. */
    static final UnicodeScript[] SCRIPTS = {
        UnicodeScript.CYRILLIC, UnicodeScript.GREEK, UnicodeScript.HAN, UnicodeScript.HIRAGANA,
        UnicodeScript.KATAKANA, UnicodeScript.HANGUL, UnicodeScript.THAI,
        UnicodeScript.HEBREW, UnicodeScript.ARABIC
    };
    static final String DEFAULT_KEEP = "\uD83D\uDC4D\uD83D\uDC4E\u2764";

    // Georgian as people type it: U+10D0 to U+10F0, without the apostrophes, ფ as f
    private static final String[] GEORGIAN = {
        "a", "b", "g", "d", "e", "v", "z", "t", "i", "k", "l", "m", "n", "o", "p", "zh", "r",
        "s", "t", "u", "f", "k", "gh", "q", "sh", "ch", "ts", "dz", "ts", "ch", "kh", "j", "h"
    };

    private static Transliterator any;

    /** Web addresses, leaving the punctuation that ends the sentence. */
    private static final Pattern LINK = Pattern.compile(
            "(?i)\\b(?:https?://|www\\.)[^\\s<>\"]*[^\\s<>\".,;:!?)\\]}']");

    static String apply(CharSequence in, SharedPreferences p) {
        if (in == null) return "";
        // a tracking link can fill several watch screens
        String text = latin(LINK.matcher(in).replaceAll("[link]"), p.getStringSet("original", new HashSet<>()));
        // Azerbaijani is Latin already, but few watch fonts have this letter
        text = text.replace('\u0259', 'e').replace('\u018F', 'E');
        return p.getBoolean("emoji", true) ? emoji(text, p.getString("keep", DEFAULT_KEEP)) : text;
    }

    /** Every script but Latin and the exempted ones becomes Latin. */
    private static String latin(String s, Set<String> original) {
        StringBuilder out = new StringBuilder(), run = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int c = s.codePointAt(i);
            i += Character.charCount(c);
            UnicodeScript sc = UnicodeScript.of(c);
            boolean convert = sc == UnicodeScript.INHERITED ? run.length() > 0   // accents, vowel marks
                    : sc != UnicodeScript.LATIN && sc != UnicodeScript.COMMON
                            && sc != UnicodeScript.UNKNOWN && !original.contains(sc.name());
            if (convert && sc == UnicodeScript.GEORGIAN) {
                // our own table: ICU's spelling isn't how people type Georgian
                int n = c >= 0x1C90 && c <= 0x1CB0 ? c - 0x1C90 : c - 0x10D0;
                if (n >= 0 && n < GEORGIAN.length) { flush(out, run); out.append(GEORGIAN[n]); continue; }
            }
            String extra = convert && sc == UnicodeScript.ARABIC ? persianOrUrdu(c) : null;
            if (extra != null) { flush(out, run); out.append(extra); continue; }
            if (convert) run.appendCodePoint(c);
            else { flush(out, run); out.appendCodePoint(punctuation(c, original)); }
        }
        flush(out, run);
        return out.toString();
    }

    /** Letters Persian and Urdu add to Arabic, spelled as people type them. */
    private static String persianOrUrdu(int c) {
        switch (c) {
            case 0x067E: return "p";
            case 0x0686: return "ch";
            case 0x0698: return "zh";
            case 0x06AF: return "g";
            case 0x06A9: return "k";
            case 0x06CC: return "y";
            case 0x0679: return "t";
            case 0x0688: return "d";
            case 0x0691: return "r";
            case 0x06BA: return "n";
            case 0x06BE: case 0x06C1: return "h";
            case 0x06D2: return "e";
            default: return null;
        }
    }

    /** Marks Unicode files under no script, that a watch without the script can't draw either. */
    private static int punctuation(int c, Set<String> original) {
        boolean arabic = !original.contains("ARABIC");
        switch (c) {
            case 0x060C: return arabic ? ',' : c;
            case 0x061B: return arabic ? ';' : c;
            case 0x061F: return arabic ? '?' : c;
            case 0x06D4: return arabic ? '.' : c;
            case 0x0589:                              // Armenian full stop
            case 0x0964: case 0x0965:                 // danda, shared by Indian scripts
            case 0x10FB: return '.';                  // Georgian paragraph mark
            default: return c;
        }
    }

    private static void flush(StringBuilder out, StringBuilder run) {
        if (run.length() == 0) return;
        if (any == null) any = Transliterator.getInstance("Any-Latin; Latin-ASCII");
        out.append(any.transliterate(run.toString()));
        run.setLength(0);
    }

    /** Emoji faces and the ones in keep stay; the rest are named, like [fire]. */
    private static String emoji(String s, String keep) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int c = s.codePointAt(i);
            i += Character.charCount(c);
            // skin tones, variation selectors and joiners draw as boxes
            if (c == 0xFE0F || c == 0x200D || c == 0x20E3 || (c >= 0x1F3FB && c <= 0x1F3FF)
                    || (c >= 0xE0000 && c <= 0xE007F)) continue;
            if (c >= 0x1F1E6 && c <= 0x1F1FF) {          // flag letters
                out.append((char) ('A' + c - 0x1F1E6));
                continue;
            }
            boolean emoji = c >= 0x1F000 || (c >= 0x2600 && c <= 0x27BF) || (c >= 0x2B00 && c <= 0x2BFF);
            boolean face = c >= 0x1F600 && c <= 0x1F64F;
            String name = emoji && !face && keep.indexOf(c) < 0 ? UCharacter.getName(c) : null;
            if (name != null) out.append('[').append(name.toLowerCase(Locale.ROOT)).append(']');
            else out.appendCodePoint(c);
        }
        return out.toString();
    }
}
