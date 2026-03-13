package dev.shardinfo;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.List;
import java.util.UUID;

public class ShardInfo extends JavaPlugin {

    private static ShardInfo instance;
    private Scoreboard scoreboard;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        if (getShardsObjective() == null) {
            getLogger().warning("Scoreboard objective 'shards' not found!");
            getLogger().warning("Make sure ShardSystem is loaded BEFORE ShardInfo.");
        } else {
            getLogger().info("Hooked into 'shards' scoreboard objective.");
        }

        ShardsCommand shardsCmd = new ShardsCommand(this);
        ShardsRemoveCommand removeCmd = new ShardsRemoveCommand(this);

        getCommand("shards").setExecutor(shardsCmd);
        getCommand("shards").setTabCompleter(shardsCmd);
        getCommand("shards-remove").setExecutor(removeCmd);
        getCommand("shards-remove").setTabCompleter(removeCmd);

        getLogger().info("ShardInfo enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ShardInfo disabled.");
    }

    public static ShardInfo getInstance() {
        return instance;
    }

    /** Returns the shards objective, refreshing if needed. */
    public Objective getShardsObjective() {
        return scoreboard.getObjective("shards");
    }

    /**
     * Returns true if the given UUID is:
     *  - an OP
     *  - in ShardSystem's admin list
     *  - in this plugin's own config (fallback)
     */
    public boolean isShardAdmin(UUID uuid) {
        // Check ShardSystem's config directly
        org.bukkit.plugin.Plugin ss = Bukkit.getPluginManager().getPlugin("ShardSystem");
        if (ss instanceof JavaPlugin shardSystem) {
            List<String> ssAdmins = shardSystem.getConfig().getStringList("admins");
            for (String s : ssAdmins) {
                try {
                    if (UUID.fromString(s).equals(uuid)) return true;
                } catch (IllegalArgumentException ignored) {}
            }
        }
        return false;
    }

    public DiscordLogger getDiscordLogger() {
        return DiscordLogger.INSTANCE;
    }
}
