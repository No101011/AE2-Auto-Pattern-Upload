package com.gali.ae2_auto_pattern_upload.mixin.ae2;

import appeng.api.storage.data.IAEItemStack;
import appeng.client.gui.implementations.GuiMEMonitorable;
import appeng.client.gui.slots.VirtualMEMonitorableSlot;
import appeng.client.gui.slots.VirtualMESlot;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The NEI input hook already sends PacketScrollTransfer. Suppress only AE2's second, cursor-side action. */
@Mixin(value = GuiMEMonitorable.class, remap = false)
public abstract class TerminalWheelMixin {
    @Inject(method = "mouseWheelEvent(III)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void autoUpload$inventoryOnly(int x, int y, int delta, CallbackInfoReturnable<Boolean> result) {
        if (delta == 0 || !GuiScreen.func_146272_n()) return;
        VirtualMESlot slot = ((GuiMEMonitorable)(Object)this).getVirtualMESlotUnderMouse();
        if (slot instanceof VirtualMEMonitorableSlot && slot.getAEStack() instanceof IAEItemStack) {
            result.setReturnValue(Boolean.TRUE);
        }
    }
}
