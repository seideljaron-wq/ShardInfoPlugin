package dev.shardinfo;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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

public class ShardsRemoveCommand implements CommandExecutor, TabCompleter {

    private final ShardInfo plugin;

    public ShardsRemoveCommand(ShardInfo plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {

        // ── Permission ───────────────────────────────────────────────────────
        boolean isConsole    = !(sender instanceof Player);
        boolean isOp         = !isConsole && ((Player) sender).isOp();
        boolean hasPerm      = !isConsole && sender.hasPermission("shards.remove");
        boolean isShardAdmin = !isConsole
                && plugin.isShardAdmin(((Player) sender).getUniqueId());

        if (!isConsole && !isOp && !hasPerm && !isShardAdmin) {
            sender.sendMessage(Component.text(
                "✗ You don't have permission to remove shards.",
                NamedTextColor.RED));
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage(Component.text(
                "Usage: /shards-remove <player> <amount>", NamedTextColor.YELLOW));
            return true;
        }

        // ── Parse amount ─────────────────────────────────────────────────────
        int amount;
        try {
            amount = Integer.parseInt(args[1]);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            sender.sendMessage(Component.text(
                "✗ Amount must be a positive integer.", NamedTextColor.RED));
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

        // ── Objective ────────────────────────────────────────────────────────
        Objective obj = plugin.getShardsObjective();
        if (obj == null) {
            sender.sendMessage(Component.text(
                "✗ Shards objective not found. Is ShardSystem loaded?",
                NamedTextColor.RED));
            return true;
        }

        Score score   = obj.getScore(name);
        int   current = score.isScoreSet() ? score.getScore() : 0;

        if (current == 0) {
            sender.sendMessage(
                Component.text("⚠ ", NamedTextColor.YELLOW)
                    .append(Component.text(name, NamedTextColor.AQUA))
                    .append(Component.text(
                        " has no shards to remove.", NamedTextColor.YELLOW)));
            return true;
        }

        // Clamp – never go below 0
        int actualRemoved = Math.min(amount, current);
        int newBalance    = current - actualRemoved;
        score.setScore(newBalance);

        // ── Feedback to sender ───────────────────────────────────────────────
        sender.sendMessage(
            Component.text("✔ Removed ", NamedTextColor.GREEN)
                .append(Component.text(actualRemoved + " Shards",
                    NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(" from ", NamedTextColor.GREEN))
                .append(Component.text(name, NamedTextColor.AQUA))
                .append(Component.text(". New balance: ", NamedTextColor.GRAY))
                .append(Component.text(newBalance + " Shards",
                    NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(".", NamedTextColor.GRAY))
        );

        if (actualRemoved < amount) {
            sender.sendMessage(
                Component.text("⚠ Only ", NamedTextColor.YELLOW)
                    .append(Component.text(actualRemoved + " Shards",
                        NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(
                        " removed (player didn't have enough).",
                        NamedTextColor.YELLOW)));
        }

        // ── Notify online target ─────────────────────────────────────────────
        if (online != null) {
            online.sendMessage(
                Component.text("✗ ", NamedTextColor.RED)
                    .append(Component.text(actualRemoved + "",
                        NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(
                        " Shards were removed from your balance. Remaining: ",
                        NamedTextColor.RED))
                    .append(Component.text(newBalance + " Shards",
                        NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(".", NamedTextColor.RED))
            );
        }

        // ── Discord log ──────────────────────────────────────────────────────
        String executorName = isConsole ? "Console" : sender.getName();
        plugin.getDiscordLogger().logShardsRemove(
                executorName, name, actualRemoved, newBalance);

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
        if (args.length == 2) return List.of("1", "10", "50", "100");
        return List.of();
    }
}
