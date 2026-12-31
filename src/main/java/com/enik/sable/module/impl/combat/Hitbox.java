package com.enik.sable.module.impl.combat;

import com.enik.sable.module.Category;
import com.enik.sable.module.Module;
import com.enik.sable.module.setting.BooleanSetting;
import com.enik.sable.module.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class Hitbox extends Module {
    private final NumberSetting horizontal = number("Horizontal", 0.5, 1.5, 0.05, 1.1);
    private final NumberSetting vertical = number("Vertical", 0.5, 2.0, 0.05, 1.1);
    private final BooleanSetting onlyPlayers = bool("OnlyPlayers", false);

    public Hitbox() {
        super("hitbox", "Hitbox", "Widens the client-side target box.", Category.COMBAT, GLFW.GLFW_KEY_H);
    }

    public double horizontal() { return horizontal.get(); }
    public double vertical() { return vertical.get(); }
    public boolean onlyPlayers() { return onlyPlayers.get(); }
}
