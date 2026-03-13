package dev.shardinfo;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;

import java.util.ArrayList;
import java.util.List;

public class ShardsCommand implements CommandExecutor, TabCompleter {

    private final ShardInfo plugin;

    public ShardsCommand(ShardInfo plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {

        // ── Permission: OP, shards.info permission, or ShardSystem admin ───
        boolean isConsole    = !(sender instanceof Player);
        boolean isOp         = !isConsole && ((Player) sender).isOp();
        boolean hasPerm      = !isConsole && sender.hasPermission("shards.info");
        boolean isShardAdmin = !isConsole
                && plugin.isShardAdmin(((Player) sender).getUniqueId());

        if (!isConsole && !isOp && !hasPerm && !isShardAdmin) {
            sender.sendMessage(Component.text(
                "✗ You don't have permission to check shard balances.",
                NamedTextColor.RED));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Component.text(
                "Usage: /shards <player>", NamedTextColor.YELLOW));
            return true;
        }

        // ── Resolve target ───────────────────────────────────────────────────
        String targetName   = args[0];
        Player online       = Bukkit.getPlayerExact(targetName);
        OfflinePlayer target = online;

        if (target == null) {
            @SuppressWarnings("deprecation")
            OfflinePlayer op = Bukkit.getOfflinePlayer(targetName);
            if (op.hasPlayedBefore()) target = op;
        }

        if (target == null) {
            sender.sendMessage(Component.text(
                "✗ Player '" + targetName + "' not found.", NamedTextColor.RED));
            return true;
        }

        String name = target.getName() != null ? target.getName() : targetName;

        // ── Read scoreboard ──────────────────────────────────────────────────
        Objective obj = plugin.getShardsObjective();
        if (obj == null) {
            sender.sendMessage(Component.text(
                "✗ Shards objective not found. Is ShardSystem loaded?",
                NamedTextColor.RED));
            return true;
        }

        Score score   = obj.getScore(name);
        int   balance = score.isScoreSet() ? score.getScore() : 0;

        // ── Message  ─────────────────────────────────────────────────────────
        // "User <name> has <balance> Shards"
        //   yellow        yellow  yellow  purple        yellow
        sender.sendMessage(
            Component.text("User ", NamedTextColor.YELLOW)
                .append(Component.text(name, NamedTextColor.YELLOW)
                    .decorate(TextDecoration.BOLD))
                .append(Component.text(" has ", NamedTextColor.YELLOW))
                .append(Component.text(String.valueOf(balance),
                    NamedTextColor.LIGHT_PURPLE).decorate(TextDecoration.BOLD))
                .append(Component.text(" Shards", NamedTextColor.YELLOW))
        );

        // ── Discord log ──────────────────────────────────────────────────────
        String executorName = isConsole ? "Console" : sender.getName();
        plugin.getDiscordLogger().logShardsCheck(executorName, name, balance);

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            String prefix = args[0].toLowerCase();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(prefix))
                    names.add(p.getName());
            }
            return names;
        }
        return List.of();
    }
}
