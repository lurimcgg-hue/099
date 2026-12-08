package net.revon.revonmines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.runtime.Mine;
import net.revon.revonmines.lang.Message;
import net.revon.revonmines.utils.undo.UndoManager;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;

/** {@code /rm delete <mine>}: deletes the mine file (undoable with {@code /rm undo}). */
public class DeleteCommand extends SubCommand {

    public DeleteCommand(RevonMines plugin) {
        super(plugin, "delete", Message.DELETE_USAGE, Message.DELETE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(singleMine().executes(ctx -> {
            Mine mine = mine(ctx);
            try {
                registry().delete(mine);
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not delete mine " + mine.name(), e);
                throw fail(sender(ctx), Message.DELETE_FAILED, mine.name());
            }
            UndoManager.record(sender(ctx), Map.of(mine.name(), mine.definition()), "/" + ctx.getInput());
            Message.DELETE_SUCCESS.send(sender(ctx), mine.name());
            return Command.SINGLE_SUCCESS;
        }));
    }
}
