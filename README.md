# ShardInfo

Check and remove player shard balances. Companion plugin for **ShardSystem**.

## Commands

| Command | Description | Who can use |
|---------|-------------|-------------|
| `/shards <player>` | Check a player's shard balance | ShardSystem Admins, OPs, `shards.info` |
| `/shards-remove <player> <amount>` | Remove shards from a player | ShardSystem Admins, OPs, `shards.remove` |

## Example messages
- `/shards Notch` → `User Notch has 150 Shards`
- `/shards-remove Notch 50` → `✔ Removed 50 Shards from Notch. New balance: 100 Shards`

## Config
```yaml
discord-webhook-url: "YOUR_WEBHOOK_URL_HERE"
```
All actions are logged as Discord embeds.

## Building
```bash
mvn clean package
```
