package net.revon.revonmines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.lang.Message;
import net.revon.revonmines.utils.undo.UndoManager;

import java.io.IOException;
import java.util.logging.Level;

public class RedoCommand extends SubCommand {

    public RedoCommand(RevonMines plugin) {
        super(plugin, "redo", Message.REDO_USAGE, Message.REDO_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            UndoManager.Result result;
            try {
                result = UndoManager.redo(sender(ctx), registry());
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Redo failed", e);
                throw fail(sender(ctx), Message.COMMAND_ERROR, "redo");
            }
            if (result == null)
                throw fail(sender(ctx), Message.REDO_EMPTY);
            plugin.getResetter().clearCache();
            Message.REDO_SUCCESS.send(sender(ctx), result.restored(), result.description());
            return Command.SINGLE_SUCCESS;
        });
    }
}
