package dev.lumen.client.module;

import dev.lumen.client.hud.HudModule;
import dev.lumen.client.hud.modules.ArmorHud;
import dev.lumen.client.hud.modules.CoordinatesHud;
import dev.lumen.client.hud.modules.FpsHud;
import dev.lumen.client.hud.modules.KeystrokesHud;
import dev.lumen.client.hud.modules.PingHud;
import dev.lumen.client.module.modules.CustomMenuModule;
import dev.lumen.client.module.modules.ZoomModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final List<HudModule> hudModules = new ArrayList<>();
    private final ZoomModule zoom;
    private final CustomMenuModule customMenu;

    public ModuleManager() {
        register(new FpsHud());
        register(new PingHud());
        register(new CoordinatesHud());
        register(new KeystrokesHud());
        register(new ArmorHud());
        zoom = register(new ZoomModule());
        customMenu = register(new CustomMenuModule());
    }

    private <T extends Module> T register(T module) {
        modules.add(module);
        if (module instanceof HudModule hud) {
            hudModules.add(hud);
        }
        return module;
    }

    public List<Module> all() {
        return Collections.unmodifiableList(modules);
    }

    public List<HudModule> hud() {
        return Collections.unmodifiableList(hudModules);
    }

    /** Modules of one category, or every module when {@code category} is null. */
    public List<Module> inCategory(Category category) {
        if (category == null) {
            return all();
        }
        return modules.stream().filter(module -> module.category() == category).toList();
    }

    public ZoomModule zoom() {
        return zoom;
    }

    public CustomMenuModule customMenu() {
        return customMenu;
    }
}
