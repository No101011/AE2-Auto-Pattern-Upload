package com.gali.ae2_auto_pattern_upload.util;

import appeng.api.config.SecurityPermissions;
import appeng.api.networking.*;
import appeng.api.networking.security.*;
import appeng.api.networking.crafting.*;
import appeng.api.parts.*;
import appeng.api.storage.data.IAEStack;
import appeng.api.implementations.ICraftingPatternItem;
import appeng.api.util.*;
import appeng.container.implementations.ContainerCraftingCPU;
import appeng.core.sync.GuiBridge;
import appeng.helpers.IInterfaceHost;
import appeng.helpers.DualityInterface;
import appeng.me.cache.CraftingGridCache;
import java.util.*;
import java.lang.reflect.Field;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.me.helpers.IGridProxyable;
import appeng.parts.AEBasePart;
import appeng.parts.misc.PartInterface;
import appeng.util.Platform;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import net.minecraft.entity.player.*;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.util.ForgeDirection;

public final class Routing293 {
    private Routing293() {}
    public static boolean allowed(EntityPlayer player,IGrid grid,SecurityPermissions permission) {
        if(player==null || grid==null) return false;
        ISecurityGrid security=grid.getCache(ISecurityGrid.class);
        return security!=null && security.hasPermission(player,permission);
    }
    public static IGrid check(IGrid grid,EntityPlayer player,SecurityPermissions permission) {
        return allowed(player,grid,SecurityPermissions.BUILD) &&
            (permission==SecurityPermissions.BUILD || allowed(player,grid,permission)) ? grid:null;
    }
    public static SecurityPermissions scroll(int sign) {
        return sign>0 ? SecurityPermissions.INJECT : SecurityPermissions.EXTRACT;
    }

    // Called with the canonical provider. Store no live tile or world reference.
    public static String address(ICraftingProvider provider) {
        DimensionalCoord pos;
        if(provider instanceof IInterfaceViewable) pos=((IInterfaceViewable)provider).getLocation();
        else if(provider instanceof IGridProxyable) pos=((IGridProxyable)provider).getLocation();
        else if(provider instanceof TileEntity) pos=new DimensionalCoord((TileEntity)provider);
        else return null;
        if(pos==null) return null;
        String face="block";
        if(provider instanceof AEBasePart) {
            ForgeDirection side=((AEBasePart)provider).getSide();
            if(side==null || side==ForgeDirection.UNKNOWN) return null;
            face=side.name();
        } else if(provider instanceof IPart) return null;
        return provider.getClass().getName()+":"+pos.getDimension()+":"+pos.x+":"+pos.y+":"+pos.z+":"+face;
    }
    public static ICraftingProvider find(IGrid grid,String key) {
        if(key==null) return null;
        ICraftingProvider found=null;
        for(ProviderCatalog.Entry entry:ProviderCatalog.collect(grid)){
            if(key.equals(address(entry.provider))){
                if(found!=null && found!=entry.provider) return null;
                found=entry.provider;
            }
        }
        return found;
    }
    private static boolean connected(Object target,ForgeDirection side,IGrid grid) {
        IGridNode node=null;
        if(target instanceof IActionHost) node=((IActionHost)target).getActionableNode();
        if(node==null && target instanceof IGridHost) node=((IGridHost)target).getGridNode(side);
        return node!=null && node.getGrid()==grid;
    }
    private static boolean produces(IInterfaceHost host,IAEStack<?> wanted,EntityPlayer player){
        IInventory patterns=host.getPatterns();
        if(patterns==null) return false;
        int limit=Math.min(host.numSlots(),patterns.func_70302_i_());
        for(int i=0;i<limit;i++){
            ItemStack stack=patterns.func_70301_a(i);
            if(stack==null || !(stack.func_77973_b() instanceof ICraftingPatternItem)) continue;
            ICraftingPatternDetails details=((ICraftingPatternItem)stack.func_77973_b()).getPatternForItem(stack,player.field_70170_p);
            if(details==null) continue;
            for(IAEStack<?> output:details.getCondensedAEOutputs())
                if(output!=null && output.isSameType((Object)wanted)) return true;
        }
        return false;
    }
    // Only the recall path requires an exact match, including author and encoding time.
    public static boolean sameUpload(ItemStack actual, ItemStack saved) {
        return actual!=null && saved!=null && Platform.isSameItemPrecise(actual,saved);
    }

    // The rv3-beta-1104 CPU exposes provider coordinates but keeps its recipe map protected.
    // Use the same recipe -> medium association as CraftingCPUCluster.setProvider.
    private static Field taskField(){
        try{
            Field f=CraftingCPUCluster.class.getDeclaredField("tasks");
            f.setAccessible(true);
            return f;
        }catch(ReflectiveOperationException | RuntimeException ignored){return null;}
    }
    private static final Field TASKS=taskField();
    private static Set<IInterfaceHost> matchingHosts(CraftingCPUCluster cpu,IGrid grid,IAEStack<?> wanted,NamedDimensionalCoord original){
        Set<IInterfaceHost> hosts=Collections.newSetFromMap(new IdentityHashMap<IInterfaceHost,Boolean>());
        if(TASKS==null) return hosts;
        try {
            IGridCache cache=grid.getCache(ICraftingGrid.class);
            if(!(cache instanceof CraftingGridCache)) return hosts;
            Map<?,?> tasks=(Map<?,?>)TASKS.get(cpu);
            for(Object key:tasks.keySet().toArray()){
                if(!(key instanceof ICraftingPatternDetails)) continue;
                ICraftingPatternDetails recipe=(ICraftingPatternDetails)key;
                boolean match=false;
                for(IAEStack<?> result:recipe.getCondensedAEOutputs()){
                    if(result!=null && result.isSameType((Object)wanted)){match=true;break;}
                }
                if(!match) continue;
                List<ICraftingMedium> list=((CraftingGridCache)cache).getMediums(recipe);
                if(list==null) continue;
                // Parallel copies of one recipe retain AE's original coordinate when possible.
                List<IInterfaceHost> sameRecipe=new ArrayList<>();
                boolean atOriginal=false;
                for(ICraftingMedium medium:list){
                    Object owner=medium instanceof DualityInterface ? ((DualityInterface)medium).getHost() : medium;
                    if(!(owner instanceof IInterfaceHost)) continue;
                    IInterfaceHost host=(IInterfaceHost)owner;
                    DimensionalCoord pos=host.getLocation();
                    if(pos==null || pos.getDimension()!=original.getDimension()) continue;
                    if(pos.x==original.x && pos.y==original.y && pos.z==original.z){
                        atOriginal=true;
                        hosts.add(host);
                    } else sameRecipe.add(host);
                }
                if(!atOriginal){
                    hosts.addAll(sameRecipe);
                }
            }
        }catch(IllegalAccessException | RuntimeException unavailable){hosts.clear();}
        return hosts;
    }
    private static NamedDimensionalCoord listed(List<NamedDimensionalCoord> locations,int dim,int x,int y,int z){
        for(NamedDimensionalCoord loc:locations)
            if(loc.x==x && loc.y==y && loc.z==z && loc.getDimension()==dim) return loc;
        return null;
    }
    public static NamedDimensionalCoord openSelected(EntityPlayerMP player,TileEntity tile,ForgeDirection side,
                               IAEStack<?> output,int x,int y,int z) {
        if(!(player.field_71070_bA instanceof ContainerCraftingCPU) || output==null || tile==null) return null;
        CraftingCPUCluster cpu=((ContainerCraftingCPU)player.field_71070_bA).getCpu();
        if(cpu==null) return null;
        IGrid grid=cpu.getGrid();
        if(!allowed(player,grid,SecurityPermissions.BUILD)) return null;
        int dim=player.field_70170_p.field_73011_w.field_76574_g;
        List<NamedDimensionalCoord> locations=cpu.getProviders(output);
        NamedDimensionalCoord original=listed(locations,dim,x,y,z);
        if(original==null) return null;
        if(side==ForgeDirection.UNKNOWN && (locations.size()>1 || tile instanceof IPartHost)){
            Set<IInterfaceHost> hosts=matchingHosts(cpu,grid,output,original);
            IInterfaceHost chosen=null;
            NamedDimensionalCoord destination=null;
            for(IInterfaceHost host:hosts){
                DimensionalCoord pos=host.getLocation();
                if(pos==null || pos.getDimension()!=dim) continue;
                NamedDimensionalCoord loc=listed(locations,dim,pos.x,pos.y,pos.z);
                if(loc==null) continue;
                if(chosen!=null){
                    player.func_145747_a(new ChatComponentText("当前合成任务匹配多个接口，请直接打开目标接口。"));
                    return null;
                }
                destination=loc;
                chosen=host;
            }
            if(chosen!=null){
                TileEntity target=tile;
                if(destination!=original){
                    if(!player.field_70170_p.func_72899_e(destination.x,destination.y,destination.z)) return null;
                    target=player.field_70170_p.func_147438_o(destination.x,destination.y,destination.z);
                }
                ForgeDirection face=ForgeDirection.UNKNOWN;
                if(chosen instanceof PartInterface){
                    face=((AEBasePart)chosen).getSide();
                    if(face==null || face==ForgeDirection.UNKNOWN || !(target instanceof IPartHost)
                        || ((IPartHost)target).getPart(face)!=chosen) return null;
                }else if(target!=chosen) return null;
                if(!connected(chosen,face,grid) || !produces(chosen,output,player)) return null;
                Platform.openGUI(player,target,face,GuiBridge.GUI_INTERFACE);
                return destination;
            }
            for(NamedDimensionalCoord loc:locations){
                if(loc.getDimension()==dim && (loc.x!=x || loc.y!=y || loc.z!=z)){
                    player.func_145747_a(new ChatComponentText("无法唯一确定当前配方的接口，请直接打开目标接口。"));
                    return null;
                }
            }
        }
        return openListed(player,tile,side,output,grid) ? original:null;
    }
    private static boolean openListed(EntityPlayerMP player, TileEntity tile, ForgeDirection side, IAEStack<?> output, IGrid grid){
        if(tile instanceof IInterfaceHost){
            if(!connected(tile,side,grid)) return false;
            Platform.openGUI(player,tile,side,GuiBridge.GUI_INTERFACE);
            return true;
        }
        if(tile instanceof IPartHost){
            ForgeDirection match=null;
            for(ForgeDirection face:ForgeDirection.VALID_DIRECTIONS){
                if(side!=ForgeDirection.UNKNOWN && face!=side) continue;
                IPart part=((IPartHost)tile).getPart(face);
                if(!(part instanceof PartInterface) || !connected(part,face,grid)
                   || !produces((PartInterface)part,output,player)) continue;
                if(match!=null){
                    player.func_145747_a(new ChatComponentText("同一方块有多个接口可生产该物品，请直接打开目标接口。"));
                    return false;
                }
                match=face;
            }
            if(match==null) return false;
            Platform.openGUI(player,tile,match,GuiBridge.GUI_INTERFACE);
            return true;
        }
        if(tile instanceof IGregTechTileEntity){
            Object meta=((IGregTechTileEntity)tile).getMetaTileEntity();
            if(meta==null || !connected(meta,side,grid)) return false;
            // No symbolic linkage to the optional Programmable Hatches mod.
            for(Class<?> cls=meta.getClass();cls!=null;cls=cls.getSuperclass()){
                if(!cls.getName().equals("reobf.proghatches.gt.metatileentity.DualInputHatch")) continue;
                try {
                    cls.getMethod("openGui",EntityPlayer.class).invoke(meta,player);
                    return true;
                } catch(ReflectiveOperationException | LinkageError ignored){ return false; }
            }
        }
        return false;
    }
}
