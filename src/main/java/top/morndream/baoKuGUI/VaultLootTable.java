package top.morndream.baoKuGUI;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Java Edition trial chambers vault loot table (accurate to Wiki data).
 * Pool 1: totalWeight 2875, rolls 1
 * Pool 2: totalWeight 25, rolls 1-3
 * Pool 3: totalWeight 48, rolls 1 (includes "Nothing" weight 36)
 */
public class VaultLootTable {

    // Pool 1: totalWeight = 2875, roll 1 time
    private static final List<LootEntry> POOL_1 = List.of(
            LootEntry.of(392, Material.EMERALD, 2, 4),
            LootEntry.of(300, Material.SHIELD),                         // damaged shield
            LootEntry.randomEnchantedItem(300, Material.BOW, 5, 15),    // enchanted bow
            LootEntry.of(200, Material.GOLDEN_CARROT, 1, 2),
            LootEntry.enchantedBook(200, Enchantment.MENDING, Enchantment.RIPTIDE, Enchantment.LOYALTY, Enchantment.CHANNELING, Enchantment.IMPALING),
            LootEntry.enchantedBook(200, Enchantment.SHARPNESS, Enchantment.BANE_OF_ARTHROPODS, Enchantment.EFFICIENCY, Enchantment.FORTUNE, Enchantment.SILK_TOUCH, Enchantment.FEATHER_FALLING),
            LootEntry.randomEnchantedItem(200, Material.CROSSBOW, 5, 15),
            LootEntry.randomEnchantedItem(200, Material.IRON_AXE, 5, 15),
            LootEntry.randomEnchantedItem(200, Material.IRON_CHESTPLATE, 0, 10),
            LootEntry.randomEnchantedItem(100, Material.DIAMOND_AXE, 5, 15),
            LootEntry.randomEnchantedItem(100, Material.DIAMOND_CHESTPLATE, 5, 15),
            LootEntry.of(92, Material.ARROW, 2, 8),
            LootEntry.tippedArrow(92, PotionType.POISON, 2, 8),
            LootEntry.of(69, Material.WIND_CHARGE, 1, 3),
            LootEntry.of(69, Material.IRON_INGOT, 1, 4),
            LootEntry.of(69, Material.HONEY_BOTTLE, 1, 2),
            LootEntry.of(46, Material.OMINOUS_BOTTLE),
            LootEntry.of(23, Material.WIND_CHARGE, 4, 12),
            LootEntry.of(23, Material.DIAMOND, 1, 2)
    );

    // Pool 2: totalWeight = 25, roll 1-3 times
    private static final List<LootEntry> POOL_2 = List.of(
            LootEntry.of(4, Material.EMERALD, 2, 4),
            LootEntry.of(4, Material.ARROW, 2, 8),
            LootEntry.tippedArrow(4, PotionType.POISON, 2, 8),
            LootEntry.of(3, Material.WIND_CHARGE, 1, 3),
            LootEntry.of(3, Material.IRON_INGOT, 1, 4),
            LootEntry.of(3, Material.HONEY_BOTTLE, 1, 2),
            LootEntry.of(2, Material.OMINOUS_BOTTLE),
            LootEntry.of(1, Material.WIND_CHARGE, 4, 12),
            LootEntry.of(1, Material.DIAMOND, 1, 2)
    );

    // Pool 3: totalWeight = 48, roll 1 time (Nothing = weight 36)
    private static final int POOL_3_NOTHING_WEIGHT = 36;
    private static final List<LootEntry> POOL_3 = List.of(
            LootEntry.of(4, Material.GOLDEN_APPLE),
            LootEntry.of(3, Material.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE),
            LootEntry.of(2, Material.MUSIC_DISC_PRECIPICE),
            LootEntry.of(2, Material.GUSTER_BANNER_PATTERN),
            LootEntry.of(1, Material.TRIDENT)
    );
    private static final int POOL_3_TOTAL_WEIGHT = 48;

    public static List<ItemStack> generateLoot() {
        List<ItemStack> results = new ArrayList<>();
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        // Pool 1: roll once
        results.add(rollPool(POOL_1));

        // Pool 2: roll 1-3 times
        int pool2Rolls = rng.nextInt(1, 4);
        for (int i = 0; i < pool2Rolls; i++) {
            results.add(rollPool(POOL_2));
        }

        // Pool 3: roll once, might be nothing
        ItemStack pool3Result = rollPool3();
        if (pool3Result != null) {
            results.add(pool3Result);
        }

        return results;
    }

    private static ItemStack rollPool3() {
        int roll = ThreadLocalRandom.current().nextInt(POOL_3_TOTAL_WEIGHT);
        if (roll < POOL_3_NOTHING_WEIGHT) {
            return null; // Nothing
        }
        int remaining = roll - POOL_3_NOTHING_WEIGHT;
        int cumulative = 0;
        for (LootEntry entry : POOL_3) {
            cumulative += entry.weight();
            if (remaining < cumulative) {
                return entry.generate();
            }
        }
        return POOL_3.getLast().generate();
    }

    static ItemStack rollPool(List<LootEntry> pool) {
        int totalWeight = pool.stream().mapToInt(LootEntry::weight).sum();
        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        int cumulative = 0;
        for (LootEntry entry : pool) {
            cumulative += entry.weight();
            if (roll < cumulative) {
                return entry.generate();
            }
        }
        return pool.getLast().generate();
    }
}
