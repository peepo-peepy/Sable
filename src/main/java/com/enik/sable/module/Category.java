package com.enik.sable.module;

import com.enik.sable.gui.Icons;

public enum Category {
    COMBAT("Combat", Icons.SWORD),
    MOVEMENT("Movement", Icons.WRENCH),
    PLAYER("Player", Icons.GEAR),
    RENDER("Render", Icons.EYE),
    WORLD("World", Icons.GLOBE),
    MISC("Misc", Icons.GRID);

    private final String displayName;
    private final String[] icon;

    Category(String displayName, String[] icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() { return displayName; }
    public String[] getIcon() { return icon; }
}
