package me.funnypotionstacker.stacking;

import me.funnypotionstacker.FunnyPotionStacker;
import me.funnypotionstacker.managers.ConfigManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class ShiftClickHandler {

    public final FunnyPotionStacker plugin;
    private final ConfigManager configManager;
    private final StackService stackService;

    public ShiftClickHandler(FunnyPotionStacker plugin, ConfigManager configManager, StackService stackService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.stackService = stackService;
    }

    public void handleShiftClick(InventoryClickEvent event, Player player) {
        ItemStack clickedItem = event.getCurrentItem();

        if (!stackService.isStackablePotion(clickedItem)) {
            return;
        }

        event.setCancelled(true);

        int maxStackSize = configManager.getMaxStackSize(clickedItem.getType());
        if (maxStackSize <= 0) return;

        ItemStack[] inventory = player.getInventory().getContents();

        if (moveToEmptySlot(event, player, clickedItem, inventory)) {
            return;
        }

        addToExistingStack(event, player, clickedItem, maxStackSize, inventory);
    }

    private boolean moveToEmptySlot(InventoryClickEvent event, Player player,
                                    ItemStack clickedItem, ItemStack[] inventory) {
        for (int i = 0; i < inventory.length; i++) {
            if (i == event.getSlot()) continue;

            ItemStack targetItem = inventory[i];

            if (targetItem == null || targetItem.getType() == Material.AIR) {
                player.getInventory().setItem(i, clickedItem);
                player.getInventory().setItem(event.getSlot(), null);
                player.updateInventory();
                return true;
            }
        }
        return false;
    }

    private void addToExistingStack(InventoryClickEvent event, Player player,
                                    ItemStack clickedItem, int maxStackSize, ItemStack[] inventory) {
        for (int i = 0; i < inventory.length; i++) {
            if (i == event.getSlot()) continue;

            ItemStack targetItem = inventory[i];

            if (targetItem != null && stackService.canStack(clickedItem, targetItem)) {

                int targetAmount = targetItem.getAmount();
                int clickedAmount = clickedItem.getAmount();
                int amountToStack = stackService.calculateAmountToStack(targetAmount, clickedAmount, maxStackSize);

                if (amountToStack > 0) {
                    targetItem.setAmount(targetAmount + amountToStack);
                    player.getInventory().setItem(i, stackService.createStackedItem(targetItem, targetItem.getAmount()));

                    int left = clickedAmount - amountToStack;
                    if (left <= 0) {
                        player.getInventory().setItem(event.getSlot(), null);
                    } else {
                        clickedItem.setAmount(left);
                        player.getInventory().setItem(event.getSlot(), stackService.createStackedItem(clickedItem, clickedItem.getAmount()));
                    }

                    player.updateInventory();
                    return;
                }
            }
        }
    }
}