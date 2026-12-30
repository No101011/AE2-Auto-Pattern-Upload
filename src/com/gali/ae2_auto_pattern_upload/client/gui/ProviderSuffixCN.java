package com.gali.ae2_auto_pattern_upload.client.gui;

import java.util.Locale;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.HashMap;
import gregtech.api.enums.Materials;
import java.util.regex.Matcher;
import net.minecraft.util.StatCollector;

public final class ProviderSuffixCN {
    private ProviderSuffixCN(){}
    private static final String PREFIX="gui.ae2_auto_pattern_upload.suffix.";
    // GT defaults to " [circuit numbers] {item, item}". Only localize the item list.
    private static final Pattern CIRCUIT=Pattern.compile("(?i)^((?:Programmed|Integrated) Circuit)(\\s*(?:#?\\d+|\\(\\d+\\)))$");
    private static final Pattern TRAILING=Pattern.compile("(?i) (Mold|Shape)$");
    private static volatile Map<String,String> materialKeys;
    private static String label(String name){
        String key=PREFIX+name.toLowerCase(Locale.ROOT).replace(' ','_').replace(':','_');
        String translated=StatCollector.func_74838_a(key);
        return translated==null || translated.isEmpty() || translated.equals(key)?null:translated;
    }
    // Keep translation keys, not rendered names. Switching languages must not cache Chinese labels.
    private static String material(String english){
        Map<String,String> map=materialKeys;
        if(map==null){
            map=new HashMap<>();
            for(Materials m:Materials.values()){
                if(m==null || m.getDefaultLocalName()==null)continue;
                map.putIfAbsent(m.getDefaultLocalName().trim().toLowerCase(Locale.ROOT),m.getLocalizedNameKey());
            }
            materialKeys=map;
        }
        String key=map.get(english.toLowerCase(Locale.ROOT));
        if(key==null)return null;
        String text=StatCollector.func_74838_a(key);
        return text==null || text.isEmpty() || text.equals(key)?null:text;
    }
    private static String translateToken(String token){
        String exact=label(token);
        if(exact!=null)return exact;
        Matcher numbered=CIRCUIT.matcher(token);
        if(numbered.matches()){
            String kind=label(numbered.group(1));
            if(kind!=null)return kind+numbered.group(2);
        }
        Matcher casting=TRAILING.matcher(token);
        if(casting.find()){
            String type=label(token.substring(0,casting.start())),part=label(casting.group(1));
            if(type!=null && part!=null)return type+part;
        }
        // Prefer multi-word forms, e.g. "Crystal Plate", over "Plate".
        for(int i=token.indexOf(' ');i>0;i=token.indexOf(' ',i+1)){
            String type=token.substring(i+1), form=label(type);
            if(form==null)continue;
            String base=token.substring(0,i);
            String local=material(base);
            if(local!=null)return local+form;
            if(type.equalsIgnoreCase("Lens"))return base+form;
        }
        return token;
    }
    private static String translateItem(String item) {
        int begin=0,end=item.length();
        while(begin<end){
            if(Character.isWhitespace(item.charAt(begin)))begin++;
            else if(begin+1<end && item.charAt(begin)=='§')begin+=2;
            else break;
        }
        while(end>begin){
            if(Character.isWhitespace(item.charAt(end-1)))end--;
            else if(end-2>=begin && item.charAt(end-2)=='§')end-=2;
            else break;
        }
        String text=item.substring(begin,end);
        if(text.isEmpty())return item;
        int i=begin;
        return item.substring(0,i)+translateToken(text)+item.substring(i+text.length());
    }
    public static String display(String name) {
        if(name==null || !name.endsWith("}"))return name;
        int start=name.lastIndexOf('{');
        if(start<0 || label("Lens")==null)return name;
        String[] items=name.substring(start+1,name.length()-1).split(",",-1);
        boolean changed=false;
        for(int i=0;i<items.length;i++){
            String next=translateItem(items[i]);
            if(!next.equals(items[i]))changed=true;
            items[i]=next;
        }
        return changed?name.substring(0,start+1)+String.join(",",items)+"}":name;
    }
    public static boolean search(String name,String query) {
        if(name==null || query==null)return false;
        String label=display(name);
        return !label.equals(name) && label.contains(query.trim());
    }
}
