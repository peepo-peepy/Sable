package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class STap extends Module {
    private final NumberSetting holdTicks = number("HoldTicks", 1, 4, 1, 2);
    private final NumberSetting chance = number("Chance", 0, 100, 1, 100);
    private final BooleanSetting onlyCrit = bool("OnlyCrit", false);
    private int tap;

    public STap() {
        super("stap", "STap", "Holds S for a tick-perfect knockback reset.", Category.COMBAT, GLFW.GLFW_KEY_S);
    }

    @Override
    public void onSwing() {
        if (mc.player == null) return;
        if (mc.player.getRandom().nextInt(100) >= chance.get().intValue()) return;
        if (onlyCrit.get() && mc.player.getVelocity().y >= 0.0) return;
        tap = holdTicks.get().intValue();
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (tap > 0) {
            tap--;
            double rad = Math.toRadians(mc.player.getYaw());
            Vec3d v = mc.player.getVelocity();
            mc.player.setVelocity(v.x + Math.sin(rad) * 0.12, v.y, v.z - Math.cos(rad) * 0.12);
            mc.player.setSprinting(false);
        }
    }
}
