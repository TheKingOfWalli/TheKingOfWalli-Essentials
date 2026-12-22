package de.walli.essentials;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tkowessentials.json");
    public static Config INSTANCE = load();

    public boolean enabled = true;
    public boolean dropProtection = true;
    public int accent = 0;
    public float handScale = 1.0f;
    public float handHeight = 0.0f;
    public float droppedScale = 1.0f;
    public float totemScale = 1.0f;

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[TKOW] Config konnte nicht geladen werden: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("[TKOW] Config konnte nicht gespeichert werden: " + e);
        }
    }
}
