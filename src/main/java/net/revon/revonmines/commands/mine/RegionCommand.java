package net.revon.revonmines.commands.mine;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.sk89q.worldedit.IncompleteRegionException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.command.argument.MineTargetArgument;
import net.revon.revonmines.lang.Message;
import net.revon.revonmines.model.MineDefinition;
import net.revon.revonmines.model.RegionDefinition;
import net.revon.revonmines.model.yaml.MineReader;
import net.revon.revonmines.worldedit.Regions;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * {@code /rm region add <mine> <name> [schematic]}: a new region from your WorldEdit selection (or a schematic placed
 * where you stand). {@code /rm region remove <mine:region>}: removes a region no step uses.
 */
public class RegionCommand extends SubCommand {

    public RegionCommand(RevonMines plugin) {
        super(plugin, "region", Message.REGION_USAGE, Message.REGION_DESCRIPTION, "regions");
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(Commands.literal("add").then(target(MineTargetArgument.Kind.MINE)
                        .then(argument("name", StringArgumentType.word())
                                .executes(ctx -> add(ctx, null))
                                .then(argument("schematic", StringArgumentType.string())
                                        .suggests((ctx, builder) -> {
                                            String partial = builder.getRemainingLowerCase();
                                            schematicFiles().stream()
                                                    .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(partial))
                                                    .map(n -> n.chars().allMatch(c -> StringReader
                                                            .isAllowedInUnquotedString((char) c)) ? n : '"' + n + '"')
                                                    .forEach(builder::suggest);
                                            return builder.buildFuture();
                                        })
                                        .executes(ctx -> add(ctx, StringArgumentType.getString(ctx, "schematic")))))))
                .then(Commands.literal("remove").then(target(MineTargetArgument.Kind.REGION).executes(this::remove)));
    }

    private int add(CommandContext<CommandSourceStack> ctx, @Nullable String schematic) throws CommandSyntaxException {
        Player player = player(ctx);
        String name = StringArgumentType.getString(ctx, "name");
        if (!MineReader.NAME.matcher(name).matches())
            throw fail(player, Message.CREATE_INVALID_NAME);

        // Read once, the same for every target mine
        RegionDefinition region;
        if (schematic == null) {
            try {
                region = Regions.fromWorldEdit(Regions.selection(player))
                        .orElseThrow(() -> fail(player, Message.CREATE_UNSUPPORTED_SELECTION));
            } catch (IncompleteRegionException e) {
                throw fail(player, Message.CREATE_INCOMPLETE_REGION);
            }
        } else {
            if (!new File(schematicsDir(), schematic).isFile())
                throw fail(player, Message.CREATE_INVALID_SCHEMATIC, schematic);
            Location at = player.getLocation();
            region = new RegionDefinition.Schematic(at.getWorld().getName(), schematic,
                    new RegionDefinition.Vec3(at.getBlockX(), at.getBlockY(), at.getBlockZ()), 0);
        }

        return forEachTarget(ctx, (sender, mine, target) -> {
            MineDefinition definition = mine.definition();
            if (definition.regions().containsKey(name))
                throw fail(sender, Message.REGION_EXISTS, mine.name(), name);
            Message.REGION_ADDED.send(sender, mine.name(), name, region.type());
            return definition.withRegion(name, region);
        });
    }

    private int remove(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        return forEachTarget(ctx, (sender, mine, target) -> {
            MineDefinition definition = mine.definition();
            String name = target.second();
            if (name == null || !definition.regions().containsKey(name))
                throw fail(sender, Message.INVALID_TARGET, target.raw());
            if (definition.regions().size() <= 1)
                throw fail(sender, Message.REGION_LAST, mine.name());
            List<String> users = definition.variants().entrySet().stream()
                    .filter(e -> e.getValue().steps().stream().anyMatch(s -> s.region().equals(name)))
                    .map(java.util.Map.Entry::getKey).toList();
            if (!users.isEmpty())
                throw fail(sender, Message.REGION_IN_USE, name, String.join(", ", users));
            Message.REGION_REMOVED.send(sender, mine.name(), name);
            return definition.withoutRegion(name);
        });
    }

    private File schematicsDir() {
        return new File(plugin.getDataFolder(), "schematics");
    }

    private List<String> schematicFiles() {
        File[] files = schematicsDir().listFiles(File::isFile);
        return files == null ? List.of() : Arrays.stream(files).map(File::getName).sorted().toList();
    }
}
