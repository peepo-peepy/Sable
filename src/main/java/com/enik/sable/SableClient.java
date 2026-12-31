package com.enik.sable;
import com.enik.sable.module.ModuleRegistry;
import com.enik.sable.registry.GeneratedRegistry;
import net.fabricmc.api.ClientModInitializer;
public final class SableClient implements ClientModInitializer {
    private static final ModuleRegistry MODULES=new ModuleRegistry();
    @Override public void onInitializeClient(){GeneratedRegistry.registerAll(MODULES);}
    public static ModuleRegistry getModules(){return MODULES;}
}
