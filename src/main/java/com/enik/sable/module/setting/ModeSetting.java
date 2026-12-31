// ModeSetting.java
package com.enik.sable.module.setting;

public final class ModeSetting extends Setting<String> {
    private final String[] modes;

    public ModeSetting(String name, String def, String... modes) {
        super(name, def);
        this.modes = modes;
    }

    public String[] modes() { return modes; }

    public void next() {
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(get())) {
                set(modes[(i + 1) % modes.length]);
                return;
            }
        }
    }
}
