package com.gali.ae2_auto_pattern_upload.client.gui;
import java.util.*;
import java.lang.reflect.*;
import java.io.*;
import net.minecraft.util.StatCollector;
import net.minecraft.client.gui.*;

public class TestGui extends GuiProviderSelect {
    static int checks;
    long selected;
    TestGui(){
        super(new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>());
        field_146294_l=490;
        field_146295_m=290;
        field_146289_q=new FontRenderer(9);
    }
    static void ok(boolean b){if(!b)throw new AssertionError("case "+checks);checks++;}
    protected void handleSelect(long id){selected=id;}
    protected void installCapacityCard(long id){selected=id;}
    void load(String q,List<String> names,List<Integer> slots,List<Boolean> cards)throws Exception{
        Field query=GuiProviderSelect.class.getDeclaredField("query");query.setAccessible(true);query.set(this,q);
        List<Long> ids=new ArrayList<>();
        for(int i=0;i<names.size();i++) ids.add(3000L+i);
        updateData(ids,names,names,Collections.nCopies(names.size(),Collections.emptyList()),slots,cards);
        func_73876_c();
        selected=-1;
    }
    void search(String q,String... expected)throws Exception{
        List<String> names=Arrays.asList("组装机-0,13","组装机　[0, 13]","组装机-013","组装机-0,1,3","组装机-0,130","压模机-杆","其他-13","组装机-1,2,3,4");
        load(q,names,Collections.nCopies(names.size(),9),Collections.nCopies(names.size(),false));
        Field filtered=GuiProviderSelect.class.getDeclaredField("filtered");filtered.setAccessible(true);
        Set<String> found=new HashSet<>();
        for(Object entry:(List<?>)filtered.get(this))found.add((String)entry.getClass().getDeclaredField("name").get(entry));
        if(!found.equals(new HashSet<>(Arrays.asList(expected)))) throw new AssertionError(q+" -> "+found);
        checks++;
    }
    void click(int id){
        for(GuiButton b:field_146292_n)if(b.field_146127_k==id){func_146284_a(b);return;}
        throw new AssertionError("missing button "+id);
    }
    public static void main(String[] args)throws Exception{
        StatCollector.lang.load(new InputStreamReader(TestGui.class.getResourceAsStream("/assets/ae2_auto_pattern_upload/lang/zh_CN.lang"),"UTF-8"));
        StatCollector.lang.setProperty("gui.cancel","取消");
        TestGui s=new TestGui();
        for(String q:Arrays.asList("0,13","0，13","0、13","组装机-0,13","组装机 [0, 13]","[0,13]","０，１３"))
            s.search(q,"组装机-0,13","组装机　[0, 13]");
        s.search("0,1,3","组装机-0,1,3");
        s.search("013","组装机-013");
        s.search("0,130","组装机-0,130");
        s.search("13","组装机-0,13","组装机　[0, 13]","其他-13");
        s.search("1,2,3,4","组装机-1,2,3,4");
        s.search("2,3","组装机-1,2,3,4");
        s.search("3,2");
        s.search("组装机","组装机-0,13","组装机　[0, 13]","组装机-013","组装机-0,1,3","组装机-0,130","组装机-1,2,3,4");
        s.search("压模机 [杆]","压模机-杆");
        if(args.length>0) {
            s.field_146289_q.rendered.clear();s.func_73863_a(20,20,0);
            ok(s.field_146289_q.rendered.stream().anyMatch(line->line.contains("压模机 §b[杆]")));
        } else ok(s.field_146292_n.get(0).field_146126_j.contains("压模机 §b[杆]"));
        s.click(200);ok(s.selected==3005L);
        for(String name:Arrays.asList("组装机-LV","一区-组装机","组装机-处理器专用","A-杆,其他"))
            ok(ShapeNames.display(name).equals(name));
        ok(ShapeNames.display("压模机-杆，板").equals("压模机 §b[杆, 板]§r"));
        List<String> same=Arrays.asList("A","A","A");
        s.load("",same,Arrays.asList(31,9,2),Arrays.asList(false,false,false));
        s.click(200);ok(s.selected==3000L);
        s.load("",same,Arrays.asList(0,9,3),Arrays.asList(true,false,false));
        s.click(200);ok(s.selected==3001L);
        s.load("",same,Arrays.asList(0,0,0),Arrays.asList(true,true,true));
        s.click(300);ok(s.selected==3000L);
        System.out.println("Full GUI search, raw IDs, card and manual selection: "+checks+" checks passed");
    }
}
