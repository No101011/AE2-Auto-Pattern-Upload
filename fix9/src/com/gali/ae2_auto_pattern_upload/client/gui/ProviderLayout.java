package com.gali.ae2_auto_pattern_upload.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import com.gali.ae2_auto_pattern_upload.client.gui.GuiProviderSelect.GroupEntry;

final class ProviderLayout {
    private static final String GUI="gui.ae2_auto_pattern_upload.";
    private static final int GAP=3, LINE=11, PAD=9, CARD=39;
    private final GuiProviderSelect screen;
    private final FontRenderer font;
    private final int left,top,width,bottom,countRight,slotRight;
    private final List<Row> active=new ArrayList<>();
    private final List<List<Row>> pages=new ArrayList<>();
    private final String title, nameLabel, countLabel, slotLabel, mappingLabel;
    private final int selected;

    ProviderLayout(GuiProviderSelect screen,FontRenderer font,List<GuiButton> buttons,int sw,int sh) {
        this.screen=screen;
        this.font=font;
        width=Math.min(380,sw-24);
        left=(sw-width)/2;
        top=Math.max(0,(sh-320)/2);
        bottom=sh-top-53;
        int rowTop=top+59;
        int available=bottom-rowTop-4;
        title=screen.translate("ae2_auto_pattern_upload.select_provider");
        nameLabel=screen.translate(GUI+"layout.name");
        countLabel=screen.translate(GUI+"layout.count");
        slotLabel=screen.translate(GUI+"layout.slots");
        mappingLabel=screen.translate(GUI+"mapping_label");
        int countWidth=Math.max(36,measure(countLabel)+10);
        int slotWidth=Math.max(40,measure(slotLabel)+10);
        boolean anyCard=false;
        for(GroupEntry g:screen.filtered) {
            anyCard|=card(g);
            countWidth=Math.max(countWidth,measure("×"+g.count)+10);
            slotWidth=Math.max(slotWidth,measure("("+g.totalSlots+")")+10);
        }
        slotRight=left+width-8-(anyCard?CARD:0);
        countRight=slotRight-slotWidth;
        int textWidth=countRight-countWidth-left-10;
        int maxLines=Math.max(1,(available-PAD)/LINE);
        int used=0;
        List<Row> page=new ArrayList<>();
        pages.add(page);
        for(int index=0; index<screen.filtered.size();index++) {
            GroupEntry group=screen.filtered.get(index);
            String translated=ProviderSuffixCN.display(group.name);
            boolean continuation=false;
            // Counts occupy only the title line. The detail grid can use the whole button below it.
            int detailWidth=width-(card(group)?CARD:0)-18;
            for(List<LensGrid.Line> slice:LensGrid.sections(font,translated,group.pinned,textWidth,detailWidth,maxLines)) {
                int h=PAD+LINE*slice.size();
                if(!page.isEmpty() && (page.size()==6 || used+h>available || continuation)) {
                    page=new ArrayList<>();
                    pages.add(page);
                    used=0;
                }
                page.add(new Row(index,group,slice,rowTop+used,h,continuation));
                used+=h+GAP;
                continuation=true;
            }
        }
        selected=screen.page=Math.max(0,Math.min(screen.page,pages.size()-1));
        active.addAll(pages.get(selected));
        buttons.clear();
        for(int i=0;i<active.size();i++) {
            Row row=active.get(i);
            buttons.add(new EntryButton(200+i,row));
            if(card(row.group)) {
                buttons.add(new GuiButton(300+i,left+width-35,row.y+(row.height-20)/2,35,20,
                        screen.translate(GUI+"install_card")));
            }
        }
        int mid=left+width/2;
        GuiButton prev=new GuiButton(100,mid-60,bottom,20,20,"<");
        GuiButton next=new GuiButton(101,mid+40,bottom,20,20,">");
        prev.field_146124_l=selected>0;
        next.field_146124_l=selected+1<pages.size();
        buttons.add(prev);
        buttons.add(next);
        screen.searchBox=field(screen.searchBox,left,top+22,width,screen.query);
        int formY=bottom+26;
        int x=left+width;
        int[] ids={105,104,102,103};
        String[] names={"gui.cancel",GUI+"delete",GUI+"reload",GUI+"add"};
        for(int i=0;i<ids.length;i++) {
            String caption=screen.translate(names[i]);
            int w=Math.max(width>=350?46:34,measure(caption)+10);
            x-=w;
            buttons.add(new GuiButton(ids[i],x,formY,w,20,caption));
            x-=4;
        }
        int fieldX=left+measure(mappingLabel)+6;
        String saved=screen.mappingField==null?"":screen.mappingField.func_146179_b();
        screen.mappingField=field(screen.mappingField,fieldX,formY+1,x-fieldX-3,saved);
    }

    private GuiTextField field(GuiTextField box,int x,int y,int w,String value) {
        if(box==null || box.field_146218_h!=w) {
            box=new GuiTextField(font,x,y,w,18);
            box.func_146203_f(64);
        }
        box.field_146209_f=x;
        box.field_146210_g=y;
        if(!box.func_146179_b().equals(value)) box.func_146180_a(value);
        return box;
    }

    int count(){return pages.size();}
    // The original action handler computes the provider index from the visible row ID.
    // Reject stale buttons while a search, refresh or pin change is waiting to redraw.
    int first(){
        if(active.isEmpty()) return -100;
        for(Row r:active)
            if(r.index>=screen.filtered.size() || screen.filtered.get(r.index)!=r.group) return -100;
        return active.get(0).index;
    }
    int pinAt(int x,int y,int mouse) {
        if(mouse==1 && first()>=0)
            for(Row row:active) if(row.contains(x,y)) return row.index;
        return -1;
    }
    private static boolean card(GroupEntry g){return g.totalSlots<=0 && g.canInstallCard;}
    private int measure(String s){return font.func_78256_a(s);}
    private void text(String s,int x,int y,int color){font.func_78261_a(s,x,y,color);}
    private void right(String s,int x,int y,int color){text(s,x-measure(s),y,color);}
    void draw() {
        int mid=left+width/2;
        text(title,mid-measure(title)/2,top+6,0xFFFFFF);
        screen.searchBox.func_146194_f();
        screen.mappingField.func_146194_f();
        text(mappingLabel,left,bottom+32,0xDFE7EF);
        text(nameLabel,left+9,top+46,0xD2DBE5);
        right(countLabel,countRight,top+46,0xA4D9FF);
        right(slotLabel,slotRight,top+46,0x9FE6B3);
        String page=(selected+1)+" / "+pages.size();
        text(page,mid-measure(page)/2,bottom+6,0xFFFFFF);
    }

    private final class Row {
        final int index,y,height,w;
        final GroupEntry group;
        final List<LensGrid.Line> lines;
        final boolean continuation;
        Row(int i,GroupEntry g,List<LensGrid.Line> lines,int y,int h,boolean continued) {
            index=i; group=g; this.lines=lines; this.y=y; height=h; continuation=continued;
            w=width-(card(g)?CARD:0);
        }
        boolean contains(int x,int mouseY){return x>=left && x<left+w && mouseY>=y && mouseY<y+height;}
    }

    private final class EntryButton extends GuiButton {
        private final Row row;
        EntryButton(int id,Row row) {
            super(id,ProviderLayout.this.left,row.y,row.w,row.height,"");
            this.row=row;
            field_146124_l=row.group.totalSlots>0;
        }
        @Override public void func_146112_a(Minecraft mc,int x,int y) {
            if(!field_146125_m) return;
            field_146123_n=row.contains(x,y);
            boolean hover=field_146123_n && field_146124_l;
            int edge=left+row.w, base=row.y+row.height;
            func_73734_a(left,row.y,edge,base,hover?0xFF9ED5F8:0xFF606B7F);
            func_73734_a(left+1,row.y+1,edge-1,base-1,hover?0xFF364F68:field_146124_l?0xFF222B3B:0xFF242429);
            if(row.group.pinned || row.continuation)
                func_73734_a(left+1,row.y+1,left+3,base-1,row.continuation?0xFFAC93ED:0xFFFFC34D);
            int lineY=row.y+6;
            for(LensGrid.Line line:row.lines) {
                for(int i=0;i<line.cells.length;i++) {
                    int x0=left+9+i*line.pitch;
                    if(line.pitch>0) {
                        func_73734_a(x0,lineY+3,x0+2,lineY+5,hover?0xFFF1C8FF:0xFFB691CC);
                        x0+=6;
                    }
                    text(line.cells[i],x0,lineY,0xFFFFFF);
                }
                lineY+=LINE;
            }
            int slots=row.group.totalSlots;
            right("×"+row.group.count,countRight,row.y+6,0x9EDAFF);
            right("("+slots+")",slotRight,row.y+6,slots<=0?0xFF7979:slots<=3?0xFFBB60:0x90EBAC);
        }
    }
}
