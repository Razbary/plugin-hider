package razbary.hider.hider.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import razbary.hider.hider.PluginHider;

import java.util.List;

public final class PluginConfig {

    private final PluginHider plugin;

    public PluginConfig(PluginHider plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
    }

    public FileConfiguration get() {
        return plugin.getConfig();
    }

    public String getString(String path) {
        return get().getString(path);
    }

    public String getString(String path, String def) {
        return get().getString(path, def);
    }

    public Component getMessage(String path, String def) {
        String value = getString(path, def);
        return MiniMessage.miniMessage().deserialize(value == null ? def : value);
    }

    public int getInt(String path) {
        return get().getInt(path);
    }

    public int getInt(String path, int def) {
        return get().getInt(path, def);
    }

    public boolean getBoolean(String path) {
        return get().getBoolean(path);
    }

    public boolean getBoolean(String path, boolean def) {
        return get().getBoolean(path, def);
    }

    public double getDouble(String path) {
        return get().getDouble(path);
    }

    public double getDouble(String path, double def) {
        return get().getDouble(path, def);
    }

    public List<String> getStringList(String path) {
        return get().getStringList(path);
    }

    public void reload() {
        plugin.reloadConfig();
    }
}
