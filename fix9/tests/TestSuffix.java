package com.gali.ae2_auto_pattern_upload.client.gui;

import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.util.StatCollector;

public class TestSuffix extends GuiProviderSelect {
    private static int checks;
    private long selected;
    TestSuffix(){
        super(new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>());
        field_146294_l=490;field_146295_m=290;field_146289_q=new FontRenderer(9);
    }
    protected void handleSelect(long id){selected=id;}
    static void eq(Object a,Object b){
        if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);
        checks++;
    }
    void render(boolean layout,String name,String... expected)throws Exception {
        updateData(Collections.singletonList(931L),Collections.singletonList(name),Collections.singletonList(name),
                Collections.singletonList(Collections.emptyList()),Collections.singletonList(9),Collections.singletonList(false));
        func_73876_c();
        Field filtered=GuiProviderSelect.class.getDeclaredField("filtered");
        filtered.setAccessible(true);
        Object row=((List<?>)filtered.get(this)).get(0);
        for(String k:Arrays.asList("name","rawName"))eq(row.getClass().getDeclaredField(k).get(row),name);
        GuiButton button=field_146292_n.stream().filter(b->b.field_146127_k==200).findFirst().get();
        field_146289_q.rendered.clear();
        if(layout)func_73863_a(20,60,0);
        String shown=layout?String.join(" ",field_146289_q.rendered):button.field_146126_j;
        for(String target:expected)if(!shown.contains(target))throw new AssertionError(name+" missing "+target+" in "+shown);
        checks+=expected.length;
        selected=0;
        func_146284_a(button);
        eq(selected,931L);
    }
    public static void main(String[] args)throws Exception{
        StatCollector.lang.load(new InputStreamReader(TestSuffix.class.getResourceAsStream("/assets/ae2_auto_pattern_upload/lang/zh_CN.lang"),"UTF-8"));
        StatCollector.lang.setProperty("gui.cancel","取消");
        boolean layout=Boolean.parseBoolean(args[0]);
        TestSuffix gui=new TestSuffix();
        for(String s:Arrays.asList("杆","零件甲","处理器专用","LV","A12","精密-零件","部件--甲","模具 X","电路板","3号机")){
            eq(SuffixLabels.display("压模机-"+s),"压模机 §b["+s+"]§r");
            gui.render(layout,"压模机-"+s,"压模机 §b["+s+"]");
        }
        gui.render(layout,"机－甲、乙，杆","§b[甲, 乙, 杆]");
        gui.render(layout,"机-[零件]","§b[零件]");
        gui.render(layout,"机-甲,0,13","§b[甲]","§e[0, 13]");
        gui.render(layout,"机-编程电路 1","§e[编程电路 1]");
        gui.render(layout,"机-甲,红宝石透镜","§b[甲]","§d","红宝石透镜");
        gui.render(layout,"激光-红宝石,甲","§b[甲]","§d","红宝石透镜");
        gui.render(layout,"激光-甲-黄玉","§b[甲]","§d","黄玉透镜");
        if(layout){
            gui.render(true,"压模机-甲 [1]","§b[甲]","§6[1]");
            gui.render(true,"组装机-0,13","§e[0, 13]");
            gui.render(true,"激光-1-黄玉,红宝石","§e[1]","§d黄玉透镜","§d红宝石透镜");
        }
        for(String s:Arrays.asList("组装机-0,13","激光-黄玉,红宝石","激光-红宝石透镜","激光-1-黄玉","激光 [1] {黄玉透镜}","无后缀","机-","-单独","压模机 [杆]","普通 [1, 2]")){
            eq(SuffixLabels.display(s),LensNames.display(s));
            eq(SuffixLabels.compact(s),LensNames.compact(ShapeNames.display(s)));
        }
        System.out.println("Suffix rendering and original group IDs: "+checks+" passed");
    }
}
