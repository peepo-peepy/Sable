package com.enik.sable.mixin;

import com.enik.sable.module.ModuleRegistry;
import com.enik.sable.module.impl.combat.Backtrack;
import com.enik.sable.module.impl.combat.Hitbox;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void sable_modifyBox(CallbackInfoReturnable<Box> cir) {
        Entity self = (Entity) (Object) this;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || self == mc.player) return;

        Box box = cir.getReturnValue();

        Backtrack bt = (Backtrack) ModuleRegistry.get("backtrack");
        if (bt != null && bt.isEnabled() && self instanceof PlayerEntity) {
            Vec3d delayed = bt.delayedPos(self);
            Vec3d delta = delayed.subtract(self.getEntityPos());
            if (delta.lengthSquared() > 0.0001) {
                box = box.offset(delta.x, delta.y, delta.z);
            }
        }

        Hitbox hb = (Hitbox) ModuleRegistry.get("hitbox");
        if (hb != null && hb.isEnabled() && self instanceof LivingEntity) {
            boolean allowed = !hb.onlyPlayers() || self instanceof PlayerEntity;
            if (allowed) {
                double hs = hb.horizontal();
                double vs = hb.vertical();
                double w = box.maxX - box.minX;
                double h = box.maxY - box.minY;
                double ex = (hs - 1.0) * w * 0.5;
                box = new Box(
                        box.minX - ex, box.minY, box.minZ - ex,
                        box.maxX + ex, box.minY + h * vs, box.maxZ + ex
                );
            }
        }

        cir.setReturnValue(box);
    }
}
