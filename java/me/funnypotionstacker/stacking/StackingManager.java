package me.funnypotionstacker.stacking;

import me.funnypotionstacker.FunnyPotionStacker;
import me.funnypotionstacker.managers.ConfigManager;
import org.bukkit.event.HandlerList;

public class StackingManager {

    private final FunnyPotionStacker plugin;
    private final ConfigManager configManager;

    private PickupHandler pickupHandler;
    private InventoryHandler inventoryHandler;

    public StackingManager(FunnyPotionStacker plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public void registerHandlers() {
        StackService stackService = new StackService(plugin);
        pickupHandler = new PickupHandler(plugin, configManager, stackService);
        inventoryHandler = new InventoryHandler(plugin, configManager, stackService);
    }

    public void unregisterHandlers() {
        if (pickupHandler != null) {
            HandlerList.unregisterAll(pickupHandler);
        }
        if (inventoryHandler != null) {
            HandlerList.unregisterAll(inventoryHandler);
        }
    }

    public PickupHandler getPickupHandler() {
        return pickupHandler;
    }

    public InventoryHandler getInventoryHandler() {
        return inventoryHandler;
    }
}