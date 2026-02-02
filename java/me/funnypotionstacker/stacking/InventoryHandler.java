package me.funnypotionstacker.stacking;

import me.funnypotionstacker.FunnyPotionStacker;
import me.funnypotionstacker.managers.ConfigManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public class InventoryHandler implements Listener {

    public final FunnyPotionStacker plugin;
    private final ConfigManager configManager;
    private final StackService stackService;
    private final ShiftClickHandler shiftClickHandler;

    public InventoryHandler(FunnyPotionStacker plugin, ConfigManager configManager, StackService stackService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.stackService = stackService;
        this.shiftClickHandler = new ShiftClickHandler(plugin, configManager, stackService);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        ClickType clickType = event.getClick();

        if (clickType == ClickType.SHIFT_LEFT || clickType == ClickType.SHIFT_RIGHT) {
            shiftClickHandler.handleShiftClick(event, player);
            return;
        }

        handleNormalClick(event, player, clickType);
    }

    private void handleNormalClick(InventoryClickEvent event, Player player, ClickType clickType) {
        ItemStack clickedItem = event.getCurrentItem();
        ItemStack cursorItem = event.getCursor();

        if ((clickType.isLeftClick() || clickType.isRightClick()) &&
                cursorItem != null && clickedItem != null &&
                stackService.canStack(cursorItem, clickedItem)) {

            handleStackingClick(event, player, clickedItem, cursorItem);
        }
    }

    private void handleStackingClick(InventoryClickEvent event, Player player,
                                     ItemStack clickedItem, ItemStack cursorItem) {
        int maxStackSize = configManager.getMaxStackSize(cursorItem.getType());
        if (maxStackSize <= 0) return;

        int clickedAmount = clickedItem.getAmount();
        int cursorAmount = cursorItem.getAmount();
        int amountToStack = stackService.calculateAmountToStack(clickedAmount, cursorAmount, maxStackSize);

        if (amountToStack > 0) {
            clickedItem.setAmount(clickedAmount + amountToStack);
            event.setCurrentItem(stackService.createStackedItem(clickedItem, clickedItem.getAmount()));
            cursorItem.setAmount(cursorAmount - amountToStack);

            if (cursorItem.getAmount() > 0) {
                event.setCursor(stackService.createStackedItem(cursorItem, cursorItem.getAmount()));
            } else {
                event.setCursor(null);
            }

            event.setCancelled(true);
            player.updateInventory();
        }
    }
}