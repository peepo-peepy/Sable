package com.enik.sable.module;

import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleRegistry {
    private static final Map<String, Module> MODULES = new LinkedHashMap<>();

    private ModuleRegistry() {}

    public static void register(Module m) {
        MODULES.put(m.id(), m);
    }

    public static Module get(String id) {
        return MODULES.get(id);
    }

    public static Map<String, Module> all() {
        return Collections.unmodifiableMap(MODULES);
    }

    public static List<Module> getByCategory(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES.values()) {
            if (m.category() == category) out.add(m);
        }
        return out;
    }

    public static void dispatchTick() {
        for (Module m : MODULES.values()) {
            if (m.isEnabled()) m.onTick();
        }
    }

    public static void dispatchSwing() {
        for (Module m : MODULES.values()) {
            if (m.isEnabled()) m.onSwing();
        }
    }

    public static void dispatchAttack(Entity target) {
        for (Module m : MODULES.values()) {
            if (m.isEnabled()) m.onAttack(target);
        }
    }
}
