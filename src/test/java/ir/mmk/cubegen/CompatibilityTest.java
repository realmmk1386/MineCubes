package ir.mmk.cubegen;

import ir.mmk.cubegen.commands.CubeGenCommand;
import ir.mmk.cubegen.template.CubeTemplate;
import ir.mmk.cubegen.util.ItemUtil;
import ir.mmk.cubegen.util.MessageUtil;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompatibilityTest {
    @Test public void descriptor() throws Exception {
        PluginDescriptionFile file = new PluginDescriptionFile(getClass().getResourceAsStream("/plugin.yml"));
        assertEquals("1.16", file.getAPIVersion());
        assertEquals(CubeGen.class.getName(), file.getMain());
        assertEquals(java.util.Collections.singleton("minecubes"), file.getCommands().keySet());
        assertEquals(java.util.Arrays.asList("minecube", "mcube", "cubegen", "cg"),
                file.getCommands().get("minecubes").get("aliases"));
        assertFalse(file.getVersion().contains("$"));
        assertNull(getClass().getResource("/paper-plugin.yml"));
    }

    @Test public void templateWeights() {
        CubeTemplate t = new CubeTemplate("test");
        assertEquals(Material.STONE, t.getRandomMaterial());
        t.setBlockChance(Material.GOLD_ORE, 1);
        assertEquals(Material.GOLD_ORE, t.getRandomMaterial());
        t.setBlockChance(Material.GOLD_ORE, 0);
        assertEquals(Material.STONE, t.getRandomMaterial());
    }

    @Test public void replaceable() {
        assertTrue(ItemUtil.isReplaceable(Material.AIR));
        assertTrue(ItemUtil.isReplaceable(Material.TALL_GRASS));
        assertFalse(ItemUtil.isReplaceable(Material.GRASS_BLOCK));
        assertFalse(ItemUtil.isReplaceable(Material.SNOW_BLOCK));
    }

    @Test public void smelting() {
        ItemStack result = ItemUtil.getSmeltedResult(new ItemStack(Material.IRON_ORE, 3));
        assertEquals(Material.IRON_INGOT, result.getType());
        assertEquals(3, result.getAmount());
    }

    @Test public void colors() {
        assertEquals("§x§a§b§1§2§3§4Hi§r", MessageUtil.colorize("&#ab1234Hi&r"));
    }

    @Test public void nonAdmin() {
        List<String> messages = new ArrayList<>();
        CommandSender sender = (CommandSender) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{CommandSender.class}, (proxy, method, args) -> {
                    if (method.getName().equals("hasPermission")) return false;
                    if (method.getName().equals("sendMessage")) messages.add((String) args[0]);
                    return null;
                });
        CubeGenCommand cmd = new CubeGenCommand(null);
        cmd.onCommand(sender, null, "cg", new String[]{"reload"});
        assertTrue(messages.get(0).contains("permission"));
        assertFalse(cmd.onTabComplete(sender, null, "cg", new String[]{""}).contains("reload"));
        assertTrue(cmd.onTabComplete(sender, null, "cg", new String[]{"template", ""}).isEmpty());
    }
}
