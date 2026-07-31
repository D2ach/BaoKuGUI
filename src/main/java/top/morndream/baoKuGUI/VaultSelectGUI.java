package top.morndream.baoKuGUI;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class VaultSelectGUI {

    public static void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("选择宝库类型", NamedTextColor.DARK_GRAY));

        ItemStack normalVault = new ItemStack(Material.VAULT);
        ItemMeta normalMeta = normalVault.getItemMeta();
        normalMeta.displayName(Component.text("普通宝库", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
        normalMeta.lore(List.of(
                Component.text("消耗: Trial Key x1", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("获得 2-5 组随机物品", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false),
                Component.text("含稀有装备、附魔书等", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("点击开启！", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false)
        ));
        normalVault.setItemMeta(normalMeta);
        inv.setItem(11, normalVault);

        ItemStack ominousVault = new ItemStack(Material.VAULT);
        ItemMeta ominousMeta = ominousVault.getItemMeta();
        ominousMeta.displayName(Component.text("不祥宝库", NamedTextColor.DARK_PURPLE).decoration(TextDecoration.ITALIC, false));
        ominousMeta.lore(List.of(
                Component.text("消耗: Ominous Trial Key x1", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("获得 2-5 组高级物品", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false),
                Component.text("含重锤核心、附魔金苹果等", NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("点击开启！", NamedTextColor.DARK_PURPLE).decoration(TextDecoration.ITALIC, false)
        ));
        ominousVault.setItemMeta(ominousMeta);
        inv.setItem(15, ominousVault);

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(Component.empty());
        filler.setItemMeta(fillerMeta);
        for (int i = 0; i < 27; i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, filler);
            }
        }

        player.openInventory(inv);
        BaoKuGUI.openGUIPlayers.add(player.getUniqueId());
    }
}
