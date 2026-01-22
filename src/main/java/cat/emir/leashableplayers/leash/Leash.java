package cat.emir.leashableplayers.leash;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Bat;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

public class Leash implements Listener {
    private final LeashManager manager;
    @Getter
    private final Player owner;
    @Getter
    private final Player target;
    private Bat ownerBat;
    private Bat targetBat;
    @Getter
    private Block fence;
    @Getter
    private LeashHitch leashHitch;

    public Leash(LeashManager manager, Player owner, Player target) {
        this.manager = manager;
        this.owner = owner;
        this.target = target;

        manager.plugin.getServer().getPluginManager().registerEvents(this, manager.plugin);

        spawn();
    }

    public void toggleFence(Block block) {
        if (block != null) {
            if (fence != null) return;

            fence = block;
            leashHitch = fence.getWorld().spawn(fence.getLocation(), LeashHitch.class);
            targetBat.setLeashHolder(leashHitch);
        } else {
            fence = null;
            leashHitch = null;
            targetBat.setLeashHolder(owner);
        }
    }

    public void update() {
        if (ownerBat.isDead() || targetBat.isDead() || !ownerBat.isLeashed() || !targetBat.isLeashed()) {
            remove();
            return;
        }

        Location loc = target.getLocation().clone();
        float yaw = loc.getYaw();
        double yawRad = Math.toRadians(yaw);
        double forwardX = -Math.sin(yawRad);
        double forwardZ = Math.cos(yawRad);
        double offsetX = -forwardX * 0.3;
        double offsetZ = -forwardZ * 0.3;
        double offsetY = 1;
        loc.add(offsetX, offsetY, offsetZ);

        targetBat.teleport(loc);

        if (fence != null) {
            ownerBat.teleport(leashHitch.getLocation());
        } else {
            ownerBat.teleport(owner.getLocation());
        }

        Location ownerLocation;
        if (fence != null) {
            ownerLocation = leashHitch.getLocation();
        } else {
            ownerLocation = owner.getLocation();
        }

        double distance = ownerLocation.distance(target.getLocation());
        if (distance > 5) {
            Vector vector = ownerLocation.toVector().subtract(target.getLocation().toVector()).normalize();
            Vector velocity = vector.multiply(distance * 0.1);
            target.setVelocity(velocity);
        }
    }

    private void spawn() {
        this.targetBat = spawnBat(target, owner);
        this.ownerBat = spawnBat(owner, target);

        target.hideEntity(manager.plugin, targetBat);
        owner.hideEntity(manager.plugin, ownerBat);
    }

    private Bat spawnBat(Player player, Player holder) {
        return player.getWorld().spawn(player.getLocation().add(0, 0.5, 0), Bat.class, bat -> {
            bat.setSilent(true);
            bat.setInvisible(true);
            bat.setInvulnerable(true);
            bat.setCollidable(false);
            bat.setCanPickupItems(false);
            bat.setRemoveWhenFarAway(false);
            bat.setLeashHolder(holder);
            bat.getPersistentDataContainer().set(new NamespacedKey(manager.plugin, "bat"), PersistentDataType.BOOLEAN, true);
        });
    }

    public void remove() {
        ownerBat.remove();
        targetBat.remove();
        manager.removeLeash(this);
        if (leashHitch != null) {
            leashHitch.remove();
        }
    }

    private void drop() {
        target.getWorld().dropItem(target.getLocation(), new ItemStack(Material.LEAD));
    }
}
