package net.revon.revonmines.skript;

import ch.njol.skript.Skript;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import net.revon.revonmines.api.event.RevonMineResetCompleteEvent;
import net.revon.revonmines.api.event.RevonMineResetEvent;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** {@code reset cause} in the reset events: {@code timer}, {@code remaining}, {@code command} or {@code plugin}. */
public final class ExprResetCause extends SimpleExpression<String> {

    @Override
    public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed,
            SkriptParser.ParseResult parseResult) {
        if (!getParser().isCurrentEvent(RevonMineResetEvent.class, RevonMineResetCompleteEvent.class)) {
            Skript.error("The reset cause can only be used in the mine reset events");
            return false;
        }
        return true;
    }

    @Override
    protected String @Nullable [] get(Event event) {
        Enum<?> cause = switch (event) {
            case RevonMineResetEvent e -> e.getCause();
            case RevonMineResetCompleteEvent e -> e.getCause();
            default -> null;
        };
        return cause == null ? new String[0] : new String[] { cause.name().toLowerCase(Locale.ROOT) };
    }

    @Override
    public boolean isSingle() {
        return true;
    }

    @Override
    public Class<? extends String> getReturnType() {
        return String.class;
    }

    @Override
    public String toString(@Nullable Event event, boolean debug) {
        return "reset cause";
    }
}
