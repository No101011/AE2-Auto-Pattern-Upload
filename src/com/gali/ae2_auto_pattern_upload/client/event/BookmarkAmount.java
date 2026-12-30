package com.gali.ae2_auto_pattern_upload.client.event;

import codechicken.nei.ItemPanels;
import codechicken.nei.bookmark.BookmarkGrid;
import codechicken.nei.bookmark.BookmarkItem;
import codechicken.nei.bookmark.BookmarksGridSlot;
import com.gali.ae2_auto_pattern_upload.network.ModNetwork;
import com.gali.ae2_auto_pattern_upload.network.crafting.PacketOpenCraftingAmount;
import net.minecraft.item.ItemStack;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class BookmarkAmount {
    private BookmarkAmount(){}
    // NEI 2.8.178 renders three counts. The public multiplier is also a fallback
    // for grids that do not expose the current drawing context.
    static long displayed(BookmarksGridSlot slot){
        BookmarkItem item=slot.getBookmarkItem();
        return item.getStackSize(item.getAmount(slot.getMultiplier()));
    }
    static long amount(BookmarksGridSlot slot,int x,int y){
        long count;
        try {
            Class<?> cls=BookmarksGridSlot.class;
            Method context=BookmarkGrid.class.getDeclaredMethod("getMouseContext",int.class,int.class);
            Method mode=cls.getDeclaredMethod("getShownItemType",BookmarkGrid.BookmarkMouseContext.class);
            context.setAccessible(true);
            mode.setAccessible(true);
            Object mouse=context.invoke(ItemPanels.bookmarkPanel.getGrid(),x,y);
            Enum<?> shown=(Enum<?>)mode.invoke(slot,mouse);
            Field type=cls.getDeclaredField("calculatedType");
            type.setAccessible(true);
            String field=shown==null || "REAL".equals(shown.name()) || type.get(slot)==null
                    ? "realAmount" : "SHIFT".equals(shown.name()) ? "shiftAmount" : "calculatedAmount";
            Field value=cls.getDeclaredField(field);
            value.setAccessible(true);
            count=slot.getBookmarkItem().getStackSize(value.getLong(slot));
        }catch(ReflectiveOperationException | RuntimeException unavailable){
            count=displayed(slot);
        }
        return Math.max(1L,count);
    }
    public static boolean send(ItemStack hovered,BookmarksGridSlot slot,int x,int y) {
        if(hovered==null || slot==null || slot.getBookmarkItem()==null)return false;
        try {
            ItemStack identity=hovered.func_77946_l();
            identity.field_77994_a=1;
            PacketOpenCraftingAmount request=new PacketOpenCraftingAmount(identity);
            request.bookmarkCount=amount(slot,x,y);
            ModNetwork.INSTANCE.sendToServer(request);
            return true;
        }catch(RuntimeException failure){
            return false;
        }
    }
}
