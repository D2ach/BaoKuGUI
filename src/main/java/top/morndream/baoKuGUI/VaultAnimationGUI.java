package top.morndream.baoKuGUI;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class VaultAnimationGUI {

    public static final Component TITLE_NORMAL = Component.text("宝库开启中...", NamedTextColor.GREEN);
    public static final Component TITLE_OMINOUS = Component.text("不祥宝库开启中...", NamedTextColor.DARK_PURPLE);
    public static final Component TITLE_RESULT_NORMAL = Component.text("宝库奖励", NamedTextColor.GOLD);
    public static final Component TITLE_RESULT_OMINOUS = Component.text("不祥宝库奖励", NamedTextColor.DARK_PURPLE);

    private static final Material[] ANIMATION_MATERIALS = {
            Material.GOLD_INGOT, Material.DIAMOND, Material.EMERALD,
            Material.IRON_INGOT, Material.AMETHYST_SHARD, Material.LAPIS_LAZULI,
            Material.COPPER_INGOT, Material.REDSTONE
    };

    // Cached glass panes
    private static final ItemStack LIME_GLASS = createGlass(Material.LIME_STAINED_GLASS_PANE);
    private static final ItemStack PURPLE_GLASS = createGlass(Material.PURPLE_STAINED_GLASS_PANE);
    private static final ItemStack ORANGE_GLASS = createGlass(Material.ORANGE_STAINED_GLASS_PANE);
    private static final ItemStack CLAIM_BUTTON;

    static {
        ItemStack btn = new ItemStack(Material.LIME_CONCRETE);
        ItemMeta meta = btn.getItemMeta();
        meta.displayName(Component.text("点击领取全部奖励", NamedTextColor.GREEN, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        btn.setItemMeta(meta);
        CLAIM_BUTTON = btn;
    }

    private static ItemStack createGlass(Material mat) {
        ItemStack glass = new ItemStack(mat);
        ItemMeta meta = glass.getItemMeta();
        meta.displayName(Component.empty());
        glass.setItemMeta(meta);
        return glass;
    }

    // Easing: intervals get longer as animation progresses (fast start, slow end)
    private static final long[] TICK_DELAYS = {
            2, 2, 2, 2, 3, 3, 3, 3, 4, 4,
            4, 5, 5, 6, 6, 7, 8, 9, 10, 12
    };

    public static void startAnimation(Player player, boolean ominous) {
        List<ItemStack> loot = ominous
                ? OminousVaultLootTable.generateLoot()
                : VaultLootTable.generateLoot();

        Component title = ominous ? TITLE_OMINOUS : TITLE_NORMAL;
        Inventory inv = Bukkit.createInventory(null, 27, title);

        ItemStack glass = ominous ? PURPLE_GLASS.clone() : LIME_GLASS.clone();
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, glass.clone());
        }

        player.openInventory(inv);
        BaoKuGUI.openGUIPlayers.add(player.getUniqueId());
        player.playSound(player.getLocation(), Sound.BLOCK_VAULT_OPEN_SHUTTER, 1.0f, 1.0f);

        AtomicInteger tick = new AtomicInteger(0);
        final int totalTicks = TICK_DELAYS.length;

        scheduleNextTick(player, inv, glass, title, loot, ominous, tick, totalTicks);
    }

    private static void scheduleNextTick(Player player, Inventory inv, ItemStack glass,
                                         Component title, List<ItemStack> loot, boolean ominous,
                                         AtomicInteger tick, int totalTicks) {
        int currentTick = tick.get();
        if (currentTick >= totalTicks) {
            showResults(player, loot, ominous);
            return;
        }

        long delay = TICK_DELAYS[currentTick];
        player.getScheduler().runDelayed(BaoKuGUI.getInstance(), scheduledTask -> {
            if (!player.isOnline() || !player.getOpenInventory().title().equals(title)) {
                return;
            }

            int t = tick.getAndIncrement();
            Material randMat = ANIMATION_MATERIALS[t % ANIMATION_MATERIALS.length];
            ItemStack animItem = new ItemStack(randMat);
            ItemMeta meta = animItem.getItemMeta();
            meta.displayName(Component.text("???", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            animItem.setItemMeta(meta);
            inv.setItem(13, animItem);

            int[] surroundSlots = {4, 10, 12, 14, 16, 22};
            for (int slot : surroundSlots) {
                if (t % 3 == 0) {
                    Material sparkle = ANIMATION_MATERIALS[(t + slot) % ANIMATION_MATERIALS.length];
                    ItemStack spark = new ItemStack(sparkle);
                    ItemMeta sparkMeta = spark.getItemMeta();
                    sparkMeta.displayName(Component.text("✦", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
                    spark.setItemMeta(sparkMeta);
                    inv.setItem(slot, spark);
                } else {
                    inv.setItem(slot, glass.clone());
                }
            }

            float pitch = 1.0f + (t * 0.05f);
            player.playSound(player.getLocation(), Sound.BLOCK_VAULT_REJECT_REWARDED_PLAYER, 0.3f, pitch);

            scheduleNextTick(player, inv, glass, title, loot, ominous, tick, totalTicks);
        }, null, delay);
    }

    private static void showResults(Player player, List<ItemStack> loot, boolean ominous) {
        Component resultTitle = ominous ? TITLE_RESULT_OMINOUS : TITLE_RESULT_NORMAL;
        int size = loot.size() <= 9 ? 27 : 45;
        Inventory resultInv = Bukkit.createInventory(null, size, resultTitle);

        ItemStack border = ominous ? PURPLE_GLASS.clone() : ORANGE_GLASS.clone();
        for (int i = 0; i < size; i++) {
            resultInv.setItem(i, border.clone());
        }

        int[] lootSlots = size == 27
                ? new int[]{10, 11, 12, 13, 14, 15, 16}
                : new int[]{11, 12, 13, 14, 15, 20, 21, 22, 23, 24, 29, 30, 31, 32, 33};

        for (int i = 0; i < loot.size() && i < lootSlots.length; i++) {
            resultInv.setItem(lootSlots[i], loot.get(i));
        }

        resultInv.setItem(size - 5, CLAIM_BUTTON.clone());

        player.openInventory(resultInv);
        BaoKuGUI.openGUIPlayers.add(player.getUniqueId());

        // Better sound for results
        if (ominous) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.0f);
        } else {
            player.playSound(player.getLocation(), Sound.BLOCK_VAULT_CLOSE_SHUTTER, 1.0f, 1.2f);
        }

        GUIListener.pendingLoot.put(player.getUniqueId(), loot);
    }
}
