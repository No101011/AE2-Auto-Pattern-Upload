package gregtech.api.enums;
import java.util.*;
import net.minecraft.util.StatCollector;
public final class Materials {
    private final String english,key;
    static final List<Materials> list=new ArrayList<>();
    Materials(String en,String k){english=en;key=k;}
    public static void register(String en,String key,String zh){
        list.add(new Materials(en,key)); StatCollector.lang.setProperty(key,zh);
    }
    public static Materials[] values(){return list.toArray(new Materials[0]);}
    public String getDefaultLocalName(){return english;}
    public String getLocalizedNameKey(){return key;}
}
