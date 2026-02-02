package me.funnypotionstacker.utils;

import me.funnypotionstacker.FunnyPotionStacker;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class PotionUtils {

    public static boolean isPotion(ItemStack item) {
        if (item == null) return false;
        Material type = item.getType();
        return type == Material.POTION || type == Material.SPLASH_POTION || type == Material.LINGERING_POTION;
    }

    public static boolean isPotion(Material material) {
        return material == Material.POTION || material == Material.SPLASH_POTION || material == Material.LINGERING_POTION;
    }

    public static ItemStack setCrazyPotionStacked(ItemStack item, FunnyPotionStacker plugin) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(plugin, "cps_stacked"), PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isCrazyPotionStacked(ItemStack item, FunnyPotionStacker plugin) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(new org.bukkit.NamespacedKey(plugin, "cps_stacked"), PersistentDataType.BYTE);
    }

    public static String getPotionKey(ItemStack item) {
        if (!isPotion(item)) {
            return null;
        }

        PotionMeta meta = (PotionMeta) item.getItemMeta();
        if (meta == null) {
            return null;
        }

        PotionData potionData = meta.getBasePotionData();
        List<PotionEffect> customEffects = meta.getCustomEffects();

        String effectsString = !customEffects.isEmpty() ?
                customEffects.stream()
                        .map(effect -> effect.getType().getName() + ":" + effect.getAmplifier() + ":" + effect.getDuration())
                        .sorted()
                        .collect(Collectors.joining(";")) : "";

        return potionData.getType().name() + ":" + potionData.isExtended() + ":" + potionData.isUpgraded() + ":" + effectsString + ":" + getCustomPotionData(meta);
    }

    private static String getCustomPotionData(PotionMeta meta) {
        if(meta.getPersistentDataContainer().has(new org.bukkit.NamespacedKey(FunnyPotionStacker.getPlugin(FunnyPotionStacker.class), "my_custom_flag"), PersistentDataType.STRING)){
            return meta.getPersistentDataContainer().get(new org.bukkit.NamespacedKey(FunnyPotionStacker.getPlugin(FunnyPotionStacker.class), "my_custom_flag"), PersistentDataType.STRING);
        }
        return "";
    }

    public static boolean arePotionKeysEqual(ItemStack item1, ItemStack item2) {
        if (item1 == null || item2 == null) return false;
        String key1 = getPotionKey(item1);
        String key2 = getPotionKey(item2);
        if (key1 == null || key2 == null) return false;
        return Objects.equals(key1, key2);
    }
}