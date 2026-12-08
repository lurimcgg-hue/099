package net.revon.revonmines.commands.mine;

import net.revon.revonmines.api.ResetCause;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.command.argument.MineTargetArgument.Kind;
import net.revon.revonmines.reset.MineResetter;
import net.revon.revonmines.lang.Message;
import net.revon.revonmines.worldedit.CompiledMine;

import java.util.concurrent.CompletionException;

/** {@code /rm reset <mine>} */
public class ResetCommand extends SubCommand {

    public ResetCommand(RevonMines plugin) {
        super(plugin, "reset", Message.RESET_USAGE, Message.RESET_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Kind.MINE).executes(ctx -> forEachTarget(ctx, (sender, mine, target) -> {
            plugin.getResetter().reset(mine, ResetCause.COMMAND).whenComplete((result, error) -> {
                Throwable cause = error instanceof CompletionException ? error.getCause() : error;
                if (cause instanceof CompiledMine.CompileException compile)
                    Message.RESET_FAILED.send(sender, mine.name(), String.join("; ", compile.problems()));
                else if (cause != null)
                    Message.COMMAND_ERROR.send(sender, mine.name());
                else if (result == MineResetter.Result.CANCELLED)
                    Message.RESET_CANCELLED.send(sender, mine.name());
                else if (result == MineResetter.Result.ALREADY_RESETTING)
                    Message.RESET_ALREADY.send(sender, mine.name());
                else
                    Message.RESET_SUCCESS.send(sender, mine.name());
            });
            return mine.definition();
        })));
    }
}
