package net.revon.revonmines;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.revon.revonmines.command.RevonMinesCommand;
import net.revon.revonmines.gui.MenuListener;
import net.revon.revonmines.items.ItemLibrary;
import net.revon.revonmines.model.yaml.MineFormatException;
import net.revon.revonmines.model.yaml.MineReader;
import net.revon.revonmines.reset.MineListener;
import net.revon.revonmines.reset.MineResetter;
import net.revon.revonmines.reset.ResetScheduler;
import net.revon.revonmines.rules.BuiltInComponents;
import net.revon.revonmines.rules.RuleRegistry;
import net.revon.revonmines.runtime.MineRegistry;
import net.revon.revonmines.utils.helper.CompatibilityProvider;
import net.revon.revonmines.lang.Lang;
import net.revon.revonmines.utils.placeholders.RevonMinePlaceHolders;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.logging.Level;

public final class RevonMines extends JavaPlugin {

    private static RevonMines INSTANCE;

    public static RevonMines getInstance() {
        return INSTANCE;
    }

    private final RuleRegistry ruleRegistry = new RuleRegistry();
    private MineRegistry mineRegistry;
    private ItemLibrary itemLibrary;
    private net.revon.revonmines.reset.BlockHealth blockHealth;
    private net.revon.revonmines.rules.RuleLibrary ruleLibrary;
    private final net.revon.revonmines.rules.RuleTasks ruleTasks = new net.revon.revonmines.rules.RuleTasks(this);
    private MineResetter resetter;
    private net.revon.revonmines.runtime.Variables variables;
    private ResetScheduler resetScheduler;
    private RevonMinesCommand revonMinesCommand;

    @Override
    public void onLoad() {
        INSTANCE = this;
        saveDefaultConfig();
    }

    @Override
    public void onEnable() {
        CompatibilityProvider.checkCompatibility();
        new Lang(this).load();

        // Before the mines: converted CataMines 2 mines save their custom items in it
        itemLibrary = new ItemLibrary(new File(getDataFolder(), "items.yml"), getLogger());
        itemLibrary.load();
        mineRegistry = new MineRegistry(getDataFolder().toPath().resolve("mines"),
                getDataFolder().toPath().resolve("data"), getLogger());
        mineRegistry.setV2Items(itemLibrary::importV2);
        try {
            MineRegistry.LoadResult result = mineRegistry.loadAll();
            getLogger().info("Loaded " + result.loaded() + " mines"
                    + (result.failed().isEmpty() ? "" : ", " + result.failed().size() + " failed (see above)"));
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not load mines", e);
        }

        variables = new net.revon.revonmines.runtime.Variables(getDataFolder().toPath().resolve("variables.yml"));
        try {
            variables.load();
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not load variables.yml", e);
        }
        mineRegistry.setVariables(variables);
        // Rules change variables often (every block): save them every minute instead
        getServer().getScheduler().runTaskTimerAsynchronously(this, this::saveVariables, 1200, 1200);

        BuiltInComponents.register(ruleRegistry);
        if (!new File(getDataFolder(), "rules.yml").exists())
            saveResource("rules.yml", false);
        ruleLibrary = new net.revon.revonmines.rules.RuleLibrary(getDataFolder().toPath().resolve("rules.yml"),
                ruleRegistry, getLogger());
        ruleLibrary.load();
        resetter = new MineResetter(this, mineRegistry, new File(getDataFolder(), "schematics"),
                CompatibilityProvider.isFaweEnabled(), ruleRegistry);
        loadMineDefaults();
        // One tick later, when all worlds are loaded and other plugins had a chance to register rule components:
        // prepare every mine so the first reset doesn't lag
        getServer().getScheduler().runTask(this, () -> {
            ruleLibrary.compileAll();
            resetter.warmUp(mineRegistry.all());
        });
        resetScheduler = new ResetScheduler(this, mineRegistry, resetter);
        resetScheduler.start();
        blockHealth = new net.revon.revonmines.reset.BlockHealth(this);
        getServer().getPluginManager().registerEvents(new MineListener(this, mineRegistry, resetter, blockHealth), this);
        getServer().getPluginManager().registerEvents(
                new net.revon.revonmines.reset.PresenceListener(mineRegistry, resetter), this);
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);

        if (CompatibilityProvider.isSkriptEnabled()) {
            boolean on;
            try {
                on = net.revon.revonmines.skript.SkriptHook.enable(this);
            } catch (LinkageError e) {
                getLogger().warning("Skript support is off: this Skript version isn't supported: " + e);
                on = false;
            }
            if (!on)
                CompatibilityProvider.skriptFailed();
        }

        revonMinesCommand = new RevonMinesCommand(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                event -> revonMinesCommand.register(event.registrar()));

        if (CompatibilityProvider.isPapiEnabled())
            new RevonMinePlaceHolders(this).register();
    }

    @Override
    public void onDisable() {
        if (blockHealth != null)
            blockHealth.clear();
        if (resetScheduler != null)
            resetScheduler.stop();
        if (resetter != null)
            resetter.shutdown(10_000);
        if (mineRegistry != null)
            mineRegistry.saveAllStates();
        if (variables != null)
            saveVariables();
        INSTANCE = null;
    }

    public MineRegistry getMineRegistry() {
        return mineRegistry;
    }

    /** Variables set by rules. */
    public net.revon.revonmines.runtime.Variables getVariables() {
        return variables;
    }

    private void saveVariables() {
        try {
            variables.saveIfChanged();
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not save variables.yml", e);
        }
    }

    /** Register custom actions, targeters and conditions here (in your plugin's onEnable). */
    public RuleRegistry getRuleRegistry() {
        return ruleRegistry;
    }

    /**
     * (Re)reads {@code mine-defaults} from {@code config.yml}. On problems the previous defaults stay in use.
     *
     * @return the problems, empty if it was read fine
     */
    public List<String> loadMineDefaults() {
        File file = new File(getDataFolder(), "config.yml");
        try {
            String yaml = file.exists() ? Files.readString(file.toPath(), StandardCharsets.UTF_8) : "";
            resetter.setMsPerTick(getConfig().getInt("reset-ms-per-tick", 10));
            resetter.setDefaults(MineReader.readDefaults(yaml));
            return List.of();
        } catch (MineFormatException e) {
            getLogger().warning(e.getMessage());
            return e.getProblems();
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not read config.yml", e);
            return List.of("config.yml: can't read file: " + e.getMessage());
        }
    }

    public net.revon.revonmines.reset.BlockHealth getBlockHealth() {
        return blockHealth;
    }

    public ItemLibrary getItemLibrary() {
        return itemLibrary;
    }

    /** The named rules of rules.yml. */
    public net.revon.revonmines.rules.RuleLibrary getRuleLibrary() {
        return ruleLibrary;
    }

    public net.revon.revonmines.rules.RuleTasks getRuleTasks() {
        return ruleTasks;
    }

    public MineResetter getResetter() {
        return resetter;
    }

    public ResetScheduler getResetScheduler() {
        return resetScheduler;
    }

    public RevonMinesCommand getRevonMinesCommand() {
        return revonMinesCommand;
    }
}
