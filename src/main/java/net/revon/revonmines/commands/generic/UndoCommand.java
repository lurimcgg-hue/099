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

public class UndoCommand extends SubCommand {

    public UndoCommand(RevonMines plugin) {
        super(plugin, "undo", Message.UNDO_USAGE, Message.UNDO_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            UndoManager.Result result;
            try {
                result = UndoManager.undo(sender(ctx), registry());
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Undo failed", e);
                throw fail(sender(ctx), Message.COMMAND_ERROR, "undo");
            }
            if (result == null)
                throw fail(sender(ctx), Message.UNDO_EMPTY);
            plugin.getResetter().clearCache();
            Message.UNDO_SUCCESS.send(sender(ctx), result.restored(), result.description());
            return Command.SINGLE_SUCCESS;
        });
    }
}
