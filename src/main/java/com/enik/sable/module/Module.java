package com.enik.sable.module;
import com.enik.sable.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;
public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final String name, description;
    private final Category category;
    private final int key;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled, enabledByDefault;
    protected Module(String name, String description, Category category, int key) {
        this.name=name; this.description=description; this.category=category; this.key=key;
    }
    protected void add(Setting<?> setting) { setting.setOwner(this); settings.add(setting); }
    public final void toggle() { enabled=!enabled; if(enabled) onEnable(); else onDisable(); }
    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
    public void onSwing() {}
    public void onAttack() {}
    public final String getName(){return name;}
    public final String getDescription(){return description;}
    public final Category getCategory(){return category;}
    public final int getKey(){return key;}
    public final List<Setting<?>> getSettings(){return settings;}
    public final boolean isEnabled(){return enabled;}
    public final void setEnabledByDefault(boolean value){enabledByDefault=value;if(value)enabled=true;}
    public final boolean isEnabledByDefault(){return enabledByDefault;}
}
