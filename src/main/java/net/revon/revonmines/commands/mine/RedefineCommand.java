package net.revon.revonmines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.sk89q.worldedit.IncompleteRegionException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.command.argument.MineTargetArgument;
import net.revon.revonmines.model.MineDefinition;
import net.revon.revonmines.model.RegionDefinition;
import net.revon.revonmines.lang.Message;
import net.revon.revonmines.worldedit.Regions;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * {@code /rm redefine <mine[:region]>}: sets a region to the player's WorldEdit selection. Without a region, the
 * mine's first region. Schematic regions move their origin to the player's position instead.
 */
public class RedefineCommand extends SubCommand {

    public RedefineCommand(RevonMines plugin) {
        super(plugin, "redefine", Message.REDEFINE_USAGE, Message.REDEFINE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(argument(TARGET, new MineTargetArgument(registry(), this, MineTargetArgument.Kind.REGION, false))
                .executes(ctx -> {
                    Player player = player(ctx);
                    return forEachTarget(ctx, (sender, mine, target) -> {
                        MineDefinition definition = mine.definition();
                        String regionName = target.second() != null ? target.second()
                                : definition.regions().keySet().iterator().next();
                        RegionDefinition current = definition.regions().get(regionName);

                        RegionDefinition redefined;
                        if (current instanceof RegionDefinition.Schematic schematic) {
                            Location at = player.getLocation();
                            redefined = new RegionDefinition.Schematic(at.getWorld().getName(), schematic.file(),
                                    new RegionDefinition.Vec3(at.getBlockX(), at.getBlockY(), at.getBlockZ()),
                                    schematic.rotate());
                        } else {
                            try {
                                redefined = Regions.fromWorldEdit(Regions.selection(player))
                                        .orElseThrow(() -> fail(sender, Message.CREATE_UNSUPPORTED_SELECTION));
                            } catch (IncompleteRegionException e) {
                                throw fail(sender, Message.CREATE_INCOMPLETE_REGION);
                            }
                        }
                        Message.REDEFINE_SUCCESS.send(sender, mine.name() + ":" + regionName);
                        return definition.withRegion(regionName, redefined);
                    });
                }));
    }
}
