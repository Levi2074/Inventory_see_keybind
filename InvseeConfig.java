package de.invseekey;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public class InvseeConfig {

    public static final double MIN_DISTANCE = 1.0;
    public static final double MAX_DISTANCE_LIMIT = 256.0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static InvseeConfig instance = new InvseeConfig();

    /** Maximale Entfernung in Blöcken. */
    public double maxDistance = 6.0;

    /** true = Keybind funktioniert nur, wenn du den Spieler anschaust. false = nächster Spieler. */
    public boolean requireLookAt = false;

    public static InvseeConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("invsee-keybind.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                try (Reader reader = Files.newBufferedReader(p)) {
                    InvseeConfig loaded = GSON.fromJson(reader, InvseeConfig.class);
                    if (loaded != null) {
                        instance = loaded;
                    }
                }
            }
            instance.clamp();
            save();
        } catch (Exception e) {
            System.err.println("[invseekey] Konfig konnte nicht geladen werden: " + e);
        }
    }

    public static void save() {
        try {
            instance.clamp();
            Files.writeString(path(), GSON.toJson(instance));
        } catch (Exception e) {
            System.err.println("[invseekey] Konfig konnte nicht gespeichert werden: " + e);
        }
    }

    private void clamp() {
        if (Double.isNaN(maxDistance)) {
            maxDistance = 6.0;
        }
        maxDistance = Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE_LIMIT, maxDistance));
    }
}
