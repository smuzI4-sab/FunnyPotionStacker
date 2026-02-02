package me.funnypotionstacker.managers;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private final Map<Material, Integer> potionStackSizes = new HashMap<>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void loadPotionStackSizes() {
        potionStackSizes.put(Material.POTION, config.getInt("limits.default_potion", 32));
        potionStackSizes.put(Material.SPLASH_POTION, config.getInt("limits.splash_potion", 16));
        potionStackSizes.put(Material.LINGERING_POTION, config.getInt("limits.lingering_potion", 8));
        plugin.getLogger().log(Level.INFO, "Загружены размеры стаков из конфигурации.");
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        potionStackSizes.clear();
        loadPotionStackSizes();
    }

    public int getMaxStackSize(Material material) {
        return potionStackSizes.getOrDefault(material, -1);
    }
}