package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class MaceSlam extends Module {
    private final NumberSetting fallDistance = number("FallDistance", 1.5, 4.0, 0.1, 2.0);
    private final BooleanSetting autoJump = bool("AutoJump", true);
    private final BooleanSetting onlyWhileFalling = bool("OnlyWhileFalling", true);

    public MaceSlam() {
        super("mace_slam", "MaceSlam", "Auto-timestamps a mace crouch-slam for a falling critical.", Category.COMBAT, GLFW.GLFW_KEY_M);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        boolean falling = mc.player.getVelocity().y < 0.0 && !mc.player.isOnGround();
        if (onlyWhileFalling.get() && !falling) return;
        if (mc.player.fallDistance < fallDistance.get()) return;
        if (autoJump.get() && mc.player.isOnGround()) mc.player.jump();
        if (falling) mc.player.setSneaking(true);
    }

    @Override
    public void onDisable() {
        if (mc.player != null) mc.player.setSneaking(false);
    }
}
