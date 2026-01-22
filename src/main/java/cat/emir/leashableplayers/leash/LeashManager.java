package cat.emir.leashableplayers.leash;

import cat.emir.leashableplayers.LeashablePlayers;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class LeashManager {
    protected final LeashablePlayers plugin;
    @Getter
    private final Set<Leash> leashes = new HashSet<>();

    public LeashManager(LeashablePlayers plugin) {
        this.plugin = plugin;
    }

    public boolean isLeashed(Player target) {
        return leashes.stream().anyMatch(l -> l.getTarget().getUniqueId() == target.getUniqueId());
    }

    public void leashFence(Player owner, Block fence) {
        leashes.stream()
                .filter(leash -> leash.getOwner().getUniqueId() == owner.getUniqueId())
                .forEach(leash -> {
                    leash.toggleFence(fence);
                });
    }

    public void createLeash(Player owner, Player target) {
        Leash leash = new Leash(this, owner, target);
        leashes.add(leash);
    }

    public void removeLeash(Leash leash) {
        leashes.remove(leash);
    }

    public void run() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Leash leash : leashes) {
                leash.update();
            }
        }, 0, 0);
    }
}
