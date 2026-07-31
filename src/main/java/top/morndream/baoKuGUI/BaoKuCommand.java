package top.morndream.baoKuGUI;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class BaoKuCommand implements CommandExecutor, TabCompleter {

    private final BaoKuGUI plugin;

    public BaoKuCommand(BaoKuGUI plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage(plugin.getMsgUsage());
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "open" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMsgPlayerOnly());
                    return true;
                }
                VaultSelectGUI.open(player);
            }
            case "reload" -> {
                if (!sender.hasPermission("baoku.reload")) {
                    sender.sendMessage("§c你没有权限执行此操作！");
                    return true;
                }
                plugin.reloadPluginConfig();
                sender.sendMessage("§aBaoKuGUI 配置已重载！");
            }
            default -> sender.sendMessage(plugin.getMsgUsage());
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            return Stream.of("open", "reload")
                    .filter(s -> s.startsWith(input))
                    .toList();
        }
        return Collections.emptyList();
    }
}
