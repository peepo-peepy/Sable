package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class AimAssist extends Module {
    private final NumberSetting strength = number("Strength", 0, 100, 1, 45);
    private final NumberSetting smoothing = number("Smoothing", 0.1, 1.0, 0.05, 0.6);
    private final NumberSetting yawBias = number("YawBias", -2, 2, 0.05, 0.0);
    private final NumberSetting pitchBias = number("PitchBias", -2, 2, 0.05, 0.0);
    private final NumberSetting maxAngle = number("MaxAngle", 30, 180, 5, 90);
    private final NumberSetting randomness = number("Randomness", 0, 5, 0.1, 0.8);

    public AimAssist() {
        super("aim_assist", "AimAssist", "Smooth, humanized aim smoothing toward the nearest valid target.", Category.COMBAT, GLFW.GLFW_KEY_A);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        Entity best = null;
        double bestAngle = maxAngle.get();
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity)) continue;
            if (e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())) continue;
            double a = angleTo(e);
            if (a < bestAngle) {
                bestAngle = a;
                best = e;
            }
        }
        if (best == null) return;

        Vec3d eye = mc.player.getEyePos();
        Vec3d c = best.getBoundingBox().getCenter();
        double dx = c.x - eye.x, dy = c.y - eye.y, dz = c.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);

        double ty = Math.toDegrees(Math.atan2(dz, dx)) - 90.0 + yawBias.get();
        double tp = -Math.toDegrees(Math.atan2(dy, h)) + pitchBias.get();

        double j = randomness.get();
        ty += (Math.random() - 0.5) * j;
        tp += (Math.random() - 0.5) * j;

        double factor = (strength.get() / 100.0) * MathHelper.clamp(smoothing.get(), 0.05, 1.0);
        double dYaw = MathHelper.wrapDegrees((float) (ty - mc.player.getYaw()));
        double dPitch = tp - mc.player.getPitch();

        mc.player.setYaw(mc.player.getYaw() + (float) (dYaw * factor));
        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + (float) (dPitch * factor), -90.0F, 90.0F));
    }
}
