package ir.mmk.cubegen.template;

import ir.mmk.cubegen.CubeGen;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;

public class TemplateManager {

    // Retain newer materials when an older server saves the template.
    private final Map<String, Map<String, Object>> unavailable = new HashMap<>();
    private final CubeGen plugin;
    private final File templateFile;
    private YamlConfiguration templateConfig;
    private final Map<String, CubeTemplate> templates = new LinkedHashMap<>();

    public TemplateManager(CubeGen plugin) {
        this.plugin = plugin;
        this.templateFile = new File(plugin.getDataFolder(), "cubegens.yml");
        load();
    }

    public void load() {
        templates.clear();
        unavailable.clear();
        if (!templateFile.exists()) {
            plugin.saveResource("cubegens.yml", false);
        }

        templateConfig = YamlConfiguration.loadConfiguration(templateFile);
        if (adaptDiamondDefaults(templateConfig)) {
            try {
                templateConfig.save(templateFile);
            } catch (IOException e) {
                plugin.getLogger().log(Level.WARNING, "Cannot save legacy diamond weights", e);
            }
        }
        ConfigurationSection templatesSection = templateConfig.getConfigurationSection("templates");

        if (templatesSection == null) {
            templatesSection = templateConfig.createSection("templates");
        }

        for (String id : templatesSection.getKeys(false)) {
            ConfigurationSection sec = templatesSection.getConfigurationSection(id);
            if (sec == null) continue;

            String name = sec.getString("name", id);
            int size = sec.getInt("size", 5);
            String type = sec.getString("type", "protect");
            int regen = sec.getInt("regen", 10);

            CubeTemplate template = new CubeTemplate(id, name, size, type, regen);

            // Load blocks
            ConfigurationSection blocksSec = sec.getConfigurationSection("blocks");
            if (blocksSec != null) {
                for (String matKey : blocksSec.getKeys(false)) {
                    Material mat = Material.matchMaterial(matKey);
                    if (mat != null && mat.isBlock()) {
                        double chance = blocksSec.getDouble(matKey, 100.0);
                        template.setBlockChance(mat, chance);
                    } else if (mat == null) {
                        unavailable.computeIfAbsent(id, key -> new LinkedHashMap<>())
                                .put(matKey, blocksSec.get(matKey));
                    }
                }
            }

            // Load linked item if present
            if (sec.contains("item")) {
                ItemStack item = sec.getItemStack("item");
                template.setLinkedItem(item);
            }

            templates.put(id.toLowerCase(Locale.ROOT), template);
        }

        plugin.getLogger().info("Loaded " + templates.size() + " MineCubes templates from cubegens.yml");
    }

    // Only migrate the original bundled weights. Preserve custom templates verbatim.
    static boolean adaptDiamondDefaults(YamlConfiguration config) {
        if (Material.getMaterial("DEEPSLATE") != null) return false;
        ConfigurationSection blocks = config.getConfigurationSection("templates.diamond.blocks");
        if (blocks == null || blocks.getKeys(false).size() != 4
                || blocks.getDouble("STONE") != 50 || blocks.getDouble("DEEPSLATE") != 30
                || blocks.getDouble("DIAMOND_ORE") != 15 || blocks.getDouble("DEEPSLATE_DIAMOND_ORE") != 5) {
            return false;
        }
        blocks.set("STONE", 80.0);
        blocks.set("DIAMOND_ORE", 20.0);
        blocks.set("DEEPSLATE", null);
        blocks.set("DEEPSLATE_DIAMOND_ORE", null);
        return true;
    }

    public void save() {
        if (templateConfig == null) {
            templateConfig = new YamlConfiguration();
        }

        templateConfig.set("templates", null); // clear
        ConfigurationSection templatesSection = templateConfig.createSection("templates");

        for (CubeTemplate template : templates.values()) {
            ConfigurationSection sec = templatesSection.createSection(template.getId());
            sec.set("name", template.getDisplayName());
            sec.set("size", template.getSize());
            sec.set("type", template.getType());
            sec.set("regen", template.getRegenInterval());

            ConfigurationSection blocksSec = sec.createSection("blocks");
            unavailable.getOrDefault(template.getId(), Collections.emptyMap()).forEach(blocksSec::set);
            for (Map.Entry<Material, Double> entry : template.getBlockChances().entrySet()) {
                blocksSec.set(entry.getKey().name(), entry.getValue());
            }

            if (template.getRawLinkedItem() != null) {
                sec.set("item", template.getRawLinkedItem());
            }
        }

        try {
            templateConfig.save(templateFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save cubegens.yml!", e);
        }
    }

    public CubeTemplate getTemplate(String id) {
        if (id == null) return null;
        return templates.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<CubeTemplate> getAllTemplates() {
        return Collections.unmodifiableCollection(templates.values());
    }

    public Set<String> getTemplateIds() {
        return Collections.unmodifiableSet(templates.keySet());
    }

    public boolean createTemplate(String id, int size, String type, int regen) {
        String key = id.toLowerCase(Locale.ROOT);
        if (templates.containsKey(key)) {
            return false;
        }

        CubeTemplate template = new CubeTemplate(id, id, size, type, regen);
        template.setBlockChance(Material.STONE, 80.0);
        template.setBlockChance(Material.COBBLESTONE, 20.0);
        templates.put(key, template);
        save();
        return true;
    }

    public boolean deleteTemplate(String id) {
        String key = id.toLowerCase(Locale.ROOT);
        CubeTemplate removed = templates.remove(key);
        if (removed != null) {
            unavailable.remove(removed.getId());
            save();
            return true;
        }
        return false;
    }

}
