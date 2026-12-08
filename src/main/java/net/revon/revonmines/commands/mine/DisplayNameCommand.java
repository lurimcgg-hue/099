package net.revon.revonmines.commands.mine;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.command.argument.MineTargetArgument.Kind;
import net.revon.revonmines.lang.Message;
import net.revon.revonmines.lang.Lang;

/** {@code /rm displayname <mine> <display name...>} */
public class DisplayNameCommand extends SubCommand {

    public DisplayNameCommand(RevonMines plugin) {
        super(plugin, "displayname", Message.DISPLAYNAME_USAGE, Message.DISPLAYNAME_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Kind.MINE).then(argument("name", StringArgumentType.greedyString()).executes(ctx -> {
            String displayName = StringArgumentType.getString(ctx, "name");
            return forEachTarget(ctx, (sender, mine, target) -> {
                Message.DISPLAYNAME_SUCCESS.send(sender, mine.name(), Lang.get().parseName(displayName, sender));
                return mine.definition().withDisplayName(displayName);
            });
        })));
    }
}
