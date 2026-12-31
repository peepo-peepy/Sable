package com.enik.sable.gui;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.ModuleRegistry;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private Category selected = Category.COMBAT;
    private int scrollOffset = 0;

    private static final int BASE_PANEL_W = 520;
    private static final int BASE_PANEL_H = 340;
    private static final int ROW_H = 29;
    private static final int BODY_TOP = 80;
    private static final int FOOTER_H = 30;

    public ClickGuiScreen() {
        super(Text.literal("Sable"));
    }

    private int panelWidth() {
        return Math.max(260, Math.min(BASE_PANEL_W, width - 20));
    }

    private int panelHeight() {
        return Math.max(180, Math.min(BASE_PANEL_H, height - 20));
    }

    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int bodyBottom() { return top() + panelHeight() - FOOTER_H; }
    private int visibleRows() { return Math.max(1, (bodyBottom() - (top() + BODY_TOP)) / ROW_H); }

    private int maxScroll() {
        return Math.max(0, ModuleRegistry.getByCategory(selected).size() - visibleRows());
    }

    private void clampScroll() {
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll()));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid requesting the world blur twice in one frame.
        context.fill(0, 0, width, height, 0x90050812);

        int panelW = panelWidth();
        int panelH = panelHeight();
        int x = left();
        int y = top();
        int right = x + panelW;
        int bottom = y + panelH;

        context.fill(x, y, right, bottom, 0xF00B0C14);
        context.fill(x, y, right, y + 34, 0xFF151827);
        context.fill(x + 1, y + 34, right - 1, y + 35, 0xFF30364A);
        context.drawText(textRenderer, "SABLE", x + 14, y + 12, 0xFFC39BFF, false);
        context.drawText(textRenderer, "CLIENT", x + 66, y + 12, 0xFF777F98, false);

        int tabX = x + 14;
        int tabY = y + 51;
        for (Category category : Category.values()) {
            String name = category.getDisplayName();
            int tabW = textRenderer.getWidth(name) + 18;
            boolean active = category == selected;
            if (active) {
                context.fill(tabX - 6, tabY - 5, tabX + tabW - 5, tabY + 15, 0xFF25213A);
                context.fill(tabX - 6, tabY + 14, tabX + tabW - 5, tabY + 16, 0xFFC39BFF);
            }
            context.drawText(textRenderer, name, tabX, tabY, active ? 0xFFC39BFF : 0xFF9295A5, false);
            tabX += tabW;
        }

        List<Module> modules = ModuleRegistry.getByCategory(selected);
        clampScroll();
        int bodyTop = y + BODY_TOP;
        int bodyBottom = bodyBottom();
        context.fill(x + 10, bodyTop - 7, right - 10, bodyBottom, 0xFF0D111C);
        context.enableScissor(x + 10, bodyTop - 7, right - 10, bodyBottom);

        int rowY = bodyTop;
        for (int i = scrollOffset; i < modules.size() && rowY + ROW_H <= bodyBottom + ROW_H; i++) {
            Module module = modules.get(i);
            boolean enabled = module.isEnabled();
            int rowBottom = rowY + ROW_H - 3;
            context.fill(x + 14, rowY - 4, right - 14, rowBottom, enabled ? 0xFF202039 : 0xFF171B2A);
            if (enabled) context.fill(x + 14, rowY - 4, x + 17, rowBottom, 0xFFC39BFF);
            context.drawText(textRenderer, module.name(), x + 25, rowY + 3,
                    enabled ? 0xFFC39BFF : 0xFFE2E4EC, false);
            String state = enabled ? "ON" : "OFF";
            int stateWidth = textRenderer.getWidth(state);
            context.drawText(textRenderer, state, right - 27 - stateWidth, rowY + 3,
                    enabled ? 0xFFC39BFF : 0xFF777B8D, false);
            rowY += ROW_H;
        }
        context.disableScissor();

        context.fill(x + 10, bottom - FOOTER_H, right - 10, bottom - FOOTER_H + 1, 0xFF252A3A);
        String count = modules.isEmpty() ? "NO MODULES" : (scrollOffset + 1) + "–"
                + Math.min(modules.size(), scrollOffset + visibleRows()) + " / " + modules.size();
        context.drawText(textRenderer, count, x + 14, bottom - 19, 0xFF777B8D, false);
        String hint = "Scroll to browse  •  Right Shift to close";
        int hintWidth = textRenderer.getWidth(hint);
        if (hintWidth < panelW - 40) {
            context.drawText(textRenderer, hint, right - hintWidth - 14, bottom - 19, 0xFF777B8D, false);
        } else {
            context.drawText(textRenderer, "Right Shift to close", right - 116, bottom - 19, 0xFF777B8D, false);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        double mouseX = click.x();
        double mouseY = click.y();
        int x = left();
        int y = top();
        int right = x + panelWidth();

        int tabX = x + 14;
        int tabY = y + 51;
        for (Category category : Category.values()) {
            int tabW = textRenderer.getWidth(category.getDisplayName()) + 18;
            if (mouseX >= tabX - 6 && mouseX <= tabX + tabW - 5
                    && mouseY >= tabY - 5 && mouseY <= tabY + 16) {
                selected = category;
                scrollOffset = 0;
                return true;
            }
            tabX += tabW;
        }

        int bodyTop = y + BODY_TOP;
        int bodyBottom = bodyBottom();
        if (mouseX >= x + 10 && mouseX <= right - 10
                && mouseY >= bodyTop - 7 && mouseY < bodyBottom) {
            int row = (int) ((mouseY - bodyTop) / ROW_H);
            if (row >= 0) {
                List<Module> modules = ModuleRegistry.getByCategory(selected);
                int index = scrollOffset + row;
                if (index < modules.size()) modules.get(index).toggle();
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int x = left();
        int y = top();
        if (mouseX >= x && mouseX <= x + panelWidth()
                && mouseY >= y + BODY_TOP - 8 && mouseY <= bodyBottom()) {
            scrollOffset -= (int) Math.signum(verticalAmount);
            clampScroll();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
