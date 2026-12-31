package com.enik.sable.module;

import com.enik.sable.module.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private static final InputUtil.Key LEFT_MOUSE =
            InputUtil.Type.MOUSE.createFromCode(GLFW.GLFW_MOUSE_BUTTON_LEFT);
    private static boolean syntheticReleasePending;

    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final int key;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String id, String name, String description, Category category, int key) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.key = key;
    }

    protected <T extends Setting<?>> T add(T s) {
        settings.add(s);
        return s;
    }

    protected NumberSetting number(String name, double min, double max, double step, double def) {
        return add(new NumberSetting(name, min, max, step, def));
    }

    protected BooleanSetting bool(String name, boolean def) {
        return add(new BooleanSetting(name, def));
    }

    protected ModeSetting mode(String name, String def, String... modes) {
        return add(new ModeSetting(name, def, modes));
    }

    /**
     * Queues a short left-button press in Minecraft's own key-binding state.
     * The vanilla input handler performs the interaction; no packet is built
     * or sent directly by Sable.
     */
    protected final void simulateLeftClick() {
        if (syntheticReleasePending) return;
        KeyBinding.setKeyPressed(LEFT_MOUSE, true);
        KeyBinding.onKeyPressed(LEFT_MOUSE);
        syntheticReleasePending = true;
    }

    /** Complete a queued click pulse at the start of the following client tick. */
    public static void tickSyntheticInput() {
        if (!syntheticReleasePending) return;
        KeyBinding.setKeyPressed(LEFT_MOUSE, false);
        syntheticReleasePending = false;
    }

    public static void resetSyntheticInput() {
        if (syntheticReleasePending) KeyBinding.setKeyPressed(LEFT_MOUSE, false);
        syntheticReleasePending = false;
    }

    public final void toggle() {
        enabled = !enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public void onSwing() {}
    public void onAttack(Entity target) {}

    public final String id() { return id; }
    public final String name() { return name; }
    public final String description() { return description; }
    public final Category category() { return category; }
    public final int key() { return key; }
    public final List<Setting<?>> settings() { return settings; }
    public final boolean isEnabled() { return enabled; }
    public final void setEnabled(boolean v) { if (v != enabled) toggle(); }

    protected void aimAt(Entity target) {
        if (mc.player == null) return;
        Vec3d eye = mc.player.getEyePos();
        Vec3d c = target.getBoundingBox().getCenter();
        double dx = c.x - eye.x, dy = c.y - eye.y, dz = c.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        mc.player.setYaw((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        mc.player.setPitch(MathHelper.clamp((float) (-Math.toDegrees(Math.atan2(dy, h))), -90.0F, 90.0F));
    }

    protected double angleTo(Entity target) {
        if (mc.player == null) return 180.0;
        Vec3d eye = mc.player.getEyePos();
        Vec3d c = target.getBoundingBox().getCenter();
        double dx = c.x - eye.x, dy = c.y - eye.y, dz = c.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        double ty = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        double tp = -Math.toDegrees(Math.atan2(dy, h));
        double dyaw = MathHelper.wrapDegrees((float) (ty - mc.player.getYaw()));
        double dp = tp - mc.player.getPitch();
        return Math.sqrt(dyaw * dyaw + dp * dp);
    }
}
