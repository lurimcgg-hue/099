package net.revon.revonmines.api;

/** Why a mine resets. Available to rules as {@code <reset.cause>} (lower case). */
public enum ResetCause {
    /** The mine's reset timer ran out. */
    TIMER,
    /** Fewer blocks are left than {@code remaining-below}. */
    REMAINING,
    /** {@code /rm reset}, also from the menu. */
    COMMAND,
    /** Another plugin, through {@code RevonMines.getInstance().getResetter().reset(mine, ResetCause.PLUGIN)}. */
    PLUGIN
}
