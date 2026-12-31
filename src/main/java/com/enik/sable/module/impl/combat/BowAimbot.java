package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.ModeSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class BowAimbot extends Module {
    private final NumberSetting prediction = number("Prediction", 0, 20, 1, 8);
    private final NumberSetting gravityComp = number("GravityComp", 0, 100, 1, 85);
    private final BooleanSetting onlyWhileDrawing = bool("OnlyWhileDrawing", true);
    private final ModeSetting targetMode = mode("Target", "Nearest", "Nearest", "LowestHealth");

    public BowAimbot() {
        super("bow_aimbot", "BowAimbot", "Ballistic prediction with gravity compensation for arrows.", Category.COMBAT, GLFW.GLFW_KEY_B);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        boolean drawing = mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.BOW);
        if (onlyWhileDrawing.get() && !drawing) return;

        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity)) continue;
            if (e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())) continue;
            double d = mc.player.squaredDistanceTo(e);
            if (d > 900.0) continue;
            double score = "LowestHealth".equals(targetMode.get()) ? ((LivingEntity) e).getHealth() : d;
            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }
        if (best == null) return;

        double ticks = prediction.get();
        Vec3d aim = best.getEntityPos().add(best.getVelocity().multiply(ticks));
        Vec3d eye = mc.player.getEyePos();
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);

        double drop = 0.5 * 0.05 * ticks * ticks * (gravityComp.get() / 100.0);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy + drop, h));

        mc.player.setYaw(yaw);
        mc.player.setPitch(MathHelper.clamp(pitch, -90.0F, 90.0F));
    }
}
