package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.ModeSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import org.lwjgl.glfw.GLFW;

public class CritAura extends Module {
    private final NumberSetting chance = number("Chance", 0, 100, 1, 85);
    private final ModeSetting jumpTiming = mode("JumpTiming", "Vanilla", "Vanilla", "Reverse");
    private final BooleanSetting onlyWhenFalling = bool("OnlyWhenFalling", true);
    private int jumpDelay = 0;

    public CritAura() {
        super("crit_aura", "CritAura", "Times jumps for guaranteed critical hits on the next swing.", Category.COMBAT, GLFW.GLFW_KEY_C);
    }

    @Override
    public void onAttack(Entity target) {
        if (mc.player == null) return;
        if (mc.player.getRandom().nextInt(100) >= chance.get().intValue()) return;
        if (onlyWhenFalling.get() && mc.player.getVelocity().y > 0.0) return;
        if (!mc.player.isOnGround()) return;
        if ("Reverse".equals(jumpTiming.get())) jumpDelay = 1;
        else mc.player.jump();
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (jumpDelay > 0) {
            jumpDelay--;
            if (jumpDelay == 0 && mc.player.isOnGround()) mc.player.jump();
        }
    }
}
