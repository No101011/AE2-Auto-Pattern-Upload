package com.gali.ae2_auto_pattern_upload.util;

import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.util.IInterfaceViewable;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.inventory.IInventory;

/** A single list/auto-upload snapshot. No references survive into another grid or request. */
public final class FillOrder {
    public final ICraftingProvider provider;
    public final ProviderNameResolver.ResolvedName resolvedName;
    public final ProviderCatalog.SlotInfo slots;
    private int rank;
    private String address;

    private FillOrder(ProviderCatalog.Entry entry) {
        provider=entry.provider;
        resolvedName=entry.resolvedName;
        slots=ProviderCatalog.inspectSlots(provider);
    }

    private void prepare() {
        int free=slots.emptySlots;
        rank=free>0 ? 1 : 2;
        if(free>0) {
            IInventory inventory=UploadUtil.getPatternInventory(provider);
            int capacity=inventory==null ? 0 : inventory.func_70302_i_();
            if(provider instanceof IInterfaceViewable) {
                IInterfaceViewable host=(IInterfaceViewable)provider;
                capacity=Math.min(capacity,host.rows()*host.rowSize());
            }
            if(free<capacity)rank=0;
        }
        address=Routing293.address(provider);
        if(address==null)address=provider.getClass().getName();
    }
    private static int compare(FillOrder a, FillOrder b) {
        int c=Integer.compare(a.rank,b.rank);
        if(c==0)c=Integer.compare(a.slots.emptySlots,b.slots.emptySlots);
        if(c==0)c=a.address.compareTo(b.address);
        if(c==0)c=Integer.compare(System.identityHashCode(a.provider),System.identityHashCode(b.provider));
        return c;
    }
    public static List<FillOrder> collect(IGrid grid) {
        Map<String,List<FillOrder>> groups=new LinkedHashMap<>();
        for(ProviderCatalog.Entry e:UploadTargets.collect(grid)) {
            groups.computeIfAbsent(e.resolvedName.rawName,k->new ArrayList<>()).add(new FillOrder(e));
        }
        List<FillOrder> ordered=new ArrayList<>();
        for(List<FillOrder> group:groups.values()) {
            if(group.size()>1) {
                for(FillOrder candidate:group)candidate.prepare();
                group.sort(FillOrder::compare);
            }
            ordered.addAll(group);
        }
        return ordered;
    }
}
