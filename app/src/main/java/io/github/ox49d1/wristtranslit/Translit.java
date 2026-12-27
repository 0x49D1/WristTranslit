package io.github.ox49d1.wristtranslit;

import android.content.SharedPreferences;
import android.icu.lang.UCharacter;
import android.icu.text.Transliterator;
import java.lang.Character.UnicodeScript;
import java.util.*;

/** Rewrites what the watch can't draw: other scripts into Latin, rare emoji into words. */
final class Translit {
    /** Scripts that can be exempted, for watches that draw them. */
    static final UnicodeScript[] SCRIPTS = {
        UnicodeScript.CYRILLIC, UnicodeScript.GREEK, UnicodeScript.HAN, UnicodeScript.HIRAGANA,
        UnicodeScript.KATAKANA, UnicodeScript.HANGUL, UnicodeScript.THAI,
        UnicodeScript.HEBREW, UnicodeScript.ARABIC
    };
    static final String DEFAULT_KEEP = "\uD83D\uDC4D\uD83D\uDC4E\u2764";

    // Georgian as people type it: U+10D0 to U+10F0, without the apostrophes
    private static final String[] GEORGIAN = {
        "a", "b", "g", "d", "e", "v", "z", "t", "i", "k", "l", "m", "n", "o", "p", "zh", "r",
        "s", "t", "u", "p", "k", "gh", "q", "sh", "ch", "ts", "dz", "ts", "ch", "kh", "j", "h"
    };

    static String apply(CharSequence in, SharedPreferences p) {
        if (in == null) return "";
        String text = latin(in.toString(), p.getStringSet("original", new HashSet<>()));
        return p.getBoolean("emoji", true) ? emoji(text, p.getString("keep", DEFAULT_KEEP)) : text;
    }

    /** Every script but Latin and the exempted ones becomes Latin. */
    private static String latin(String s, Set<String> original) {
        Transliterator any = Transliterator.getInstance("Any-Latin; Latin-ASCII");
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
                if (n >= 0 && n < GEORGIAN.length) { flush(out, run, any); out.append(GEORGIAN[n]); continue; }
            }
            if (convert) run.appendCodePoint(c);
            else { flush(out, run, any); out.appendCodePoint(punctuation(c, original)); }
        }
        flush(out, run, any);
        return out.toString();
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

    private static void flush(StringBuilder out, StringBuilder run, Transliterator any) {
        if (run.length() == 0) return;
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
