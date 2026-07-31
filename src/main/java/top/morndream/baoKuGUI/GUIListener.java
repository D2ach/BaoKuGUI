package top.morndream.baoKuGUI;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GUIListener implements Listener {

    static final Map<UUID, List<ItemStack>> pendingLoot = new ConcurrentHashMap<>();
    static final Map<UUID, Long> clickCooldown = new ConcurrentHashMap<>();

    private final BaoKuGUI plugin;

    private static final Set<Component> ALL_GUI_TITLES = Set.of(
            Component.text("选择宝库类型", NamedTextColor.DARK_GRAY),
            VaultAnimationGUI.TITLE_NORMAL,
            VaultAnimationGUI.TITLE_OMINOUS,
            VaultAnimationGUI.TITLE_RESULT_NORMAL,
            VaultAnimationGUI.TITLE_RESULT_OMINOUS
    );

    public GUIListener(BaoKuGUI plugin) {
        this.plugin = plugin;
    }

    private boolean isOurGUI(Component title) {
        return ALL_GUI_TITLES.contains(title);
    }

    private boolean isOnCooldown(Player player) {
        long now = System.currentTimeMillis();
        Long last = clickCooldown.get(player.getUniqueId());
        if (last != null && now - last < plugin.getClickCooldownMs()) {
            return true;
        }
        clickCooldown.put(player.getUniqueId(), now);
        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Component title = event.getView().title();
        if (!isOurGUI(title)) return;

        event.setCancelled(true);

        if (title.equals(Component.text("选择宝库类型", NamedTextColor.DARK_GRAY))) {
            int slot = event.getRawSlot();
            if (slot != 11 && slot != 15) return;
            if (isOnCooldown(player)) return;

            boolean ominous = slot == 15;

            if (plugin.isRequireKey()) {
                if (!consumeKey(player, ominous)) {
                    String msg = ominous ? plugin.getMsgNoOminousKey() : plugin.getMsgNoTrialKey();
                    player.sendMessage(msg);
                    player.playSound(player.getLocation(), Sound.BLOCK_VAULT_REJECT_REWARDED_PLAYER, 1.0f, 0.5f);
                    return;
                }
            }
            player.closeInventory();
            VaultAnimationGUI.startAnimation(player, ominous);
            return;
        }

        if (title.equals(VaultAnimationGUI.TITLE_RESULT_NORMAL) || title.equals(VaultAnimationGUI.TITLE_RESULT_OMINOUS)) {
            ItemStack clicked = event.getCurrentItem();
            if (clicked != null && clicked.getType() == Material.LIME_CONCRETE) {
                if (isOnCooldown(player)) return;
                claimLoot(player);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Component title = event.getView().title();
        if (isOurGUI(title)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        Component title = event.getView().title();
        if (!isOurGUI(title)) return;

        BaoKuGUI.openGUIPlayers.remove(player.getUniqueId());

        if (title.equals(VaultAnimationGUI.TITLE_RESULT_NORMAL) || title.equals(VaultAnimationGUI.TITLE_RESULT_OMINOUS)) {
            List<ItemStack> loot = pendingLoot.remove(player.getUniqueId());
            if (loot != null) {
                giveItems(player, loot);
                player.sendMessage(plugin.getMsgLootAutoDelivered());
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        BaoKuGUI.openGUIPlayers.remove(uuid);
        clickCooldown.remove(uuid);
        List<ItemStack> loot = pendingLoot.remove(uuid);
        if (loot != null) {
            giveItems(player, loot);
        }
    }

    private void claimLoot(Player player) {
        List<ItemStack> loot = pendingLoot.remove(player.getUniqueId());
        if (loot != null) {
            giveItems(player, loot);
            player.closeInventory();
            player.sendMessage(plugin.getMsgLootClaimed());
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
        }
    }

    private boolean consumeKey(Player player, boolean ominous) {
        Material keyMaterial = ominous ? Material.OMINOUS_TRIAL_KEY : Material.TRIAL_KEY;
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item != null && item.getType() == keyMaterial) {
                item.setAmount(item.getAmount() - 1);
                return true;
            }
        }
        return false;
    }

    private void giveItems(Player player, List<ItemStack> items) {
        for (ItemStack item : items) {
            HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(item);
            for (ItemStack dropped : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), dropped);
            }
        }
    }
}
