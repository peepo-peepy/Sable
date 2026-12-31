package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Backtrack extends Module {
    private final NumberSetting ticks = number("Ticks", 1, 8, 1, 3);
    private final BooleanSetting onlyWhenTargeting = bool("OnlyWhenTargeting", false);
    private final BooleanSetting visualBox = bool("VisualBox", false);
    private final Map<UUID, Deque<Vec3d>> history = new HashMap<>();

    public Backtrack() {
        super("backtrack", "Backtrack", "Buffers and replays enemy positions for a window of time.", Category.COMBAT, GLFW.GLFW_KEY_K);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        int max = ticks.get().intValue();
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity) || e == mc.player || !e.isAlive()) continue;
            Deque<Vec3d> q = history.computeIfAbsent(e.getUuid(), k -> new ArrayDeque<Vec3d>());
            q.addLast(e.getEntityPos());
            while (q.size() > max) q.removeFirst();
        }
    }

    @Override
    public void onDisable() {
        history.clear();
    }

    public Vec3d delayedPos(Entity entity) {
        if (mc.player == null || entity == mc.player) return entity.getEntityPos();
        if (onlyWhenTargeting.get() && !(mc.crosshairTarget instanceof EntityHitResult)) return entity.getEntityPos();
        Deque<Vec3d> q = history.get(entity.getUuid());
        if (q == null || q.isEmpty()) return entity.getEntityPos();
        return q.peekFirst();
    }

    public boolean visualBox() { return visualBox.get(); }
}
