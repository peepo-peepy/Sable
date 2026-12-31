package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class AutoTotem extends Module {
    private final NumberSetting delay = number("Delay", 0, 400, 10, 80);
    private final BooleanSetting hotbarSlot = bool("HotbarSlot", true);
    private final BooleanSetting preventWhileEating = bool("PreventWhileEating", true);
    private long last = 0L;

    public AutoTotem() {
        super("auto_totem", "AutoTotem", "Keeps a totem slotted in the offhand.", Category.COMBAT, GLFW.GLFW_KEY_O);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (preventWhileEating.get() && mc.player.isUsingItem()) return;
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        long now = System.currentTimeMillis();
        if (now - last < delay.get().longValue()) return;

        var inv = mc.player.getInventory();
        int found = -1;
        for (int i = 0; i < 36; i++) {
            if (!hotbarSlot.get() && i < 9) continue;
            if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                found = i;
                break;
            }
        }
        if (found < 0) return;

        int handlerSlot = found < 9 ? 36 + found : found;
        int syncId = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, handlerSlot, 40, SlotActionType.SWAP, mc.player);
        last = now;
    }
}
