package me.funnypotionstacker.stacking;

import me.funnypotionstacker.FunnyPotionStacker;
import me.funnypotionstacker.managers.ConfigManager;
import me.funnypotionstacker.utils.PotionUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public class PickupHandler implements Listener {

    private final FunnyPotionStacker plugin;
    private final ConfigManager configManager;
    private final StackService stackService;

    public PickupHandler(FunnyPotionStacker plugin, ConfigManager configManager, StackService stackService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.stackService = stackService;
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        ItemStack pickedUpItem = event.getItem().getItemStack();
        Material itemType = pickedUpItem.getType();

        if (!PotionUtils.isPotion(itemType)) return;

        int maxStackSize = configManager.getMaxStackSize(itemType);
        if (maxStackSize <= 0) return;

        pickedUpItem = PotionUtils.setCrazyPotionStacked(pickedUpItem, plugin);

        if (addToExistingStacks(player, pickedUpItem, maxStackSize, event)) {
            return;
        }

        createNewStack(player, pickedUpItem, maxStackSize, event);
    }

    private boolean addToExistingStacks(Player player, ItemStack pickedUpItem, int maxStackSize, EntityPickupItemEvent event) {
        ItemStack[] inventoryContents = player.getInventory().getContents();

        for (int i = 0; i < inventoryContents.length; i++) {
            ItemStack item = inventoryContents[i];
            if (item != null && item.getType() == pickedUpItem.getType() &&
                    stackService.isStackablePotion(item) &&
                    PotionUtils.arePotionKeysEqual(item, pickedUpItem)) {

                int currentStackSize = item.getAmount();
                int amountToStack = stackService.calculateAmountToStack(currentStackSize, pickedUpItem.getAmount(), maxStackSize);

                if (amountToStack > 0) {
                    item.setAmount(currentStackSize + amountToStack);
                    pickedUpItem.setAmount(pickedUpItem.getAmount() - amountToStack);
                    player.getInventory().setItem(i, stackService.createStackedItem(item, item.getAmount()));

                    if (pickedUpItem.getAmount() == 0) {
                        event.getItem().remove();
                        event.setCancelled(true);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void createNewStack(Player player, ItemStack pickedUpItem, int maxStackSize, EntityPickupItemEvent event) {
        if (pickedUpItem.getAmount() <= 0) return;

        ItemStack[] inventoryContents = player.getInventory().getContents();

        for (int i = 0; i < inventoryContents.length; i++) {
            ItemStack item = inventoryContents[i];
            if (item == null || item.getType() == Material.AIR) {
                int amountToStack = Math.min(maxStackSize, pickedUpItem.getAmount());
                if (amountToStack > 0) {
                    ItemStack newItemStack = stackService.createStackedItem(pickedUpItem, amountToStack);
                    player.getInventory().setItem(i, newItemStack);
                    pickedUpItem.setAmount(pickedUpItem.getAmount() - amountToStack);

                    if (pickedUpItem.getAmount() == 0) {
                        event.getItem().remove();
                        event.setCancelled(true);
                        return;
                    }
                }
            }
        }

        event.getItem().setItemStack(pickedUpItem);
    }
}