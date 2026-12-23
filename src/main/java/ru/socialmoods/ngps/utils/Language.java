package ru.socialmoods.ngps.utils;

import cn.nukkit.plugin.Plugin;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.TextFormat;
import ru.socialmoods.ngps.Settings;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Language {

    private static Language current = new Language("rus", Map.of());

    private final String language;
    private final Map<String, String> messages;

    private Language(String language, Map<String, String> messages) {
        this.language = language;
        this.messages = Map.copyOf(messages);
    }

    public static void init(Plugin plugin) {
        read(plugin, Settings.global()).apply();
    }

    public static Language read(Plugin plugin, Settings settings) {
        String language = settings.getLanguage();
        Map<String, String> messages = new HashMap<>();
        loadFile(plugin, "rus", messages);
        if (!language.equals("rus")) {
            loadFile(plugin, language, messages);
        }
        return new Language(language, messages);
    }

    private static void loadFile(Plugin plugin, String language, Map<String, String> messages) {
        String path = "lang/" + language + ".yml";
        File file = new File(plugin.getDataFolder(), path);
        if (!file.isFile()) {
            plugin.saveResource(path);
        }
        if (!file.isFile()) {
            throw new IllegalStateException("Missing localization file: " + path);
        }
        Config config = new Config(file, Config.YAML);
        if (!config.isCorrect()) {
            throw new IllegalStateException("Failed to read localization file: " + path);
        }
        loadMessages("", config.getAll(), messages);
    }

    private static void loadMessages(String prefix, Map<?, ?> section, Map<String, String> messages) {
        section.forEach((key, value) -> {
            String fullKey = prefix + key;
            if (value instanceof Map<?, ?> nested) {
                loadMessages(fullKey + ".", nested, messages);
            } else if (value instanceof String message) {
                messages.put(fullKey, message);
            }
        });
    }

    public void apply() {
        current = this;
    }

    public static String get(String key, Object... replacements) {
        return "§r§f" + raw(key, replacements);
    }

    public static String raw(String key, Object... replacements) {
        String message = TextFormat.colorize(current.messages.getOrDefault(key, key));
        for (int i = 0; i < replacements.length; i++) {
            message = message.replace("[" + i + "]", String.valueOf(replacements[i]));
        }
        return message;
    }

    public static boolean has(String key) {
        return current.messages.containsKey(key);
    }

    public static String getLanguage() {
        return current.language;
    }
}
