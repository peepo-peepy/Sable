// BooleanSetting.java
package com.enik.sable.module.setting;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean def) { super(name, def); }
    public void toggle() { set(!get()); }
    @Override public String display() { return get() ? "ON" : "OFF"; }
}
