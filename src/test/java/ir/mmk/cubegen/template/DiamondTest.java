package ir.mmk.cubegen.template;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class DiamondTest {
    private YamlConfiguration defaults() {
        return YamlConfiguration.loadConfiguration(new InputStreamReader(
                getClass().getResourceAsStream("/cubegens.yml"), StandardCharsets.UTF_8));
    }

    @Test public void legacyDistribution() {
        YamlConfiguration config = defaults();
        assertTrue(TemplateManager.adaptDiamondDefaults(config));
        String path = "templates.diamond.blocks.";
        assertEquals(80, config.getInt(path + "STONE"));
        assertEquals(20, config.getInt(path + "DIAMOND_ORE"));
        assertFalse(config.contains(path + "DEEPSLATE"));
        assertFalse(config.contains(path + "DEEPSLATE_DIAMOND_ORE"));
        assertFalse(TemplateManager.adaptDiamondDefaults(config));
    }

    @Test public void customWeightsArePreserved() {
        YamlConfiguration config = defaults();
        config.set("templates.diamond.blocks.STONE", 17);
        String original = config.saveToString();
        assertFalse(TemplateManager.adaptDiamondDefaults(config));
        assertEquals(original, config.saveToString());
    }
}
