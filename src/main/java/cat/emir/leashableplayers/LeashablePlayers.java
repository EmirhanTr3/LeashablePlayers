package cat.emir.leashableplayers;

import cat.emir.leashableplayers.listeners.LeashListeners;
import cat.emir.leashableplayers.leash.LeashManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class LeashablePlayers extends JavaPlugin {
    @Getter
    private static LeashablePlayers instance;
    @Getter
    private LeashManager leashManager;

    @Override
    public void onEnable() {
        instance = this;
        leashManager = new LeashManager(this);
        leashManager.run();

        Bukkit.getPluginManager().registerEvents(new LeashListeners(), this);
    }

    @Override
    public void onDisable() {
        instance = null;
    }
}
