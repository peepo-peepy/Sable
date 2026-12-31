package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class AutoClicker extends Module {
    private final NumberSetting cps = number("CPS", 1, 20, 1, 8);
    private final NumberSetting jitter = number("Jitter", 0, 4, 1, 1);
    private final BooleanSetting hold = bool("Hold", true);
    private final BooleanSetting whileEating = bool("WhileEating", false);
    private long lastClickNanos;

    public AutoClicker() {
        super("auto_clicker", "AutoClicker", "Queues vanilla left-click input at the selected rate.", Category.COMBAT, GLFW.GLFW_KEY_J);
    }

    @Override
    public void onEnable() { lastClickNanos = 0L; }

    @Override
    public void onDisable() { lastClickNanos = 0L; }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (hold.get() && !mc.options.attackKey.isPressed()) return;
        if (!whileEating.get() && mc.player.isUsingItem()) return;

        long now = System.nanoTime();
        long interval = (long) (1_000_000_000.0 / cps.get());
        if (lastClickNanos != 0L && now - lastClickNanos < interval) return;
        if (mc.player.getAttackCooldownProgress(0.5F) < 0.9F) return;

        double amount = jitter.get();
        if (amount > 0.0) {
            mc.player.setYaw(mc.player.getYaw() + (float) ((Math.random() - 0.5) * amount * 0.5));
            mc.player.setPitch(MathHelper.clamp(mc.player.getPitch()
                    + (float) ((Math.random() - 0.5) * amount * 0.5), -90.0F, 90.0F));
        }

        simulateLeftClick();
        lastClickNanos = now;
    }
}
