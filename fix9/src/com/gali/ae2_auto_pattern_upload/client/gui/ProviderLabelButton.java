package com.gali.ae2_auto_pattern_upload.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;

/** Only the visible caption changes. Provider names, ids and group indices stay intact. */
public final class ProviderLabelButton extends GuiButton {
    private final String overflow;
    private final FontRenderer font;
    private int wrapWidth;
    private List<String> lines;

    public ProviderLabelButton(int id, int x, int y, int width, int height, String label, FontRenderer font) {
        super(id, x, y, width, height, fit(font, label, width - 12));
        this.font = font;
        this.overflow = label.equals(field_146126_j) ? null : label;
    }

    // Do not separate a Minecraft formatting code or a UTF-16 surrogate pair.
    private static int next(String s, int i) {
        if (s.charAt(i) == '\u00a7' && i + 1 < s.length()) return i + 2;
        return i + Character.charCount(s.codePointAt(i));
    }

    private static String fit(FontRenderer font, String label, int limit) {
        if (font.func_78256_a(label) <= limit) return label;
        int split = label.lastIndexOf(" x");
        if (split < 0) split = label.length();
        String name = label.substring(0, split);
        String tail = label.substring(split);
        String end = "..." + tail;
        if (font.func_78256_a(end) > limit) {
            if (font.func_78256_a(tail) <= limit) return tail;
            name = label;
            end = "...";
        }
        int open = name.endsWith("}") ? name.lastIndexOf('{') : -1;
        int best = 0, separator = -1;
        for (int i = 0; i < name.length();) {
            int n = next(name, i);
            String suffix = open >= 0 && n > open ? "...}" + tail : end;
            if (font.func_78256_a(name.substring(0, n) + suffix) > limit) break;
            if (open >= 0 && i > open && ",，、".indexOf(name.charAt(i)) >= 0) separator = n;
            best = n;
            i = n;
        }
        if (open >= 0 && best > open) {
            if (separator > 0 && font.func_78256_a(name.substring(0, separator) + " ...}" + tail) <= limit)
                return name.substring(0, separator) + " ...}" + tail;
            return name.substring(0, best) + "...}" + tail;
        }
        return name.substring(0, best) + end;
    }

    private List<String> wrap(int width) {
        if (width == wrapWidth && lines != null) return lines;
        List<String> result = new ArrayList<>();
        int start = 0;
        while (start < overflow.length()) {
            int stop = start, boundary = -1;
            while (stop < overflow.length()) {
                int n = next(overflow, stop);
                if (font.func_78256_a(overflow.substring(start, n)) > width) break;
                if (",，、 ".indexOf(overflow.charAt(stop)) >= 0) boundary = n;
                stop = n;
            }
            if (stop == start) stop = next(overflow, start);
            else if (stop < overflow.length() && boundary > start) stop = boundary;
            result.add(overflow.substring(start, stop));
            start = stop;
        }
        wrapWidth = width;
        lines = result;
        return result;
    }

    public static List<String> tooltip(List<?> buttons, int x, int y, int screenWidth) {
        for (Object button : buttons) {
            if (!(button instanceof ProviderLabelButton)) continue;
            ProviderLabelButton b = (ProviderLabelButton) button;
            if (b.overflow == null || !b.field_146125_m) continue;
            int dx = x - b.field_146128_h, dy = y - b.field_146129_i;
            if (dx >= 0 && dx < b.field_146120_f && dy >= 0 && dy < b.field_146121_g) {
                // Vanilla places the tooltip to the right or flips it to the left.
                int room = Math.max(screenWidth - x - 22, x - 26);
                return b.wrap(Math.max(1, Math.min(280, room)));
            }
        }
        return Collections.emptyList();
    }
}
