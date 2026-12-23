package ru.socialmoods.ngps;

import cn.nukkit.plugin.Plugin;
import cn.nukkit.utils.Config;
import lombok.Getter;
import ru.socialmoods.ngps.utils.Language;

import java.io.File;
import java.util.Locale;

@Getter
public class Settings {

    private static Settings instance;

    private final String language;

    private Settings(Config config) {
        this.language = config.getString("language", "rus").trim().toLowerCase(Locale.ROOT);
        if (!this.language.matches("[a-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid language code: " + this.language);
        }
    }

    public static void load(Plugin plugin) {
        instance = read(plugin);
    }

    public static void reload(Plugin plugin) {
        Settings settings = read(plugin);
        Language language = Language.read(plugin, settings);
        instance = settings;
        language.apply();
    }

    private static Settings read(Plugin plugin) {
        File file = new File(plugin.getDataFolder(), "config.yml");
        if (!file.isFile()) {
            throw new IllegalStateException("Missing config.yml");
        }
        Config config = new Config(file, Config.YAML);
        if (!config.isCorrect()) {
            throw new IllegalStateException("Failed to read config.yml");
        }
        return new Settings(config);
    }

    public static Settings global() {
        Settings current = instance;
        if (current == null) {
            throw new IllegalStateException("NGps settings have not been loaded");
        }
        return current;
    }
}
