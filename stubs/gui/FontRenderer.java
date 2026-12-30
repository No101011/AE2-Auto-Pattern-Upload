package net.minecraft.client.gui;

public class FontRenderer {
    private final int wide;
    public FontRenderer(int wide) { this.wide = wide; }
    public int func_78256_a(String s) {
        int w = 0;
        boolean bold = false;
        for (int i = 0; i < s.length();) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == 167 && i < s.length()) {
                bold = s.charAt(i++) == 'l';
                continue;
            }
            w += cp > 127 ? wide : cp == ' ' ? 4 : "il.,!".indexOf(cp) >= 0 ? 2 : 6;
            if (bold) w++;
        }
        return w;
    }

    public java.util.List<String> rendered=new java.util.ArrayList<>();
    public int func_78261_a(String s,int x,int y,int c){
        rendered.add(x+" "+y+" "+s);
        return x+func_78256_a(s);
    }
}
