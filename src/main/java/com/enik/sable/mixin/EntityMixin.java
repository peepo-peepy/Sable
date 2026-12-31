package com.enik.sable.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Deliberately has no collision-box overrides. Keeping client entity geometry
 * vanilla avoids client/server disagreement during target and movement checks.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
}
