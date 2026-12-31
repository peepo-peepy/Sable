package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class WTap extends Module {
    private final NumberSetting holdTicks = number("HoldTicks", 1, 5, 1, 2);
    private final NumberSetting chance = number("Chance", 0, 100, 1, 100);
    private final BooleanSetting onlyOnSwing = bool("OnlyOnSwing", false);
    private int cut;

    public WTap() {
        super("wtap", "WTap", "Brief strafe-cut after a hit to reset knockback.", Category.COMBAT, GLFW.GLFW_KEY_W);
    }

    @Override
    public void onSwing() {
        if (mc.player == null) return;
        if (mc.player.getRandom().nextInt(100) >= chance.get().intValue()) return;
        if (onlyOnSwing.get() && mc.player.handSwingTicks <= 0) return;
        cut = holdTicks.get().intValue();
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (cut > 0) {
            cut--;
            Vec3d v = mc.player.getVelocity();
            mc.player.setVelocity(v.x * 0.35, v.y, v.z * 0.35);
            mc.player.setSprinting(false);
        }
    }
}
