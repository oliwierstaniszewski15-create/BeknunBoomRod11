package pl.beknun.boomrod;

import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

public final class Main extends JavaPlugin implements Listener {
    private NamespacedKey rodKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        rodKey = new NamespacedKey(this, "boom_rod");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("BeknunBoomRod 1.4.0 enabled");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("boomrod")) return false;
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Tej komendy moze uzyc tylko gracz.");
            return true;
        }
        if (!player.hasPermission("boomrod.give")) {
            player.sendMessage(ChatColor.RED + "Nie masz uprawnien.");
            return true;
        }

        ItemStack rod = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = rod.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Boom Rod");
        meta.setLore(List.of(
                ChatColor.GRAY + "Jednorazowa wedka",
                ChatColor.YELLOW + "PPM: natychmiastowy wybuch"
        ));
        meta.getPersistentDataContainer().set(rodKey, PersistentDataType.BYTE, (byte) 1);
        rod.setItemMeta(meta);

        player.getInventory().addItem(rod).values()
                .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
        player.sendMessage(ChatColor.GREEN + "Otrzymales Boom Rod!");
        return true;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onUse(PlayerInteractEvent event) {
        // Reagujemy tylko na kliknięcie główną ręką, aby nie odpalić efektu dwa razy.
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!isBoomRod(held)) return;

        event.setCancelled(true);
        double range = Math.max(1.0, getConfig().getDouble("range", 45.0));
        RayTraceResult hit = player.getWorld().rayTraceBlocks(
                player.getEyeLocation(), player.getEyeLocation().getDirection(), range,
                FluidCollisionMode.NEVER, true
        );

        if (hit == null || hit.getHitBlock() == null) {
            player.sendMessage(ChatColor.RED + "Nie trafiono bloku. Wyceluj w blok w zasiegu " + range + " blokow.");
            return; // Wędka nie znika, jeśli nie udało się wycelować.
        }

        Location point = hit.getHitPosition().toLocation(player.getWorld());
        Block hitBlock = hit.getHitBlock();

        // Natychmiastowy efekt wizualny; bez niszczenia bloków.
        player.getWorld().createExplosion(point, 0.0f, false, false, player);
        player.getWorld().spawnParticle(Particle.EXPLOSION, point, 1);
        player.getWorld().spawnParticle(Particle.FLAME, point, 55, 1.1, 0.8, 1.1, 0.025);
        player.getWorld().playSound(point, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.8f);

        double radius = Math.max(0.0, getConfig().getDouble("player-radius", 4.0));
        double wantedHealth = Math.max(0.0, getConfig().getDouble("health-after-hit", 4.0));
        double radiusSquared = radius * radius;
        for (Player victim : player.getWorld().getPlayers()) {
            if (victim.getLocation().distanceSquared(point) <= radiusSquared) {
                double maxHealth = victim.getAttribute(Attribute.MAX_HEALTH).getValue();
                victim.setHealth(Math.min(maxHealth, wantedHealth));
                victim.setFireTicks(Math.max(victim.getFireTicks(), 60));
            }
        }

        if (getConfig().getBoolean("fire-enabled", true)) placeFire3x3(hitBlock);
        consumeHeldRod(player);
        player.sendMessage(ChatColor.GOLD + "BOOM!" );
    }

    private boolean isBoomRod(ItemStack item) {
        if (item == null || item.getType() != Material.FISHING_ROD || !item.hasItemMeta()) return false;
        Byte marker = item.getItemMeta().getPersistentDataContainer().get(rodKey, PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    private void consumeHeldRod(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(null);
        } else {
            hand.setAmount(hand.getAmount() - 1);
        }
    }

    private void placeFire3x3(Block hitBlock) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Block base = hitBlock.getRelative(x, 0, z);
                Block above = base.getRelative(BlockFace.UP);
                if (base.getType().isSolid() && above.getType().isAir()) {
                    above.setType(Material.FIRE, false);
                }
            }
        }
    }
}
