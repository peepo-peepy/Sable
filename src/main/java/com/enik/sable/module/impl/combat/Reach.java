package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import org.lwjgl.glfw.GLFW;

public class Reach extends Module {
    private final BooleanSetting onlyWhileMining = bool("OnlyWhileMining", false);

    public Reach() {
        super("reach", "Reach", "Keeps interaction distance at the vanilla server-compatible value.", Category.COMBAT, GLFW.GLFW_KEY_E);
    }

    private EntityAttributeInstance attr() {
        if (mc.player == null) return null;
        return mc.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (onlyWhileMining.get() && (mc.interactionManager == null || !mc.interactionManager.isBreakingBlock())) return;
        EntityAttributeInstance a = attr();
        if (a != null) a.setBaseValue(3.0);
    }

    @Override
    public void onDisable() {
        EntityAttributeInstance a = attr();
        if (a != null) a.setBaseValue(3.0);
    }
}
