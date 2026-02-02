package me.funnypotionstacker;

import me.funnypotionstacker.managers.ConfigManager;
import me.funnypotionstacker.stacking.StackingManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.Arrays;
import java.util.logging.Level;

public class FunnyPotionStacker extends JavaPlugin implements TabCompleter {

    private ConfigManager configManager;
    private StackingManager stackingManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        configManager.loadPotionStackSizes();

        stackingManager = new StackingManager(this, configManager);
        stackingManager.registerHandlers();

        getServer().getPluginManager().registerEvents(stackingManager.getPickupHandler(), this);
        getServer().getPluginManager().registerEvents(stackingManager.getInventoryHandler(), this);

        if (getCommand("funnypotionstacker") != null) {
            getCommand("funnypotionstacker").setTabCompleter(this);
        } else {
            getLogger().warning("Команда funnypotionstacker не найдена в plugin.yml. TabCompleter не будет работать.");
        }

        getLogger().log(Level.INFO, "FunnyPotionStacker включен!");
    }

    @Override
    public void onDisable() {
        if (stackingManager != null) {
            stackingManager.unregisterHandlers();
        }
        getLogger().log(Level.INFO, "FunnyPotionStacker выключен!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("funnypotionstacker")) {
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                if (sender.hasPermission("funnypotionstacker.reload")) {
                    configManager.reloadConfig();
                    sender.sendMessage("Конфигурация FunnyPotionStacker перезагружена!");
                } else {
                    sender.sendMessage("У вас нет прав на выполнение этой команды.");
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("funnypotionstacker")) {
            if (args.length == 1) {
                return Arrays.asList("reload");
            }
        }
        return null;
    }
}