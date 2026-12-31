package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import org.lwjgl.glfw.GLFW;

public class Reach extends Module {
    private final NumberSetting amount = number("Amount", 3.0, 3.5, 0.1, 3.12);
    private final BooleanSetting onlyWhileMining = bool("OnlyWhileMining", false);
    private final NumberSetting chance = number("Chance", 0, 100, 1, 100);

    public Reach() {
        super("reach", "Reach", "Extends interaction distance.", Category.COMBAT, GLFW.GLFW_KEY_E);
    }

    private EntityAttributeInstance attr() {
        if (mc.player == null) return null;
        return mc.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (onlyWhileMining.get() && (mc.interactionManager == null || !mc.interactionManager.isBreakingBlock())) return;
        if (mc.player.getRandom().nextInt(100) >= chance.get().intValue()) return;
        EntityAttributeInstance a = attr();
        if (a != null) a.setBaseValue(amount.get());
    }

    @Override
    public void onDisable() {
        EntityAttributeInstance a = attr();
        if (a != null) a.setBaseValue(3.0);
    }
}
