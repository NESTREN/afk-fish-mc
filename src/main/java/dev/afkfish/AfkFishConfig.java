package dev.afkfish;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AfkFishConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("afk-fish.json");

    public boolean autoStartNearWater = true;
    public int scanRadius = 5;
    public int recastDelayTicks = 14;
    public boolean showActionBarState = true;

    private static AfkFishConfig instance = new AfkFishConfig();

    private AfkFishConfig() {
    }

    public static AfkFishConfig get() {
        return instance;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(FILE)) {
            instance = GSON.fromJson(reader, AfkFishConfig.class);
            if (instance == null) {
                instance = new AfkFishConfig();
            }
        } catch (IOException e) {
            AfkFishMod.LOGGER.error("Failed to load config, using defaults", e);
            instance = new AfkFishConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            AfkFishMod.LOGGER.error("Failed to save config", e);
        }
    }
}
