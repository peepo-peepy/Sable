package com.enik.sable;

import com.enik.sable.gui.ClickGuiScreen;
import com.enik.sable.module.Module;
import com.enik.sable.module.ModuleRegistry;
import com.enik.sable.module.impl.combat.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SableClient implements ClientModInitializer {
    public static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        ModuleRegistry.register(new KillAura());
        ModuleRegistry.register(new CritAura());
        ModuleRegistry.register(new AimAssist());
        ModuleRegistry.register(new TriggerBot());
        ModuleRegistry.register(new Velocity());
        ModuleRegistry.register(new Reach());
        ModuleRegistry.register(new Hitbox());
        ModuleRegistry.register(new AutoClicker());
        ModuleRegistry.register(new WTap());
        ModuleRegistry.register(new STap());
        ModuleRegistry.register(new ShieldDisabler());
        ModuleRegistry.register(new MaceSlam());
        ModuleRegistry.register(new BowAimbot());
        ModuleRegistry.register(new AutoTotem());
        ModuleRegistry.register(new Backtrack());

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sable.clickgui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.START_CLIENT_TICK.register(client -> Module.tickSyntheticInput());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (guiKey.wasPressed()) client.setScreen(new ClickGuiScreen());
            if (client.player != null) {
                ModuleRegistry.dispatchTick();
            } else {
                Module.resetSyntheticInput();
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int x = mc.getWindow().getScaledWidth() - 4;
            int y = 4;
            int i = 0;
            for (Module m : ModuleRegistry.all().values()) {
                if (!m.isEnabled()) continue;
                int color = (i++ % 2 == 0) ? 0xFFC39BFF : 0xFF9A7BEA;
                Text label = Text.literal(m.name());
                int w = mc.textRenderer.getWidth(label);
                ctx.drawTextWithShadow(mc.textRenderer, label, x - w, y, color);
                y += mc.textRenderer.fontHeight + 1;
            }
        });
    }
}
