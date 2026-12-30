package net.minecraft.client.gui;

public class GuiButton {
    public int field_146128_h, field_146129_i, field_146127_k;
    protected int field_146120_f, field_146121_g;
    public boolean field_146125_m = true, field_146124_l = true;
    public String field_146126_j;
    public GuiButton(int id, int x, int y, int w, int h, String s) {
        field_146127_k = id;
        field_146128_h = x;
        field_146129_i = y;
        field_146120_f = w;
        field_146121_g = h;
        field_146126_j = s;
    }

    protected boolean field_146123_n;
    protected static void func_73734_a(int a,int b,int c,int d,int color){}
    public void func_146112_a(net.minecraft.client.Minecraft m,int x,int y){}
    public int w(){return field_146120_f;}
    public int h(){return field_146121_g;}
}
