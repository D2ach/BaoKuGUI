package top.morndream.baoKuGUI;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BaoKuGUI extends JavaPlugin {

    private static BaoKuGUI instance;
    static final Set<UUID> openGUIPlayers = ConcurrentHashMap.newKeySet();

    private long clickCooldownMs;
    private boolean requireKey;
    private String msgNoTrialKey;
    private String msgNoOminousKey;
    private String msgLootClaimed;
    private String msgLootAutoDelivered;
    private String msgPlayerOnly;
    private String msgUsage;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        loadConfigValues();

        PluginCommand cmd = getCommand("baoku");
        if (cmd != null) {
            BaoKuCommand executor = new BaoKuCommand(this);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        } else {
            getLogger().severe("无法注册 /baoku 命令，请检查 plugin.yml！");
        }

        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        getLogger().info("BaoKuGUI 已启用！");
    }

    @Override
    public void onDisable() {
        // Close all open GUIs and deliver pending loot
        for (UUID uuid : openGUIPlayers) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                player.closeInventory();
            }
        }
        openGUIPlayers.clear();
        GUIListener.pendingLoot.clear();
        GUIListener.clickCooldown.clear();

        // Unregister all listeners for clean PlugMan reload
        HandlerList.unregisterAll(this);

        // Nullify static instance to prevent leaks across reloads
        instance = null;

        getLogger().info("BaoKuGUI 已禁用！");
    }

    /**
     * Reload config from disk (called by /baoku reload or PlugMan).
     */
    public void reloadPluginConfig() {
        reloadConfig();
        loadConfigValues();
    }

    private void loadConfigValues() {
        clickCooldownMs = getConfig().getLong("click-cooldown-ms", 500L);
        requireKey = getConfig().getBoolean("require-key", true);
        msgNoTrialKey = getConfig().getString("messages.no-trial-key", "§c你没有 Trial Key！");
        msgNoOminousKey = getConfig().getString("messages.no-ominous-key", "§c你没有 Ominous Trial Key！");
        msgLootClaimed = getConfig().getString("messages.loot-claimed", "§6已领取宝库奖励！");
        msgLootAutoDelivered = getConfig().getString("messages.loot-auto-delivered", "§6宝库奖励已自动发放至背包！");
        msgPlayerOnly = getConfig().getString("messages.player-only", "§c只有玩家可以使用此命令！");
        msgUsage = getConfig().getString("messages.usage", "§e用法: /baoku open");
    }

    public static BaoKuGUI getInstance() {
        return instance;
    }

    public long getClickCooldownMs() { return clickCooldownMs; }
    public boolean isRequireKey() { return requireKey; }
    public String getMsgNoTrialKey() { return msgNoTrialKey; }
    public String getMsgNoOminousKey() { return msgNoOminousKey; }
    public String getMsgLootClaimed() { return msgLootClaimed; }
    public String getMsgLootAutoDelivered() { return msgLootAutoDelivered; }
    public String getMsgPlayerOnly() { return msgPlayerOnly; }
    public String getMsgUsage() { return msgUsage; }
}
