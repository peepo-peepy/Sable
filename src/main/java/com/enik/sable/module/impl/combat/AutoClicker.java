package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class AutoClicker extends Module {
    private final NumberSetting cps = number("CPS", 1, 20, 1, 8);
    private final NumberSetting jitter = number("Jitter", 0, 4, 1, 1);
    private final BooleanSetting hold = bool("Hold", true);
    private final BooleanSetting whileEating = bool("WhileEating", false);

    public AutoClicker() {
        super("auto_clicker", "AutoClicker", "Sustained click automation with optional jitter.", Category.COMBAT, GLFW.GLFW_KEY_J);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (hold.get() && !mc.options.attackKey.isPressed()) return;
        if (whileEating.get() && mc.player.isUsingItem()) return;

        double threshold = Math.min(1.0, cps.get() / 20.0);
        if (mc.player.getAttackCooldownProgress(0.5F) < threshold) return;

        double j = jitter.get();
        if (j > 0.0) {
            mc.player.setYaw(mc.player.getYaw() + (float) ((Math.random() - 0.5) * j * 0.5));
            mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + (float) ((Math.random() - 0.5) * j * 0.5), -90.0F, 90.0F));
        }

        if (mc.crosshairTarget instanceof EntityHitResult hit) {
            mc.interactionManager.attackEntity(mc.player, hit.getEntity());
            mc.player.swingHand(Hand.MAIN_HAND);
        } else if (mc.crosshairTarget instanceof BlockHitResult hit) {
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
