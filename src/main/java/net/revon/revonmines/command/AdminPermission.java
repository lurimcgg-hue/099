package net.revon.revonmines.command;

import org.bukkit.permissions.Permissible;

/**
 * Permissions for what can run console commands: editing rules, and blocks with NBT ({@code command_block{...}},
 * signs with click events). They are outside {@code revonmines.*} on purpose, also for permission plugins that grant
 * everything starting with {@code revonmines.} for {@code revonmines.*}: a helper given {@code revonmines.*} to manage
 * mines must not get console access with it.
 */
public final class AdminPermission {

    /** Editing rules in the GUI; {@code revonmines-admin.rules.<mine>} for one mine. */
    public static final String RULES = "revonmines-admin.rules";
    /** Blocks and patterns with NBT in {@code /rm set}, {@code /rm pattern} and the GUI. */
    public static final String NBT = "revonmines-admin.nbt";

    private AdminPermission() {
    }

    /** Whether {@code who} may use this block or pattern input. */
    public static boolean allowsBlock(Permissible who, String input) {
        return input.indexOf('{') < 0 || who.hasPermission(NBT);
    }
}
