package net.revon.revonmines.gui;

import net.revon.revonmines.RevonMines;
import net.revon.revonmines.lang.Message;
import net.revon.revonmines.model.RegionDefinition;
import net.revon.revonmines.runtime.Mine;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Pick one of a mine's regions, e.g. for a new step. */
public final class RegionPickMenu extends PagedMenu<String> {

    private final String mine;
    private final Consumer<String> onPick;

    public RegionPickMenu(RevonMines plugin, Player player, Menu parent, String mine, Consumer<String> onPick) {
        super(plugin, player, parent);
        this.mine = mine;
        this.onPick = onPick;
    }

    @Override
    protected Component title() {
        return Message.GUI_TITLE_REGIONS.component(player, mine);
    }

    private Map<String, RegionDefinition> regions() {
        return plugin.getMineRegistry().get(mine).map(Mine::definition).map(d -> d.regions()).orElse(Map.of());
    }

    @Override
    protected List<String> entries() {
        return List.copyOf(regions().keySet());
    }

    @Override
    protected ItemStack icon(String name) {
        RegionDefinition region = regions().get(name);
        Material material = region instanceof RegionDefinition.Schematic ? Material.STRUCTURE_BLOCK : Material.MAP;
        return Icons.item(material, Icons.REGION, player, name, region == null ? "?" : region.type(),
                region == null ? "?" : region.world());
    }

    @Override
    protected @Nullable Click click(String name) {
        return type -> onPick.accept(name);
    }
}
