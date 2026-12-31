package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerBot extends Module {
    private final NumberSetting cps = number("CPS", 1, 20, 1, 10);
    private final NumberSetting delay = number("Delay", 0, 220, 5, 15);
    private final BooleanSetting onlyCrit = bool("OnlyCrit", false);
    private final BooleanSetting hold = bool("Hold", false);
    private long lastAttack = 0L;

    public TriggerBot() {
        super("trigger_bot", "TriggerBot", "Clicks the instant a crosshair raycast lands on a target.", Category.COMBAT, GLFW.GLFW_KEY_T);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (hold.get() && !mc.options.attackKey.isPressed()) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (target == null || target == mc.player || !target.isAlive()) return;
        if (onlyCrit.get() && mc.player.getVelocity().y >= 0.0) return;

        long now = System.currentTimeMillis();
        if (now - lastAttack < delay.get().longValue()) return;

        double threshold = Math.min(1.0, cps.get() / 20.0);
        if (mc.player.getAttackCooldownProgress(0.5F) < threshold) return;

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastAttack = now;
    }
}
