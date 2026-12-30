package com.gali.ae2_auto_pattern_upload.client.gui;

import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import net.minecraft.util.StatCollector;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Called solely by the provider label renderer. Do not use these strings as catalog keys. */
public final class LensNames {
    private LensNames() {}
    private static final Pattern SEPARATOR=Pattern.compile("[,，、]");
    private static final Pattern MACHINE=Pattern.compile("激光|镭射|蚀刻|刻蚀|光刻|雕刻|透镜|laser|engraver|lens",Pattern.CASE_INSENSITIVE);
    private static final Pattern CIRCUIT=Pattern.compile("[\\s　]*([\\[［【][\\s　]*[0-9]+(?:[\\s　]*[,，、][\\s　]*[0-9]+)*[\\s　]*[\\]］】])$");
    private static final Pattern CODES=Pattern.compile("(?i)§[0-9a-fklmnor]");
    private static final Set<String> COMMON=new HashSet<>(Arrays.asList((
        "红宝石 黄玉 蓝宝石 绿宝石 钻石 橄榄石 泡铋 下界之星 伍德玻璃 玻璃 强化玻璃 "+
        "水之魔晶 地之魔晶 火之魔晶 风之魔晶 气之魔晶 秩序魔晶 混沌魔晶 紫水晶 神秘水晶 "+
        "引力 拉多X聚合物 彩色 魔力 植物 奥术 疯狂 红色 蓝色 绿色 白色 黑色 黄色 紫色 橙色 "+
        "粉色 黄绿色 灰色 淡灰色 淡蓝色 品红色 棕色 青色 透明").split(" ")));
    private static volatile Set<String> materials;

    private static boolean material(String text) {
        if(COMMON.contains(text))return true;
        Set<String> known=materials;
        if(known==null) {
            known=new HashSet<>();
            for(Materials m:Materials.values()){
                if(m==null || !OrePrefixes.lens.doGenerateItem(m))continue;
                String en=m.getDefaultLocalName();
                if(en!=null)known.add(en.toLowerCase(Locale.ROOT));
                String key=m.getLocalizedNameKey();
                if(key==null)continue;
                String translated=StatCollector.func_74838_a(key);
                if(translated!=null && !key.equals(translated))known.add(translated.toLowerCase(Locale.ROOT));
            }
            materials=known;
        }
        return known.contains(text.toLowerCase(Locale.ROOT));
    }

    private static String trim(String s) {
        int start=0,end=s.length();
        while(start<end && Character.isWhitespace(s.charAt(start)))start++;
        while(start<end && Character.isWhitespace(s.charAt(end-1)))end--;
        return s.substring(start,end);
    }

    private static boolean full(String token) {
        String t=trim(CODES.matcher(token).replaceAll("")).toLowerCase(Locale.ROOT);
        return t.endsWith("透镜") || t.endsWith(" lens") || t.equals("lens");
    }

    static String expand(String original) {
        if(original==null || original.isEmpty())return original;
        String s=trim(original), circuit="";
        Matcher tail=CIRCUIT.matcher(s);
        if(tail.find()){
            circuit=" "+tail.group(1);
            s=trim(s.substring(0,tail.start()));
        }
        if(s.isEmpty())return original;
        int end=s.length(), closing="]］】}｝".indexOf(s.charAt(end-1));
        int cut;
        if(closing>=0) {
            cut=s.lastIndexOf("[［【{｛".charAt(closing));
            end--;
        } else cut=Math.max(s.lastIndexOf('-'),s.lastIndexOf('－'));
        if(cut<=0 || cut+1>=end)return original;
        String head=trim(s.substring(0,cut));
        if(head.isEmpty() || head.endsWith("-") || head.endsWith("－"))return original;
        String[] tokens=SEPARATOR.split(s.substring(cut+1,end),-1);
        boolean explicit=false,shortened=false;
        for(int i=0;i<tokens.length;i++) {
            tokens[i]=trim(tokens[i]);
            if(tokens[i].isEmpty())return original;
            if(full(tokens[i]))explicit=true;
            else shortened=true;
        }
        // Leave existing, fully specified GT lists exactly as they were.
        if(closing==3 && !shortened && circuit.isEmpty())return original;
        if(!explicit && !MACHINE.matcher(head).find())return original;
        if(!explicit && Character.isDigit(tokens[0].charAt(0)))return original;
        for(int i=0;i<tokens.length;i++){
            String token=tokens[i];
            if(full(token))continue;
            if(!material(token))return original;
            tokens[i]=token+(token.charAt(0)<128?" Lens":"透镜");
        }
        return head+circuit+" {"+String.join(", ",tokens)+"}";
    }

    public static String display(String original) {
        return ProviderSuffixCN.display(expand(original));
    }

    public static String compact(String original) {
        String expanded=expand(original);
        String translated=ProviderSuffixCN.display(expanded);
        if(expanded==original)return translated;
        int start=translated.lastIndexOf('{');
        // The compact button relies on a final '}' to shorten whole list items.
        if(start<0 || !translated.endsWith("}"))return translated;
        return translated.substring(0,start)+"§d"+translated.substring(start,translated.length()-1)+"§r}";
    }
}
