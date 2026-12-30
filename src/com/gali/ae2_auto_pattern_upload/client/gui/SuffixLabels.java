package com.gali.ae2_auto_pattern_upload.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Client captions only. Raw names and the strings used for search stay untouched. */
public final class SuffixLabels {
    private static final Pattern DASH=Pattern.compile("[-－]");
    private static final Pattern LENS_CONTEXT=Pattern.compile("激光|镭射|蚀刻|刻蚀|光刻|雕刻|透镜|laser|engraver|lens", Pattern.CASE_INSENSITIVE);
    private static final Pattern BRACKETS=Pattern.compile("(?:\\[[^\\[\\]]*\\]|［[^［］]*］|【[^【】]*】)");
    private static final Pattern NUMBERS=Pattern.compile("[0-9]++(?:[\\s　]*[,，、][\\s　]*[0-9]++)*+");
    private SuffixLabels(){}

    private static String trim(String s) {
        int from=0,to=s.length();
        while(from<to && Character.isWhitespace(s.charAt(from)))from++;
        while(to>from && Character.isWhitespace(s.charAt(to-1)))to--;
        return s.substring(from,to);
    }

    // Tokenize the suffix before expanding it. A final number or brace group belongs
    // to the same list, and must not consume entries that occur earlier in the name.
    private static final Pattern TOKEN=Pattern.compile("[^,，、\\[\\]［］【】{}｛｝－-]+");
    private static final Pattern PLAIN_LENS=Pattern.compile("(?i)(?:透镜|\\blens)$");
    private static final Pattern DASHES=Pattern.compile("[-－]+");
    private static final Pattern EXPLICIT_NUM=Pattern.compile("(?i)(?:(?:编程电路|集成电路|电路|programmed circuit|integrated circuit)\\s*)?(?:#|＃)?\\s*[0-9０-９]+");

    private static String original(String raw,boolean compact) {
        return compact?LensNames.compact(ShapeNames.display(raw)):LensNames.display(raw);
    }

    private static String lens(String token,boolean context) {
        if(PLAIN_LENS.matcher(token).find())return token;
        if(!context)return null;
        // Use the same material dictionary and localization as a pure lens list.
        String candidate="透镜-"+token;
        String parsed=LensNames.expand(candidate);
        int left=parsed.lastIndexOf('{');
        return !parsed.equals(candidate) && left>=0 && parsed.endsWith("}")
            ?parsed.substring(left+1,parsed.length()-1):null;
    }

    private static String label(String raw,boolean compact) {
        if(raw==null || raw.isEmpty())return raw;
        Matcher dash=DASH.matcher(raw);
        if(!dash.find() || dash.start()==0)return original(raw,compact);
        String head=trim(raw.substring(0,dash.start()));
        String suffix=trim(raw.substring(dash.end()));
        if(head.isEmpty() || suffix.isEmpty() || NUMBERS.matcher(suffix).matches()
                || head.indexOf('{')>=0 || head.indexOf('｛')>=0)return original(raw,compact);

        // Keep the existing rendering for "machine-1-lens" and pure lens captions.
        String expanded=LensNames.expand(raw);
        int brace=expanded.lastIndexOf('{');
        if(brace>0 && expanded.endsWith("}")) {
            String title=trim(expanded.substring(0,brace));
            if(title.equals(head) || title.startsWith(head+"-") && NUMBERS.matcher(title.substring(head.length()+1)).matches())
                return original(raw,compact);
        }

        List<String> circuits=new ArrayList<>(), lenses=new ArrayList<>(), shapes=new ArrayList<>();
        boolean context=LENS_CONTEXT.matcher(raw).find();
        boolean bracketed=true, previousShape=false;
        int end=0;
        Matcher tokens=TOKEN.matcher(suffix);
        while(tokens.find()) {
            String part=trim(tokens.group());
            if(part.isEmpty())continue;
            String between=trim(suffix.substring(end,tokens.start()));
            end=tokens.end();
            if(EXPLICIT_NUM.matcher(part).matches()) {
                if(!withinBrackets(suffix,tokens.start()))bracketed=false;
                circuits.add(part);
                previousShape=false;
                continue;
            }
            String glass=lens(part,context);
            if(glass!=null) {
                lenses.add(glass);
                previousShape=false;
                continue;
            }
            // A dash between two ordinary pieces is part of the custom label.
            if(previousShape && DASHES.matcher(between).matches()) {
                int last=shapes.size()-1;
                shapes.set(last,shapes.get(last)+between+part);
            } else shapes.add(part);
            previousShape=true;
        }
        if(circuits.isEmpty() && lenses.isEmpty()) {
            // Keep punctuation and automatic GT suffixes in plain, non-mixed captions.
            return plain(raw,compact);
        }
        StringBuilder caption=new StringBuilder(head);
        if(!circuits.isEmpty())caption.append(bracketed?" §6[":" §e[").append(String.join(", ",circuits)).append("]§r");
        if(!shapes.isEmpty())caption.append(" §b[").append(String.join(", ",shapes)).append("]§r");
        if(!lenses.isEmpty())caption.append(" {").append(String.join(", ",lenses)).append("}");
        String translated=ProviderSuffixCN.display(caption.toString());
        if(compact && !lenses.isEmpty() && translated.endsWith("}")) {
            int start=translated.lastIndexOf('{');
            if(start>=0)return translated.substring(0,start)+"§d"+translated.substring(start,translated.length()-1)+"§r}";
        }
        return translated;
    }
    private static boolean withinBrackets(String text,int index) {
        for(int i=index-1;i>=0;i--) {
            char c=text.charAt(i);
            if("[［【".indexOf(c)>=0)return true;
            if("]］】".indexOf(c)>=0)return false;
        }
        return false;
    }
    private static String plain(String raw,boolean compact) {
        Matcher dash=DASH.matcher(raw);
        if(!dash.find())return original(raw,compact);
        String head=trim(raw.substring(0,dash.start()));
        String suffix=trim(raw.substring(dash.end())), tools="";
        int brace=suffix.endsWith("}")?suffix.lastIndexOf('{'):-1;
        if(brace>=0) {
            tools=" "+suffix.substring(brace);
            suffix=trim(suffix.substring(0,brace));
        }
        if(BRACKETS.matcher(suffix).matches())suffix=trim(suffix.substring(1,suffix.length()-1));
        if(suffix.isEmpty())return original(raw,compact);
        String[] items=suffix.split("[,，、]",-1);
        for(int i=0;i<items.length;i++)items[i]=trim(items[i]);
        return ProviderSuffixCN.display(head+" §b["+String.join(", ",items)+"]§r"+tools);
    }
    public static String display(String raw){return label(raw,false);}
    public static String compact(String raw){return label(raw,true);}
}
