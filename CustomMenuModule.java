package dev.lumen.client.module.modules;

import dev.lumen.client.module.Category;
import dev.lumen.client.module.Module;

public final class CustomMenuModule extends Module {
    public CustomMenuModule() {
        super("custom_menu", "Custom Menu", "Minimal main menu", Category.VISUAL, true);
    }
}
