package com.enik.sable.gui;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.ModuleRegistry;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ClickGuiScreen extends Screen {
    private Category selected = Category.COMBAT;
    private static final int PANEL_W = 520;
    private static final int PANEL_H = 340;

    public ClickGuiScreen() {
        super(Text.literal("Sable"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid Screen.renderBackground(): on 1.21.11 it requests the world blur,
        // which can already have been applied during this frame.
        context.fill(0, 0, width, height, 0x90050812);

        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF00B0C14);
        context.fill(left, top, left + PANEL_W, top + 34, 0xFF151827);
        context.drawText(textRenderer, "SABLE", left + 14, top + 12, 0xFFC39BFF, false);

        int tabX = left + 14;
        int tabY = top + 50;
        for (Category category : Category.values()) {
            String name = category.getDisplayName();
            int color = category == selected ? 0xFFC39BFF : 0xFF9295A5;
            context.drawText(textRenderer, name, tabX, tabY, color, false);
            tabX += textRenderer.getWidth(name) + 18;
        }

        int rowY = top + 82;
        for (Module module : ModuleRegistry.getByCategory(selected)) {
            int color = module.isEnabled() ? 0xFFC39BFF : 0xFFE2E4EC;
            context.fill(left + 14, rowY - 5, left + PANEL_W - 14, rowY + 20, 0xFF171B2A);
            context.drawText(textRenderer, module.name(), left + 24, rowY + 2, color, false);
            context.drawText(textRenderer, module.isEnabled() ? "ON" : "OFF",
                    left + PANEL_W - 48, rowY + 2, color, false);
            rowY += 31;
        }

        context.drawText(textRenderer, "Right Shift to close",
                left + 14, top + PANEL_H - 20, 0xFF777B8D, false);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        double mouseX = click.x();
        double mouseY = click.y();
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;

        int tabX = left + 14;
        int tabY = top + 50;
        for (Category category : Category.values()) {
            int tabW = textRenderer.getWidth(category.getDisplayName()) + 18;
            if (mouseX >= tabX && mouseX <= tabX + tabW
                    && mouseY >= tabY - 5 && mouseY <= tabY + 14) {
                selected = category;
                return true;
            }
            tabX += tabW;
        }

        int rowY = top + 82;
        for (Module module : ModuleRegistry.getByCategory(selected)) {
            if (mouseX >= left + 14 && mouseX <= left + PANEL_W - 14
                    && mouseY >= rowY - 5 && mouseY <= rowY + 20) {
                module.toggle();
                return true;
            }
            rowY += 31;
        }
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
