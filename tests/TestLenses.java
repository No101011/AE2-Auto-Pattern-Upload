package com.gali.ae2_auto_pattern_upload.client.gui;

import java.io.*;
import java.util.*;
import java.lang.reflect.*;
import net.minecraft.client.gui.*;
import net.minecraft.util.StatCollector;
import gregtech.api.enums.Materials;

public class TestLenses extends GuiProviderSelect {
    static int checks;
    long target;
    TestLenses(){
        super(new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>());
    }
    static void equal(Object actual,Object expected){
        if(!Objects.equals(actual,expected))throw new AssertionError(actual+" expected "+expected);
        checks++;
    }
    protected void handleSelect(long id){target=id;}
    void render(boolean layout,FontRenderer f,int w,String name,String title,String... expected)throws Exception{
        field_146294_l=w;field_146295_m=290;field_146289_q=f;
        updateData(Collections.singletonList(834L),Collections.singletonList(name),Collections.singletonList(name),
            Collections.singletonList(Collections.emptyList()),Collections.singletonList(9),Collections.singletonList(false));
        func_73876_c();
        Field filtered=GuiProviderSelect.class.getDeclaredField("filtered");filtered.setAccessible(true);
        Object group=((List<?>)filtered.get(this)).get(0);
        equal(group.getClass().getDeclaredField("name").get(group),name);
        equal(group.getClass().getDeclaredField("rawName").get(group),name);
        GuiButton button=field_146292_n.stream().filter(b->b.field_146127_k==200).findFirst().get();
        if(layout){
            f.rendered.clear();func_73863_a(15,65,0);
            List<String> lenses=new ArrayList<>();
            Map<Integer,Integer> last=new HashMap<>();
            for(String draw:f.rendered) {
                String[] p=draw.split(" ",3);
                if(!p[2].startsWith("§d"))continue;
                int x=Integer.parseInt(p[0]), y=Integer.parseInt(p[1]);
                int right=x+f.func_78256_a(p[2]);
                equal(x>last.getOrDefault(y,-1),true);
                equal(right<=button.field_146128_h+button.w(),true);
                last.put(y,right);
                lenses.add(p[2].substring(2));
            }
            equal(lenses,Arrays.asList(expected));
            equal(f.rendered.stream().anyMatch(t->t.replaceAll("§.","").endsWith(title)),true);
        }else{
            equal(button.field_146126_j.contains("§d"),true);
            equal(button.field_146126_j.endsWith("} x1 - (9)"),true);
            equal(f.func_78256_a(button.field_146126_j)<=button.w()-12,true);
        }
        target=-1;func_146284_a(button);equal(target,834L);
    }
    public static void main(String[] args)throws Exception {
        StatCollector.lang.load(new InputStreamReader(TestLenses.class.getResourceAsStream("/assets/ae2_auto_pattern_upload/lang/zh_CN.lang"),"UTF-8"));
        StatCollector.lang.setProperty("gui.cancel","取消");
        Materials.register("Ruby","Material.ruby","红宝石");
        Materials.register("Topaz","Material.topaz","黄玉");
        Materials.register("Iron","Material.iron","铁");
        Materials.register("Fixture Crystal","Material.fixture","测试晶体");
        String machine="激光蚀刻机", expected=machine+" {红宝石透镜, 黄玉透镜}";
        for(String suffix:Arrays.asList("-红宝石,黄玉","-红宝石透镜,黄玉透镜","-红宝石, 黄玉透镜","－红宝石透镜，黄玉","【红宝石、黄玉】"," [红宝石, 黄玉]"," {红宝石, 黄玉}","-Ruby, Topaz Lens","-Ruby Lens, Topaz")) {
            equal(LensNames.display(machine+suffix),expected);
        }
        equal(LensNames.display("A-红宝石透镜"),"A {红宝石透镜}");
        equal(LensNames.display("激光-测试晶体"),"激光 {测试晶体透镜}");
        equal(LensNames.display("A-激光-红宝石,红宝石"),"A-激光 {红宝石透镜, 红宝石透镜}");
        equal(LensNames.display("激光-红宝石,黄玉 [1]"),"激光 [1] {红宝石透镜, 黄玉透镜}");
        for(String name:Arrays.asList(null,"","组装机-0,13","激光蚀刻机-0,13","压模机-杆","组装机-LV","熔炉-玻璃",
            "激光-铁","激光-未知","激光-红宝石,未知","激光-红宝石,", "激光 {红宝石透镜, 黄玉透镜}",
            "固化器 {Gear}","激光 {Ruby Lens}","激光 [1]","高强度激光蚀刻机 [1] {下界之星透镜, 黄玉透镜}"))
            equal(LensNames.display(name),ProviderSuffixCN.display(name));
        boolean layout=Boolean.parseBoolean(args[1]);
        for(int w:new int[]{320,490,854})for(boolean unicode:new boolean[]{false,true}){
            FontRenderer f=new GameWidths(args[0],unicode);
            TestLenses test=new TestLenses();
            test.render(layout,f,w,"激光蚀刻机-红宝石,黄玉透镜",machine,"红宝石透镜","黄玉透镜");
            test.render(layout,f,w,"激光蚀刻机-1-红宝石,黄玉透镜、伍德玻璃,下界之星,红宝石",machine+" [1]",
                "红宝石透镜","黄玉透镜","伍德玻璃透镜","下界之星透镜","红宝石透镜");
        }
        System.out.println("Lens names, rendering and selection: "+checks+" checks passed");
    }
}
