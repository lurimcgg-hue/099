package net.revon.revonmines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.runtime.Mine;
import net.revon.revonmines.lang.Lang;
import net.revon.revonmines.lang.Message;
import org.bukkit.command.CommandSender;

import java.util.List;

public class ListCommand extends SubCommand {

    public ListCommand(RevonMines plugin) {
        super(plugin, "list", Message.LIST_USAGE, Message.LIST_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            CommandSender sender = sender(ctx);
            if (registry().fileNames().isEmpty())
                throw fail(sender, Message.NO_MINES);
            Message.LIST_HEADER.send(sender);
            for (String name : registry().fileNames()) {
                Mine mine = registry().get(name).orElse(null);
                if (mine == null) {
                    Message.LIST_ENTRY_BROKEN.send(sender, name);
                    continue;
                }
                List<String> problems = plugin.getResetter().problems(mine);
                if (problems.isEmpty())
                    Message.LIST_ENTRY.send(sender, name, Lang.get().parseName(mine.definition().displayName(), sender),
                            Math.round(mine.state().remainingPercent()));
                else
                    Message.LIST_ENTRY_SUSPENDED.send(sender, name,
                            Lang.get().parseName(mine.definition().displayName(), sender), problems.size());
            }
            return Command.SINGLE_SUCCESS;
        });
    }
}
