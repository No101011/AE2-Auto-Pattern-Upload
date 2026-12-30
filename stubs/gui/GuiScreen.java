package net.minecraft.client.gui;
public class GuiScreen {
    protected net.minecraft.client.Minecraft field_146297_k;
    public int field_146294_l,field_146295_m;
    public java.util.List<GuiButton> field_146292_n=new java.util.ArrayList<>();
    public FontRenderer field_146289_q;
    public void func_146276_q_(){}
    public void func_73863_a(int x,int y,float time){
        for(GuiButton b:field_146292_n)b.func_146112_a(null,x,y);
    }
    protected void func_73864_a(int x,int y,int b){}
}
