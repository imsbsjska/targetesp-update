package ru.example.targetesp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Настройки, сохраняются в config/targetesp.json */
public final class Config {
    public static boolean enabled = true;
    public static int colorMode = 2;          // 0 = Client, 1 = Pick color, 2 = Pick color & hurt
    public static float showSeconds = 3f;     // сколько секунд держать цель после удара
    public static int[] normal = {62, 139, 255};
    public static int[] hurt = {255, 61, 84};

    public static final String[] MODES = {"Client", "Pick color", "Pick color & hurt"};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Data {
        boolean enabled = true;
        int colorMode = 2;
        float showSeconds = 3f;
        int[] normal = {62, 139, 255};
        int[] hurt = {255, 61, 84};
    }

    private Config() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("targetesp.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (!Files.exists(p)) { save(); return; }
            Data d = GSON.fromJson(Files.readString(p), Data.class);
            if (d == null) return;
            enabled = d.enabled;
            colorMode = Math.max(0, Math.min(2, d.colorMode));
            showSeconds = Math.max(0.5f, Math.min(10f, d.showSeconds));
            if (d.normal != null && d.normal.length == 3) normal = d.normal;
            if (d.hurt != null && d.hurt.length == 3) hurt = d.hurt;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled; d.colorMode = colorMode; d.showSeconds = showSeconds;
            d.normal = normal; d.hurt = hurt;
            Files.writeString(path(), GSON.toJson(d));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
