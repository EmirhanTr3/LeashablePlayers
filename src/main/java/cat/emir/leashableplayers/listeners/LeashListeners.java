package cat.emir.leashableplayers.listeners;

import cat.emir.leashableplayers.LeashablePlayers;
import cat.emir.leashableplayers.leash.Leash;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerUnleashEntityEvent;
import org.bukkit.inventory.ItemStack;

public class LeashListeners implements Listener {

    @EventHandler()
    public void onInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPermission("leashableplayers.leash")) return;
        Entity targetEntity = event.getRightClicked();
        if (!(targetEntity instanceof Player target)) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            Leash leash = LeashablePlayers.getInstance().getLeashManager().getLeashes().stream()
                    .filter(l ->
                            l.getTarget().getUniqueId() == targetEntity.getUniqueId()
                                    && l.getOwner().getUniqueId() == player.getUniqueId()
                                    && l.getFence() != null
                    )
                    .findAny()
                    .orElse(null);

            if (leash != null) {
                leash.remove();
                return;
            }
        }

        if (item.getType() != Material.LEAD) return;
        if (LeashablePlayers.getInstance().getLeashManager().isLeashed(target)) return;

        if (player.getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }

        LeashablePlayers.getInstance().getLeashManager().createLeash(player, target);
    }

    @EventHandler()
    public void onInteractBlock(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.getClickedBlock();
        if (block == null || !block.getType().toString().endsWith("FENCE")) return;
        if (LeashablePlayers.getInstance().getLeashManager().getLeashes().stream()
                .anyMatch(leash -> leash.getFence() != null && leash.getFence().getLocation().equals(block.getLocation()))
        ) {
            event.setCancelled(true);
            return;
        }

        LeashablePlayers.getInstance().getLeashManager().leashFence(player, block);
    }

    @EventHandler()
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity targetEntity = event.getRightClicked();
        if (!(targetEntity instanceof LeashHitch leashHitch)) return;
        event.setCancelled(true);
        if (LeashablePlayers.getInstance().getLeashManager().isLeashed(player)) return;
        leashHitch.remove();

        LeashablePlayers.getInstance().getLeashManager().getLeashes().stream()
                .filter(leash -> leash.getLeashHitch().getEntityId() == leashHitch.getEntityId())
                .forEach(leash -> leash.toggleFence(null));
    }

    @EventHandler()
    public void onEntityUnleash(PlayerUnleashEntityEvent event) {
        Player player = event.getPlayer();
        if (!(event.getEntity() instanceof Bat) && !(event.getEntity() instanceof LeashHitch)) return;
        if (!LeashablePlayers.getInstance().getLeashManager().isLeashed(player)) return;
        event.setCancelled(true);
    }

    @EventHandler()
    public void onDamageLeashOrBat(EntityDamageByEntityEvent event) {
        Entity attackerEntity = event.getDamager();
        Entity victimEntity = event.getEntity();
        if (!(attackerEntity instanceof Player player) || (!(victimEntity instanceof LeashHitch) && !(victimEntity instanceof Bat))) return;
        event.setCancelled(true);
        if (LeashablePlayers.getInstance().getLeashManager().isLeashed(player)) return;
        if (!(victimEntity instanceof LeashHitch leashHitch)) return;
        leashHitch.remove();

        LeashablePlayers.getInstance().getLeashManager().getLeashes().stream()
                .filter(leash -> leash.getLeashHitch().getEntityId() == leashHitch.getEntityId())
                .forEach(Leash::remove);
    }

    @EventHandler()
    public void onLeashDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof LeashHitch leashHitch)) return;
        if (LeashablePlayers.getInstance().getLeashManager().getLeashes().stream()
                .anyMatch(leash -> leash.getLeashHitch().getEntityId() == leashHitch.getEntityId())
        ) {
            event.setCancelled(true);
        }
    }

    @EventHandler()
    public void onBreakFence(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!event.getBlock().getType().toString().endsWith("FENCE")) return;
        if (!LeashablePlayers.getInstance().getLeashManager().isLeashed(player)) return;
        event.setCancelled(true);
    }
}
