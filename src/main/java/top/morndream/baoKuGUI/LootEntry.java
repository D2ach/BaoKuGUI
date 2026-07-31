package top.morndream.baoKuGUI;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public record LootEntry(int weight, Supplier<ItemStack> itemSupplier) {

    public ItemStack generate() {
        return itemSupplier.get();
    }

    public static LootEntry of(int weight, Material mat, int minCount, int maxCount) {
        return new LootEntry(weight, () -> new ItemStack(mat, randomCount(minCount, maxCount)));
    }

    public static LootEntry of(int weight, Material mat) {
        return of(weight, mat, 1, 1);
    }

    /**
     * Tipped arrow with a vanilla base potion type (e.g. POISON).
     */
    public static LootEntry tippedArrow(int weight, PotionType potionType, int minCount, int maxCount) {
        return new LootEntry(weight, () -> {
            ItemStack arrow = new ItemStack(Material.TIPPED_ARROW, randomCount(minCount, maxCount));
            PotionMeta meta = (PotionMeta) arrow.getItemMeta();
            meta.setBasePotionType(potionType);
            arrow.setItemMeta(meta);
            return arrow;
        });
    }

    /**
     * Tipped arrow with a custom effect (e.g. Slowness IV used by ominous vaults).
     * Vanilla tipped arrow of Slowness IV: amplifier 3, duration 40 ticks (2s).
     */
    public static LootEntry tippedArrowCustom(int weight, PotionEffectType effectType, int amplifier,
                                              int durationTicks, int minCount, int maxCount) {
        return new LootEntry(weight, () -> {
            ItemStack arrow = new ItemStack(Material.TIPPED_ARROW, randomCount(minCount, maxCount));
            PotionMeta meta = (PotionMeta) arrow.getItemMeta();
            // Clear default uncraftable base; awkward has no combat effect and won't confuse lore
            meta.setBasePotionType(PotionType.AWKWARD);
            meta.clearCustomEffects();
            meta.addCustomEffect(new PotionEffect(effectType, durationTicks, amplifier), true);
            // Slowness arrow color (vanilla-ish gray-blue)
            if (effectType.equals(PotionEffectType.SLOWNESS)) {
                meta.setColor(org.bukkit.Color.fromRGB(0x5A6C81));
            }
            arrow.setItemMeta(meta);
            return arrow;
        });
    }

    public static LootEntry enchantedBook(int weight, Enchantment... enchantments) {
        return new LootEntry(weight, () -> {
            ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
            EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
            Enchantment ench = enchantments[ThreadLocalRandom.current().nextInt(enchantments.length)];
            int level = ThreadLocalRandom.current().nextInt(1, ench.getMaxLevel() + 1);
            meta.addStoredEnchant(ench, level, true);
            book.setItemMeta(meta);
            return book;
        });
    }

    public static LootEntry enchantedItem(int weight, Material mat, Map<Enchantment, int[]> enchants) {
        return new LootEntry(weight, () -> {
            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();
            for (var entry : enchants.entrySet()) {
                int level = randomCount(entry.getValue()[0], entry.getValue()[1]);
                meta.addEnchant(entry.getKey(), level, true);
            }
            item.setItemMeta(meta);
            return item;
        });
    }

    /**
     * Creates an enchanted item simulating vanilla enchanting table behavior.
     * @param enchantingLevel simulated enchanting table power (higher = more enchantments)
     *        level 0-10: 1 enchant, level 5-15: 1-2 enchants, level 10-20: 1-3 enchants
     * Enchantment levels are always randomized between 1 and the enchantment's max level.
     */
    public static LootEntry randomEnchantedItem(int weight, Material mat, int minEnchantingLevel, int maxEnchantingLevel) {
        List<Enchantment> pool = EnchantmentPools.getPool(mat);
        return new LootEntry(weight, () -> {
            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();
            ThreadLocalRandom rng = ThreadLocalRandom.current();

            int enchantingPower = randomCount(minEnchantingLevel, maxEnchantingLevel);
            int numEnchants;
            if (enchantingPower >= 10) {
                numEnchants = rng.nextInt(1, 4); // 1-3
            } else if (enchantingPower >= 5) {
                numEnchants = rng.nextInt(1, 3); // 1-2
            } else {
                numEnchants = 1;
            }
            numEnchants = Math.min(numEnchants, pool.size());

            List<Enchantment> shuffled = new java.util.ArrayList<>(pool);
            java.util.Collections.shuffle(shuffled, rng);
            int added = 0;
            for (Enchantment e : shuffled) {
                if (added >= numEnchants) break;
                if (conflictsWithExisting(meta, e)) continue;
                int level = rng.nextInt(1, e.getMaxLevel() + 1);
                meta.addEnchant(e, level, true);
                added++;
            }
            if (added == 0) {
                meta.addEnchant(Enchantment.UNBREAKING, rng.nextInt(1, 4), true);
            }
            item.setItemMeta(meta);
            return item;
        });
    }

    private static boolean conflictsWithExisting(ItemMeta meta, Enchantment candidate) {
        for (Enchantment existing : meta.getEnchants().keySet()) {
            if (existing.conflictsWith(candidate)) {
                return true;
            }
        }
        return false;
    }

    private static int randomCount(int min, int max) {
        if (min >= max) return min;
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}
