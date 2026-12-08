package net.revon.revonmines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmines.RevonMines;
import net.revon.revonmines.command.SubCommand;
import net.revon.revonmines.gui.MineListMenu;
import net.revon.revonmines.gui.MineMenu;
import net.revon.revonmines.lang.Message;

/** {@code /rm gui [mine]}: the mine list, or one mine's menu. */
public class GuiCommand extends SubCommand {

    public GuiCommand(RevonMines plugin) {
        super(plugin, "gui", Message.GUI_USAGE, Message.GUI_DESCRIPTION, "menu");
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            new MineListMenu(plugin, player(ctx)).open();
            return Command.SINGLE_SUCCESS;
        }).then(singleMine().executes(ctx -> {
            new MineMenu(plugin, player(ctx), new MineListMenu(plugin, player(ctx)), mine(ctx).name()).open();
            return Command.SINGLE_SUCCESS;
        }));
    }
}
