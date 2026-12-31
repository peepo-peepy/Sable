package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.ModeSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class ShieldDisabler extends Module {
    private final ModeSetting mode = mode("Mode", "Switch", "Switch", "Angle");
    private final NumberSetting slot = number("Slot", 0, 8, 1, 1);
    private final NumberSetting delay = number("Delay", 0, 120, 5, 30);
    private long last = 0L;

    public ShieldDisabler() {
        super("shield_disabler", "ShieldDisabler", "Auto-switches weapon or angles to break a raised shield.", Category.COMBAT, GLFW.GLFW_KEY_D);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (!(target instanceof PlayerEntity other)) return;

        boolean blocking = other.isBlocking() && other.getActiveItem().isOf(Items.SHIELD);
        if (!blocking) return;

        long now = System.currentTimeMillis();
        if (now - last < delay.get().longValue()) return;
        last = now;

        if ("Switch".equals(mode.get())) {
            mc.player.getInventory().setSelectedSlot(slot.get().intValue());
        } else {
            mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + 12.0F, -90.0F, 90.0F));
        }
    }
}
