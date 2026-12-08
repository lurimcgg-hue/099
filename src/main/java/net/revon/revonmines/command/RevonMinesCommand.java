package net.revon.revonmines.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.commands.generic.ConfirmCommand;
import net.revon.revonmines.commands.generic.HelpCommand;
import net.revon.revonmines.commands.generic.ItemCommand;
import net.revon.revonmines.commands.generic.ListCommand;
import net.revon.revonmines.commands.generic.RedoCommand;
import net.revon.revonmines.commands.generic.ReloadCommand;
import net.revon.revonmines.commands.generic.UndoCommand;
import net.revon.revonmines.commands.mine.*;

import java.util.List;

/**
 * The {@code /revonmines} (alias {@code /rm}) root command. Register new subcommands in the list below.
 */
public final class RevonMinesCommand {

    private static final List<String> ALIASES = List.of("rm");

    private final HelpCommand help;
    private final List<SubCommand> subCommands;

    public RevonMinesCommand(RevonMines plugin) {
        this.help = new HelpCommand(plugin, this);
        this.subCommands = List.of(
                help,
                new ListCommand(plugin),
                new InfoCommand(plugin),
                new CreateCommand(plugin),
                new DeleteCommand(plugin),
                new RenameCommand(plugin),
                new DisplayNameCommand(plugin),
                new RedefineCommand(plugin),
                new RegionCommand(plugin),
                new PatternCommand(plugin),
                new SetCommand(plugin),
                new UnsetCommand(plugin),
                new ResetCommand(plugin),
                new TeleportCommand(plugin),
                new TimerCommand(plugin),
                new ResetPercentageCommand(plugin),
                new GuiCommand(plugin),
                new ReloadCommand(plugin),
                new ItemCommand(plugin),
                new ConfirmCommand(plugin),
                new UndoCommand(plugin),
                new RedoCommand(plugin));
    }

    public void register(Commands registrar) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("revonmines")
                .executes(ctx -> {
                    help.show(ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                });
        subCommands.forEach(sub -> sub.createNodes().forEach(root::then));
        registrar.register(root.build(), "RevonMines command", ALIASES);
    }

    public List<SubCommand> getSubCommands() {
        return subCommands;
    }
}
