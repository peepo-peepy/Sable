package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Velocity extends Module {
    private final NumberSetting horizontal = number("Horizontal", 0, 100, 1, 0);
    private final NumberSetting vertical = number("Vertical", 0, 100, 1, 0);
    private final NumberSetting chance = number("Chance", 0, 100, 1, 100);
    private final BooleanSetting onlyWhenTargeting = bool("OnlyWhenTargeting", false);
    private boolean wasHurt;

    public Velocity() {
        super("velocity", "Velocity", "Modifies incoming knockback.", Category.COMBAT, GLFW.GLFW_KEY_V);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        boolean hurt = mc.player.hurtTime > 0;

        if (hurt && !wasHurt) {
            boolean skip = onlyWhenTargeting.get() && !(mc.crosshairTarget instanceof EntityHitResult);
            if (!skip && mc.player.getRandom().nextInt(100) < chance.get().intValue()) {
                Vec3d v = mc.player.getVelocity();
                double h = horizontal.get() / 100.0;
                double vert = vertical.get() / 100.0;
                mc.player.setVelocity(v.x * h, v.y * vert, v.z * h);
            }
        }
        wasHurt = hurt;
    }
}
