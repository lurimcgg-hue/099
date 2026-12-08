package net.revon.revonmines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.RevonMinesCommand;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.lang.Message;
import org.bukkit.command.CommandSender;

public class HelpCommand extends SubCommand {

    private final RevonMinesCommand root;

    public HelpCommand(RevonMines plugin, RevonMinesCommand root) {
        super(plugin, "help", Message.HELP_USAGE, Message.HELP_DESCRIPTION);
        this.root = root;
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            show(sender(ctx));
            return Command.SINGLE_SUCCESS;
        });
    }

    /** Lists the commands the sender can use, or just the version banner without help permission. */
    public void show(CommandSender sender) {
        String version = plugin.getPluginMeta().getVersion();
        if (!hasAccess(sender)) {
            Message.HELP_BANNER.send(sender, version);
            return;
        }

        Message.HELP_HEADER.send(sender, version);
        for (SubCommand command : root.getSubCommands()) {
            if (command.getUsage() == null || !command.hasAccess(sender))
                continue;
            Message.HELP_ENTRY.send(sender, command.getUsage().component(sender),
                    command.getDescription() == null ? "" : command.getDescription().component(sender));
        }
    }
}
