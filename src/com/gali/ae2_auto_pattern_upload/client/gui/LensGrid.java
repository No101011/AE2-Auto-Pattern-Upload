package com.gali.ae2_auto_pattern_upload.client.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.client.gui.FontRenderer;

/** Lay out the display copy only. Keep the original provider name and item order. */
final class LensGrid {
    private static final Pattern CODES=Pattern.compile("(?i)§[0-9a-fklmnor]");
    private static final Pattern LIST=Pattern.compile("[,，、]");
    private static final int MARKER=6, GAP=6;

    static final class Line {
        final String[] cells;
        final int pitch; // zero for a normal text line
        Line(int pitch,String... cells){this.cells=cells;this.pitch=pitch;}
    }

    private static String[] lenses(String name,int start) {
        if(start<=0 || !name.endsWith("}")) return null;
        String[] items=LIST.split(name.substring(start+1,name.length()-1),-1);
        for(int i=0;i<items.length;i++) {
            String item=items[i].trim();
            String plain=CODES.matcher(item).replaceAll("").trim().toLowerCase(Locale.ROOT);
            // A mixed tool list or unrelated custom suffix keeps its original representation.
            if(!plain.endsWith("透镜") && !plain.equals("lens") && !plain.endsWith(" lens")) return null;
            items[i]="§d"+item;
        }
        return items;
    }

    static List<List<Line>> sections(FontRenderer font,String name,boolean pinned,int titleWidth,int width,int maxLines) {
        int brace=name==null?-1:name.lastIndexOf('{');
        String[] items=lenses(name,brace);
        String title=ProviderFormat.formatted(items==null?name:name.substring(0,brace),pinned);
        List<Line> lines=new ArrayList<>();
        for(String s:ProviderFormat.lines(font,title,titleWidth)) lines.add(new Line(0,s));
        int repeat=items!=null && lines.size()<maxLines?lines.size():0;
        if(items!=null) {
            // An unusually long title can itself fill a page. In that case a continuation
            // may begin with a lens row at the same height as the right-hand counters.
            if(repeat==0) width=Math.min(width,titleWidth);
            int widest=0;
            for(String item:items) widest=Math.max(widest,font.func_78256_a(item));
            int capacity=Math.max(1,Math.min(4,width/(widest+MARKER+GAP)));
            int rowCount=(items.length+capacity-1)/capacity;
            int columns=(items.length+rowCount-1)/rowCount;
            int pitch=width/columns;
            if(widest+MARKER>width) {
                for(String item:items)
                    for(String s:ProviderFormat.lines(font,item,Math.max(1,width-MARKER))) lines.add(new Line(width,s));
            } else {
                for(int pos=0;pos<items.length;pos+=columns) {
                    lines.add(new Line(pitch,Arrays.copyOfRange(items,pos,Math.min(pos+columns,items.length))));
                }
            }
        }
        List<List<Line>> result=new ArrayList<>();
        for(int from=0;from<lines.size();) {
            List<Line> page=new ArrayList<>();
            if(from!=0 && repeat>0) page.addAll(lines.subList(0,repeat));
            int end=Math.min(lines.size(),from+maxLines-page.size());
            page.addAll(lines.subList(from,end));
            result.add(page);
            from=end;
        }
        return result;
    }
}
