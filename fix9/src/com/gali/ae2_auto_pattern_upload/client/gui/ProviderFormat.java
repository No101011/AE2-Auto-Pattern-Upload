package com.gali.ae2_auto_pattern_upload.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.gui.FontRenderer;

/** Display aliases only. Never write an alias back to a group, pin, recipe or packet. */
final class ProviderFormat {
    private static final String SPACE = "[\\s\\p{Zs}]*+";
    private static final String NUMBERS = "([0-9]++(?:" + SPACE + "[,，、]" + SPACE + "[0-9]++)*+)";
    private static final Pattern DASH = Pattern.compile("[-－]" + SPACE + NUMBERS + SPACE + "$");
    private static final Pattern BRACKET = Pattern.compile("[\\[［【]" + SPACE + NUMBERS + SPACE + "[\\]］】]" + SPACE + "$");
    private static final Pattern SEPARATOR = Pattern.compile("[\\s\\p{Zs}]*[,，、][\\s\\p{Zs}]*");
    private static final Pattern CODES = Pattern.compile("(?i)§[0-9a-fklmnor]");
    private static final Pattern GAPS = Pattern.compile("[\\s\\p{Zs}]+");
    private static final String WHITE="§f", YELLOW="§e", GOLD="§6", PURPLE="§d", AQUA="§b";

    private static String trimEnd(String text) {
        int i=text.length();
        while(i>0 && (Character.isWhitespace(text.charAt(i-1)) || Character.isSpaceChar(text.charAt(i-1)))) i--;
        return text.substring(0,i);
    }

    static String formatted(String source, boolean pinned) {
        String text=trimEnd(source == null ? "" : source);
        String items="";
        int brace=text.endsWith("}") ? text.lastIndexOf('{') : -1;
        if(brace>0) {
            String part=text.substring(brace);
            boolean lens=part.contains("透镜") || part.toLowerCase(Locale.ROOT).contains("lens");
            items=" "+(lens?PURPLE:AQUA)+part;
            text=trimEnd(text.substring(0,brace));
        }
        String numbers="";
        Matcher match=BRACKET.matcher(text);
        boolean bracketed=match.find();
        if(!bracketed) match=DASH.matcher(text);
        if((bracketed || match.find()) && match.start()>0) {
            String head=trimEnd(text.substring(0,match.start()));
            if(!head.isEmpty() && !head.endsWith("-")) {
                numbers=" "+(bracketed?GOLD:YELLOW)+"["+SEPARATOR.matcher(match.group(1)).replaceAll(", ")+"]";
                text=head;
            }
        }
        return (pinned?GOLD+"★ ":"")+WHITE+ShapeNames.display(text)+numbers+items;
    }

    private static String key(String name) {
        String text=CODES.matcher(formatted(name,false)).replaceAll("");
        return GAPS.matcher(text).replaceAll("").replace('，',',').replace('、',',').toLowerCase(Locale.ROOT);
    }
    static boolean search(String name,String query) {
        if(ProviderSuffixCN.search(name,query)) return true;
        if(name==null || query==null) return false;
        String q=key(query);
        return !q.isEmpty() && key(ProviderSuffixCN.display(name)).contains(q);
    }

    // Split at list separators when possible. Carry formatting over to subsequent lines.
    static List<String> lines(FontRenderer font,String label,int width) {
        List<String> lines=new ArrayList<>();
        if(font.func_78256_a(label)<=width) {
            lines.add(label);
            return lines;
        }
        String colors="";
        int start=0;
        while(start<label.length()) {
            int i=start, boundary=-1, firstDetail=-1;
            boolean hasText=false;
            while(i<label.length()) {
                char c=label.charAt(i);
                if(c=='§' && i+1<label.length()) {i+=2; continue;}
                int end=i+Character.charCount(label.codePointAt(i));
                if(hasText && font.func_78256_a(colors+label.substring(start,end))>width) break;
                if(c==' ' && i+3<label.length() && label.charAt(i+1)=='§'
                        && "[{".indexOf(label.charAt(i+3))>=0 && firstDetail<0 && hasText) firstDetail=end;
                if(",，、 ".indexOf(c)>=0 && hasText) boundary=end;
                hasText=true;
                i=end;
            }
            if(i<label.length()) {
                if(firstDetail>start) i=firstDetail;
                else if(boundary>start) i=boundary;
            }
            String part=label.substring(start,i);
            lines.add(colors+trimEnd(part));
            for(int p=0;p+1<part.length();p++) {
                if(part.charAt(p)!='§') continue;
                char code=Character.toLowerCase(part.charAt(++p));
                if("0123456789abcdefr".indexOf(code)>=0) colors="§"+code;
                else if("klmno".indexOf(code)>=0 && !colors.contains("§"+code)) colors+="§"+code;
            }
            start=i;
            while(start<label.length() && label.charAt(start)==' ') start++;
        }
        return lines;
    }
}
