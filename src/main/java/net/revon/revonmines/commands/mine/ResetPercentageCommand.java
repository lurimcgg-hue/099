package net.revon.revonmines.commands.mine;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.command.argument.MineTargetArgument.Kind;
import net.revon.revonmines.lang.Message;
import org.jetbrains.annotations.Nullable;

/** {@code /rm resetpercentage <mine> <percentage>} or {@code /rm resetpercentage <mine> off} */
public class ResetPercentageCommand extends SubCommand {

    public ResetPercentageCommand(RevonMines plugin) {
        super(plugin, "resetpercentage", Message.RESETPERCENTAGE_USAGE, Message.RESETPERCENTAGE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Kind.MINE)
                .then(Commands.literal("off").executes(ctx -> set(ctx, null)))
                .then(argument("percentage", DoubleArgumentType.doubleArg(0.01, 99.99))
                        .executes(ctx -> set(ctx, DoubleArgumentType.getDouble(ctx, "percentage")))));
    }

    private int set(CommandContext<CommandSourceStack> ctx, @Nullable Double percentage) throws CommandSyntaxException {
        return forEachTarget(ctx, (sender, mine, target) -> {
            if (percentage == null)
                Message.RESETPERCENTAGE_OFF.send(sender, mine.name());
            else
                Message.RESETPERCENTAGE_SUCCESS.send(sender, mine.name(), SetCommand.format(percentage));
            return mine.definition().withReset(mine.definition().reset().withRemainingBelow(percentage));
        });
    }
}
