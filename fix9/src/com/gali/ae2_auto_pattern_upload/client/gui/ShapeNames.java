package com.gali.ae2_auto_pattern_upload.client.gui;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Recognize shape suffixes without changing the catalog key, recipe mapping or pin. */
public final class ShapeNames {
    private static final Set<String> SHAPES=new HashSet<>(Arrays.asList((
        "铁砧 方块 块 齿轮 锭 板 小齿轮 外壳 硬币 瓶子 球 粒 小圆面包 面包 法棍 圆柱 命名 箭头 "+
        "杆 短杆 长杆 螺栓 弹丸 螺丝 环 转子 涡轮叶片 微型管道 小型管道 普通管道 大型管道 巨型管道 "+
        "钻头 单元 导线 线 箔 细导线 剑刃 镐头 锹头 斧头 锄头 锤头 锉刀头 锯条 平片 条纹"
    ).split(" ")));
    private static final Pattern SEP=Pattern.compile("[,，、]");
    private ShapeNames(){}
    public static String display(String text) {
        if(text==null || text.isEmpty())return text;
        int end=text.length(), cut=-1;
        int closing="]］】".indexOf(text.charAt(end-1));
        if(closing>=0) {
            cut=text.lastIndexOf("[［【".charAt(closing));
            end--;
        } else cut=Math.max(text.lastIndexOf('-'),text.lastIndexOf('－'));
        if(cut<=0 || cut+1>=end)return text;
        String head=text.substring(0,cut).replace('\u3000',' ').trim();
        if(head.isEmpty() || head.endsWith("-"))return text;
        String[] parts=SEP.split(text.substring(cut+1,end),-1);
        for(int i=0;i<parts.length;i++) {
            String p=parts[i].replace('\u3000',' ').trim();
            if(!SHAPES.contains(p))return text;
            parts[i]=p;
        }
        return head+" §b["+String.join(", ",parts)+"]§r";
    }
}
