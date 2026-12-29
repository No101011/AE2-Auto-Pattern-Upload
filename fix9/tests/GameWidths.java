package com.gali.ae2_auto_pattern_upload.client.gui;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.zip.ZipFile;
import net.minecraft.client.gui.FontRenderer;

/** Test only. Use the local client JAR's vanilla 1.7.10 character metrics. */
final class GameWidths extends FontRenderer {
    private final int[] widths = new int[65536];

    GameWidths(String path, boolean unicode) throws Exception {
        super(9);
        try (ZipFile mc = new ZipFile(path)) {
            java.io.DataInputStream input = new java.io.DataInputStream(mc.getInputStream(mc.getEntry("assets/minecraft/font/glyph_sizes.bin")));
            for (int i = 0; i < widths.length; ++i) {
                int b = input.readUnsignedByte();
                if (b == 0) continue;
                int left = b >>> 4, right = b & 15;
                widths[i] = right > 7 ? 9 : (right + 1 - left) / 2 + 1;
            }
            if (!unicode) {
                BufferedImage img = ImageIO.read(mc.getInputStream(mc.getEntry("assets/minecraft/textures/font/ascii.png")));
                if (img.getWidth() != 128 || img.getHeight() != 128) throw new AssertionError();
                for (int cp = 33; cp < 127; cp++) {
                    int right = -1;
                    for (int i = 0; i < 8; i++) for (int j = 0; j < 8; j++)
                        if ((img.getRGB(cp % 16 * 8 + i, cp / 16 * 8 + j) >>> 24) != 0) right = i;
                    widths[cp] = right + 2;
                }
            }
            widths[32] = 4;
        }
    }

    @Override public int func_78256_a(String s) {
        int n = 0;
        boolean bold = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 167 && i + 1 < s.length()) {
                bold = s.charAt(++i) == 'l';
            } else {
                n += widths[c];
                if (bold && widths[c] > 0) n++;
            }
        }
        return n;
    }
}
