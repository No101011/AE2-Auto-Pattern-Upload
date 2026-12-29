package com.gali.ae2_auto_pattern_upload.client.gui;
import java.io.InputStreamReader;
import java.util.*;
import net.minecraft.util.StatCollector;

public class TestMixed {
    static int permutations;
    static final String head="激光蚀刻";
    static void same(String actual,String expected) {
        if(!expected.equals(actual))throw new AssertionError(actual+" expected "+expected);
    }
    static void permute(List<String> a,int from) {
        if(from<a.size()){
            for(int i=from;i<a.size();i++) {
                Collections.swap(a,i,from);
                permute(a,from+1);
                Collections.swap(a,i,from);
            }
            return;
        }
        List<String> n=new ArrayList<>(),s=new ArrayList<>(),l=new ArrayList<>();
        for(String t:a) {
            if(t.equals("0")||t.equals("13"))n.add(t);
            else if(t.equals("杆")||t.equals("板"))s.add(t);
            else l.add(t.equals("黄玉")?"黄玉透镜":t);
        }
        String label=head+" §e["+String.join(", ",n)+"]§r §b["+String.join(", ",s)+"]§r ";
        String input=head+"-"+String.join(new String[]{",","，","、"}[permutations%3],a);
        same(SuffixLabels.display(input),label+"{"+String.join(", ",l)+"}");
        same(SuffixLabels.compact(input),label+"§d{"+String.join(", ",l)+"§r}");
        permutations++;
    }
    public static void main(String[] args)throws Exception {
        StatCollector.lang.load(new InputStreamReader(TestMixed.class.getResourceAsStream("/assets/ae2_auto_pattern_upload/lang/zh_CN.lang"),"UTF-8"));
        StatCollector.lang.setProperty("gui.cancel","取消");
        boolean layout=Boolean.parseBoolean(args[0]);
        TestSuffix gui=new TestSuffix();
        gui.render(layout,"激光蚀刻-1,钻石透镜","激光蚀刻 §e[1]","§d","钻石透镜");
        gui.render(layout,"激光蚀刻-钻石透镜,1","激光蚀刻 §e[1]","§d","钻石透镜");
        gui.render(layout,"激光蚀刻-杆,1,钻石","激光蚀刻 §e[1]","§b[杆]","钻石透镜");
        if(layout) {
            gui.render(true,"激光蚀刻-杆,0,钻石透镜,板,13,黄玉","§e[0, 13]","§b[杆, 板]","§d钻石透镜","§d黄玉透镜");
            gui.render(true,"激光蚀刻-[1,13],钻石透镜","§6[1, 13]","§d钻石透镜");
        }
        same(SuffixLabels.display("激光蚀刻-钻石透镜,1,钻石,1,精密-零件,黄玉"),
            "激光蚀刻 §e[1, 1]§r §b[精密-零件]§r {钻石透镜, 钻石透镜, 黄玉透镜}");
        same(SuffixLabels.display("激光蚀刻－【0，13】、钻石，特殊,红宝石透镜"),"激光蚀刻 §6[0, 13]§r §b[特殊]§r {钻石透镜, 红宝石透镜}");
        same(SuffixLabels.display("激光蚀刻-1,钻石透镜,杆,13,黄玉,板 {红宝石透镜}"),
            "激光蚀刻 §e[1, 13]§r §b[杆, 板]§r {钻石透镜, 黄玉透镜, 红宝石透镜}");
        same(SuffixLabels.display("压模机-0,杆,编程电路 13,自定义"),"压模机 §e[0, 编程电路 13]§r §b[杆, 自定义]§r");
        same(SuffixLabels.display("设备-1,钻石透镜,黄玉"),"设备 §e[1]§r {钻石透镜, 黄玉透镜}");
        same(SuffixLabels.display("设备-1,钻石,专用"),"设备 §e[1]§r §b[钻石, 专用]§r");
        permute(Arrays.asList("0","13","杆","板","钻石透镜","黄玉"),0);
        if(permutations!=720)throw new AssertionError(permutations);
        System.out.println("Mixed labels: "+permutations+" permutations + GUI and edge cases passed");
    }
}
