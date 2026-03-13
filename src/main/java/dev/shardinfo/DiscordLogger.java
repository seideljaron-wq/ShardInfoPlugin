package dev.shardinfo;

import org.bukkit.Bukkit;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class DiscordLogger {

    public static final DiscordLogger INSTANCE = new DiscordLogger();

    private static final int COLOR_BLUE   = 0x5865F2; // /shards check
    private static final int COLOR_RED    = 0xED4245; // /shards-remove

    private DiscordLogger() {}

    public void logShardsCheck(String executorName, String targetName, int balance) {
        sendEmbed(
            COLOR_BLUE,
            "🔍 Shards Balance Checked",
            String.format("**%s** checked **%s**'s balance", executorName, targetName),
            "Balance", targetName + " has **" + balance + " Shards**"
        );
    }

    public void logShardsRemove(String executorName, String targetName,
                                int removed, int newBalance) {
        sendEmbed(
            COLOR_RED,
            "➖ Shards Removed",
            String.format("**%s** removed **%d Shards** from **%s**",
                    executorName, removed, targetName),
            "New Balance", targetName + " now has **" + newBalance + " Shards**"
        );
    }

    private void sendEmbed(int color, String title, String description,
                           String fieldName, String fieldValue) {
        String webhookUrl = ShardInfo.getInstance()
                .getConfig().getString("discord-webhook-url", "");
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_WEBHOOK_URL_HERE")) return;

        String fieldJson = (fieldName != null)
            ? ",\"fields\":[{\"name\":\"" + escape(fieldName) + "\","
              + "\"value\":\"" + escape(fieldValue) + "\",\"inline\":false}]"
            : "";

        String json = "{\"embeds\":[{"
            + "\"title\":\""       + escape(title)       + "\","
            + "\"description\":\"" + escape(description) + "\","
            + "\"color\":"         + color               + ","
            + "\"timestamp\":\""   + Instant.now()       + "\","
            + "\"footer\":{\"text\":\"ShardInfo\"}"
            + fieldJson
            + "}]}";

        final String finalUrl  = webhookUrl;
        final String finalJson = json;

        Bukkit.getScheduler().runTaskAsynchronously(ShardInfo.getInstance(), () -> {
            try {
                HttpURLConnection conn =
                        (HttpURLConnection) new URL(finalUrl).openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("User-Agent", "ShardInfo-Plugin");
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(finalJson.getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                if (code != 200 && code != 204) {
                    ShardInfo.getInstance().getLogger()
                            .warning("[Discord] Webhook returned HTTP " + code);
                }
                conn.disconnect();
            } catch (Exception e) {
                ShardInfo.getInstance().getLogger()
                        .warning("[Discord] Failed to send webhook: " + e.getMessage());
            }
        });
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
