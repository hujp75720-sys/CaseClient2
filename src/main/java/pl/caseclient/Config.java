package pl.caseclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static final String[] THEME_NAMES = {"Fiolet", "Czerwień", "Turkus", "Niebieski", "Pomarańcz", "Różowy", "Złoty", "Limonka", "Lód"};
    public static final int[] THEME_COLORS = {0xFF9B59F5, 0xFFFF2020, 0xFF2DD4A8, 0xFF3B82F6, 0xFFF08A1C, 0xFFEC4899, 0xFFE8C53A, 0xFF8EDB4A, 0xFF6FE0E0};

    public static Config I = new Config();

    public boolean hud = true, showFps = true, showPing = true, showServer = true, showCoords = true, showMacro = true;
    public int theme = 0;
    public int recordKey = -1, playKey = -1, stopKey = -1;
    public int repeat = 1; // -1 = infinity

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("caseclient.json"); }

    public static int accent() { return THEME_COLORS[Math.floorMod(I.theme, THEME_COLORS.length)]; }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null) I = c;
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try { Files.writeString(file(), GSON.toJson(I)); } catch (Exception e) { e.printStackTrace(); }
    }
}
