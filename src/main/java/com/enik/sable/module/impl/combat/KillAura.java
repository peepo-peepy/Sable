package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.ModeSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class KillAura extends Module {
    private final NumberSetting range = number("Range", 2.8, 3.6, 0.1, 3.1);
    private final NumberSetting cps = number("CPS", 8, 14, 1, 11);
    private final ModeSetting mode = mode("Mode", "Vanilla", "Vanilla", "Rotate", "Silent");
    private final ModeSetting target = mode("Target", "Distance", "Distance", "Health", "Angle");
    private final BooleanSetting throughWalls = bool("ThroughWalls", false);
    private final BooleanSetting swing = bool("Swing", true);

    public KillAura() {
        super("kill_aura", "KillAura", "Rotates and swings at the nearest in-range target.", Category.COMBAT, GLFW.GLFW_KEY_R);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        double r = range.get();

        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity)) continue;
            if (e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())) continue;
            double d = mc.player.squaredDistanceTo(e);
            if (d > r * r) continue;
            if (!throughWalls.get() && !mc.player.canSee(e)) continue;

            double score = switch (target.get()) {
                case "Health" -> ((LivingEntity) e).getHealth();
                case "Angle" -> angleTo(e);
                default -> d;
            };
            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }

        if (best == null) return;
        if (!"Silent".equals(mode.get())) aimAt(best);

        double threshold = Math.min(1.0, cps.get() / 20.0);
        if (mc.player.getAttackCooldownProgress(0.5F) >= threshold) {
            mc.interactionManager.attackEntity(mc.player, best);
            if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
