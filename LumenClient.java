package dev.lumen.client;

import dev.lumen.client.config.ConfigManager;
import dev.lumen.client.gui.ClickGuiScreen;
import dev.lumen.client.hud.HudRenderer;
import dev.lumen.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LumenClient implements ClientModInitializer {
    public static final String MOD_ID = "lumenclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("Lumen Client");

    private static final String KEY_CATEGORY = "category.lumenclient";
    private static final ModuleManager MODULES = new ModuleManager();

    private static KeyBinding clickGuiKey;
    private static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lumenclient.clickgui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KEY_CATEGORY));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lumenclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KEY_CATEGORY));

        ConfigManager.load(MODULES);

        HudLayerRegistrationCallback.EVENT.register(drawer -> drawer.attachLayerBefore(
                IdentifiedLayer.CHAT,
                Identifier.of(MOD_ID, "hud"),
                (context, tickCounter) -> HudRenderer.render(context)));

        ClientTickEvents.END_CLIENT_TICK.register(LumenClient::onTick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save(MODULES));

        LOGGER.info("Loaded {} modules", MODULES.all().size());
    }

    private static void onTick(MinecraftClient client) {
        while (clickGuiKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new ClickGuiScreen());
            }
        }
    }

    public static ModuleManager modules() {
        return MODULES;
    }

    public static KeyBinding clickGuiKey() {
        return clickGuiKey;
    }

    /**
     * Reads the physical key state: vanilla also binds C (save hotbar) and only one binding per
     * key receives events, so KeyBinding#isPressed would be unreliable here.
     */
    public static boolean isZoomKeyDown() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (zoomKey == null || client.currentScreen != null || client.player == null) {
            return false;
        }
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(zoomKey);
        long window = client.getWindow().getHandle();
        if (key.getCode() < 0) {
            return false;
        }
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
        }
        return key.getCategory() == InputUtil.Type.KEYSYM && InputUtil.isKeyPressed(window, key.getCode());
    }
}
