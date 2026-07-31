package top.morndream.baoKuGUI;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Java Edition ominous vault loot table (accurate to Wiki data).
 * Pool 1: totalWeight 2175, rolls 1
 * Pool 2: totalWeight 15, rolls 1-3
 * Pool 3: totalWeight 40, rolls 1 (includes "Nothing" weight 10)
 */
public class OminousVaultLootTable {

    // Pool 1: totalWeight = 2175, roll 1 time
    private static final List<LootEntry> POOL_1 = List.of(
            LootEntry.of(300, Material.EMERALD_BLOCK),
            LootEntry.of(240, Material.IRON_BLOCK),
            LootEntry.randomEnchantedItem(240, Material.CROSSBOW, 5, 20),
            LootEntry.of(180, Material.GOLDEN_APPLE),
            LootEntry.randomEnchantedItem(180, Material.DIAMOND_AXE, 10, 20),
            LootEntry.randomEnchantedItem(180, Material.DIAMOND_CHESTPLATE, 10, 20),
            LootEntry.of(145, Material.EMERALD, 4, 10),
            LootEntry.enchantedBook(120, Enchantment.KNOCKBACK, Enchantment.PUNCH, Enchantment.SMITE, Enchantment.LOOTING, Enchantment.MULTISHOT),
            LootEntry.enchantedBook(120, Enchantment.BREACH, Enchantment.DENSITY),
            LootEntry.enchantedBook(120, Enchantment.WIND_BURST),
            LootEntry.of(116, Material.WIND_CHARGE, 8, 12),
            // Arrow of Slowness IV (amplifier 3), ~2s duration like vanilla tipped arrows
            LootEntry.tippedArrowCustom(87, PotionEffectType.SLOWNESS, 3, 40, 4, 12),
            LootEntry.of(60, Material.DIAMOND_BLOCK),
            LootEntry.of(58, Material.DIAMOND, 2, 3),
            LootEntry.of(29, Material.OMINOUS_BOTTLE)
    );

    // Pool 2: totalWeight = 15, roll 1-3 times
    private static final List<LootEntry> POOL_2 = List.of(
            LootEntry.of(5, Material.EMERALD, 4, 10),
            LootEntry.of(4, Material.WIND_CHARGE, 8, 12),
            LootEntry.tippedArrowCustom(3, PotionEffectType.SLOWNESS, 3, 40, 4, 12),
            LootEntry.of(2, Material.DIAMOND, 2, 3),
            LootEntry.of(1, Material.OMINOUS_BOTTLE)
    );

    // Pool 3: totalWeight = 40, roll 1 time (Nothing = weight 10)
    private static final int POOL_3_NOTHING_WEIGHT = 10;
    private static final List<LootEntry> POOL_3 = List.of(
            LootEntry.of(9, Material.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE),
            LootEntry.of(9, Material.ENCHANTED_GOLDEN_APPLE),
            LootEntry.of(6, Material.FLOW_BANNER_PATTERN),
            LootEntry.of(3, Material.MUSIC_DISC_CREATOR),
            LootEntry.of(3, Material.HEAVY_CORE)
    );
    private static final int POOL_3_TOTAL_WEIGHT = 40;

    public static List<ItemStack> generateLoot() {
        List<ItemStack> results = new ArrayList<>();
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        // Pool 3 first (unique loot drops first per vanilla behavior)
        ItemStack pool3Result = rollPool3();
        if (pool3Result != null) {
            results.add(pool3Result);
        }

        // Pool 1: roll once
        results.add(VaultLootTable.rollPool(POOL_1));

        // Pool 2: roll 1-3 times
        int pool2Rolls = rng.nextInt(1, 4);
        for (int i = 0; i < pool2Rolls; i++) {
            results.add(VaultLootTable.rollPool(POOL_2));
        }

        return results;
    }

    private static ItemStack rollPool3() {
        int roll = ThreadLocalRandom.current().nextInt(POOL_3_TOTAL_WEIGHT);
        if (roll < POOL_3_NOTHING_WEIGHT) {
            return null;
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
}
