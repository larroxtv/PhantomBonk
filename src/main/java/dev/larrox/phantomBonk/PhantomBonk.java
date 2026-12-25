package dev.larrox.phantomBonk;

import dev.larrox.phantomBonk.command.ReloadCommand;
import dev.larrox.phantomBonk.config.PhantomConfig;
import dev.larrox.phantomBonk.listener.CreatureSpawnListener;
import dev.larrox.phantomBonk.service.PhantomSpawnService;
import dev.larrox.phantomBonk.service.UpdateChecker;
import dev.larrox.phantomBonk.util.MessageUtil;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;

public final class PhantomBonk extends JavaPlugin {

    private BukkitTask updateTask;
    private MessageUtil messages;
    private PhantomConfig phantomConfig;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.messages = new MessageUtil(this);
        this.phantomConfig = PhantomConfig.load(getConfig(), getLogger());
        warnAboutUnknownWorlds();

        scheduleUpdates();

        PhantomSpawnService spawnService = new PhantomSpawnService(this);
        getServer().getPluginManager().registerEvents(new CreatureSpawnListener(spawnService), this);

        ReloadCommand reloadCommand = new ReloadCommand(this, messages);
        PluginCommand command = getCommand("phantombonk");
        if (command != null) {
            command.setExecutor(reloadCommand);
            command.setTabCompleter(reloadCommand);
        } else {
            getLogger().warning("Command 'phantombonk' is missing from plugin.yml — reload command disabled.");
        }
    }

    /**
     * Reloads config.yml. If the file is not valid YAML, the previous settings stay active.
     *
     * @return true if the new config was applied
     */
    public boolean reloadPlugin() {
        try {
            new YamlConfiguration().load(new File(getDataFolder(), "config.yml"));
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().severe("config.yml is not valid, keeping the previous settings: " + e.getMessage());
            return false;
        }

        reloadConfig();
        this.phantomConfig = PhantomConfig.load(getConfig(), getLogger());
        warnAboutUnknownWorlds();
        scheduleUpdates();
        return true;
    }

    private void scheduleUpdates() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
        // Respect the original 1.2 opt-out when upgrading an existing config.
        boolean enabled = getConfig().isSet("updater.enabled") ? getConfig().getBoolean("updater.enabled") : getConfig().getBoolean("settings.check-for-updates", true);
        if (!enabled) {
            return;
        }
        long interval = getConfig().getLong("updater.check-interval", 21_600_000L);
        if (interval < 300_000L) {
            getLogger().warning("updater.check-interval is below 300000 ms. Using 5 minutes.");
            interval = 300_000L;
        }
        long ticks = 1 + (interval - 1) / 50;
        String version = getDescription().getVersion();
        var logger = getLogger();
        updateTask = getServer().getScheduler().runTaskTimerAsynchronously(
                this, () -> UpdateChecker.check(version, logger), 1L, ticks);
    }

    private void warnAboutUnknownWorlds() {
        for (String name : phantomConfig.worldNames()) {
            boolean known = getServer().getWorlds().stream().anyMatch(w -> w.getName().equalsIgnoreCase(name));
            if (!known) {
                getLogger().warning("world-overrides lists '" + name + "', but no world with that name is loaded.");
            }
        }
    }

    public MessageUtil getMessages() {
        return messages;
    }

    public PhantomConfig getPhantomConfig() {
        return phantomConfig;
    }
}
