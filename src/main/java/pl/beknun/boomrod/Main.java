package pl.beknun.boomrod;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

import java.util.Objects;

public final class Main extends JavaPlugin implements Listener {

    private NamespacedKey rodKey;

    @Override
    public void onEnable() {
        rodKey = new NamespacedKey(this, "boomrod");
        getServer().getPluginManager().registerEvents(this, this);

        Objects.requireNonNull(getCommand("boomrod"))
                .setExecutor((sender, command, label, args) -> {
                    if (!(sender instanceof Player player)) {
                        sender.sendMessage("Only players can use this command.");
                        return true;
                    }

                    if (!player.hasPermission("boomrod.give")) {
                        player.sendMessage("No permission!");
                        return true;
                    }

                    ItemStack rod = new ItemStack(Material.FISHING_ROD);
                    ItemMeta meta = rod.getItemMeta();
                    meta.setDisplayName("§c§lBeknun BoomRod");
                    meta.getPersistentDataContainer().set(
                            rodKey, PersistentDataType.BYTE, (byte) 1);
                    rod.setItemMeta(meta);

                    player.getInventory().addItem(rod);
                    player.sendMessage("§aOtrzymales Beknun BoomRod!");
                    return true;
                });

        getLogger().info("BeknunBoomRod enabled!");
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.FISHING_ROD
                || !item.hasItemMeta()) return;

        if (!item.getItemMeta().getPersistentDataContainer()
                .has(rodKey, PersistentDataType.BYTE)) return;

        event.setCancelled(true);

        Player player = event.getPlayer();
        RayTraceResult hit = player.getWorld().rayTraceBlocks(
                player.getEyeLocation(), player.getEyeLocation().getDirection(),
                45);

        if (hit == null || hit.getHitPosition() == null) {
            player.sendMessage("§cNie trafiles w blok!");
            return;
        }

        var location = hit.getHitPosition().toLocation(player.getWorld());

        player.getWorld().createExplosion(location, 0F, false, false);

        for (Player target : player.getWorld().getPlayers()) {
            if (target.getLocation().distance(location) <= 4) {
                target.setHealth(4.0);
            }
        }

        Block center = location.getBlock();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Block ground = center.getWorld().getBlockAt(
                        center.getX() + x, center.getY() - 1,
                        center.getZ() + z);
                Block above = ground.getRelative(0, 1, 0);

                if (ground.getType().isSolid()
                        && above.getType().isAir()) {
                    above.setType(Material.FIRE);
                }
            }
        }

        item.setAmount(item.getAmount() - 1);
        player.sendMessage("§c§lBOOM!");
    }
}
