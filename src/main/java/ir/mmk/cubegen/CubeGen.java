package ir.mmk.cubegen;

import ir.mmk.cubegen.commands.CubeGenCommand;
import ir.mmk.cubegen.cube.PlacedCubeManager;
import ir.mmk.cubegen.data.PlayerDataManager;
import ir.mmk.cubegen.gui.CubeManageGui;
import ir.mmk.cubegen.gui.TemplateBlockEditorGui;
import ir.mmk.cubegen.listener.CubeBlockListener;
import ir.mmk.cubegen.listener.CubeInteractListener;
import ir.mmk.cubegen.listener.PlayerJoin;
import ir.mmk.cubegen.template.TemplateManager;
import ir.mmk.cubegen.util.ItemUtil;
import ir.mmk.cubegen.util.MessageUtil;
import ir.mmk.cubegen.util.SchedulerAdapter;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Material;
import org.bukkit.command.PluginCommand;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class CubeGen extends JavaPlugin {

    private static CubeGen plugin;

    private SchedulerAdapter schedulerAdapter;
    private PlayerDataManager playerDataManager;
    private TemplateManager templateManager;
    private PlacedCubeManager placedCubeManager;

    @Override
    public void onLoad() {
        plugin = this;
    }

    @Override
    public void onEnable() {
        plugin = this;

        // 1. Initialize utilities & schedulers
        this.schedulerAdapter = new SchedulerAdapter(this);
        ItemUtil.init(this);

        // 2. Load configurations
        installServerDefaults();
        reloadConfig();

        // 3. Initialize managers
        this.playerDataManager = new PlayerDataManager(this);
        this.templateManager = new TemplateManager(this);
        this.placedCubeManager = new PlacedCubeManager(this);

        // 4. Register event listeners
        getServer().getPluginManager().registerEvents(new PlayerJoin(this), this);
        getServer().getPluginManager().registerEvents(new CubeInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new CubeBlockListener(this), this);
        getServer().getPluginManager().registerEvents(new TemplateBlockEditorGui(), this);
        getServer().getPluginManager().registerEvents(new CubeManageGui(), this);
        getServer().getPluginManager().registerEvents(new ir.mmk.cubegen.gui.CubeStorageGui(), this);

        PluginCommand command = getCommand("minecubes");
        if (command == null) throw new IllegalStateException("Missing minecubes command in plugin.yml");
        CubeGenCommand handler = new CubeGenCommand(this);
        command.setExecutor(handler);
        command.setTabCompleter(handler);
    }

    @Override
    public void onDisable() {
        if (placedCubeManager != null) {
            placedCubeManager.stopAll();
            placedCubeManager.save();
        }
        if (templateManager != null) {
            templateManager.save();
        }

        MessageUtil.sendMessage(getServer().getConsoleSender(), "&8[&b&lMine&e&lCubes&8] &cPlugin has been disabled.");
    }

    private void installServerDefaults() {
        Path file = getDataFolder().toPath().resolve("config.yml");
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getResource("config.yml"), StandardCharsets.UTF_8))) {
            List<String> lines = reader.lines().collect(Collectors.toList());
            // Only filter new or untouched stock files. Keep comments and custom settings.
            if (Files.exists(file) && !Files.readAllLines(file, StandardCharsets.UTF_8).equals(lines)) return;
            int start = lines.indexOf("  blocks:");
            if (start >= 0) {
                lines.subList(start + 1, lines.size()).removeIf(line -> {
                    if (!line.matches("    [A-Z0-9_]+: true")) return false;
                    Material material = Material.getMaterial(line.substring(4, line.indexOf(':')));
                    return material == null || !material.isBlock();
                });
            }
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot install config.yml", e);
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        if (templateManager != null) {
            templateManager.load();
        }
        if (placedCubeManager != null) {
            placedCubeManager.stopAll();
            placedCubeManager.load();
        }
    }

    public static CubeGen getPlugin() {
        return plugin;
    }

    public SchedulerAdapter getSchedulerAdapter() {
        return schedulerAdapter;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public TemplateManager getTemplateManager() {
        return templateManager;
    }

    public PlacedCubeManager getPlacedCubeManager() {
        return placedCubeManager;
    }
}
