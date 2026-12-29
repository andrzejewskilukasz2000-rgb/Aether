package dev.lumen.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import dev.lumen.client.LumenClient;
import dev.lumen.client.module.Module;
import dev.lumen.client.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumenclient.json");

    private ConfigManager() {
    }

    public static void load(ModuleManager modules) {
        if (!Files.exists(FILE)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null) {
                return;
            }
            for (Module module : modules.all()) {
                if (root.has(module.id()) && root.get(module.id()).isJsonObject()) {
                    module.read(root.getAsJsonObject(module.id()));
                }
            }
        } catch (IOException | JsonParseException | IllegalStateException
                 | UnsupportedOperationException | NumberFormatException e) {
            LumenClient.LOGGER.warn("Could not read {}, using defaults", FILE, e);
        }
    }

    public static void save(ModuleManager modules) {
        JsonObject root = new JsonObject();
        for (Module module : modules.all()) {
            JsonObject json = new JsonObject();
            module.write(json);
            root.add(module.id(), json);
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException e) {
            LumenClient.LOGGER.warn("Could not save {}", FILE, e);
        }
    }
}
