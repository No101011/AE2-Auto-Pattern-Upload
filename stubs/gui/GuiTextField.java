package net.minecraft.client.gui;
public class GuiTextField {
    public int field_146209_f,field_146210_g,field_146218_h,field_146219_i;
    private String value="";
    public GuiTextField(FontRenderer f,int x,int y,int w,int h){
        if(w<1)throw new AssertionError("field width");
        field_146209_f=x;field_146210_g=y;field_146218_h=w;field_146219_i=h;
    }
    public void func_146194_f(){}
    public void func_146203_f(int max){}
    public void func_146180_a(String s){value=s;}
    public String func_146179_b(){return value;}
    public void func_146178_a(){}
    public void func_146192_a(int x,int y,int b){}
}
