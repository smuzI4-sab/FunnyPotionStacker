package me.funnypotionstacker.stacking;

import me.funnypotionstacker.FunnyPotionStacker;
import me.funnypotionstacker.utils.PotionUtils;
import org.bukkit.inventory.ItemStack;

public class StackService {

    private final FunnyPotionStacker plugin;

    public StackService(FunnyPotionStacker plugin) {
        this.plugin = plugin;
    }

    public int calculateAmountToStack(int currentAmount, int toAddAmount, int maxStackSize) {
        return Math.min(maxStackSize - currentAmount, toAddAmount);
    }

    public boolean canStack(ItemStack item1, ItemStack item2) {
        if (item1 == null || item2 == null) return false;
        if (!PotionUtils.isPotion(item1) || !PotionUtils.isPotion(item2)) return false;
        if (!PotionUtils.isCrazyPotionStacked(item1, plugin) || !PotionUtils.isCrazyPotionStacked(item2, plugin)) return false;
        return PotionUtils.arePotionKeysEqual(item1, item2);
    }

    public ItemStack createStackedItem(ItemStack original, int amount) {
        ItemStack stacked = original.clone();
        stacked.setAmount(amount);
        return PotionUtils.setCrazyPotionStacked(stacked, plugin);
    }

    public boolean isStackablePotion(ItemStack item) {
        return item != null && PotionUtils.isPotion(item) && PotionUtils.isCrazyPotionStacked(item, plugin);
    }
}