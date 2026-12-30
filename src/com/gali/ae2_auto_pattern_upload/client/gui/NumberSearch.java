package com.gali.ae2_auto_pattern_upload.client.gui;

import java.text.Normalizer;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Constrain the original text/alias/pinyin search before it erases punctuation. */
public final class NumberSearch {
    private static final Pattern COLOR = Pattern.compile("(?i)§[0-9a-fklmnor]");
    private static final Pattern LIST = Pattern.compile("[0-9]++(?:\\s*+,\\s*+[0-9]++)*+");
    private static final Pattern SPACE = Pattern.compile("\\s+");
    private NumberSearch() {}

    private static String clean(String s) {
        if (s.indexOf('§') >= 0) s = COLOR.matcher(s).replaceAll("");
        return Normalizer.normalize(s, Normalizer.Form.NFKC).replace('、', ',');
    }

    private static String numbers(Matcher m) {
        // Guard both ends: 0,13 is neither 013 nor 0,1,3 nor 0,130.
        return "," + SPACE.matcher(m.group()).replaceAll("") + ",";
    }

    private static boolean matches(String name, String[] lists) {
        if (name == null) return false;
        Matcher values = LIST.matcher(clean(name));
        for (String list : lists) {
            do {
                if (!values.find()) return false;
            } while (!numbers(values).contains(list));
        }
        return true;
    }

    public static boolean allows(String query, String name, Set<String> aliases) {
        if (query == null || query.isEmpty()) return true;
        Matcher m = LIST.matcher(clean(query));
        if (!m.find()) return true;
        java.util.ArrayList<String> parts = new java.util.ArrayList<>();
        do { parts.add(numbers(m)); } while (m.find());
        String[] lists = parts.toArray(new String[parts.size()]);
        if (matches(name, lists)) return true;
        if (aliases != null) {
            for (String alias : aliases)
                if (alias != null && !alias.equals(name) && matches(alias, lists)) return true;
        }
        return false;
    }
}
