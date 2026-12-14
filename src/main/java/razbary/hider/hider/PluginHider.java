package razbary.hider.hider;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;
import razbary.hider.hider.config.PluginConfig;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public final class PluginHider extends JavaPlugin implements Listener {

    private static final String BYPASS = "plugin-hider.bypass";
    private static final String DEFAULT_MESSAGE = "<red>You cannot use this command.</red>";

    private PluginConfig config;
    private Set<String> commands = Set.of();
    private Set<String> exact = Set.of();
    private Set<String> whole = Set.of();

    @Override
    public void onEnable() {
        config = new PluginConfig(this);
        readConfig();
        getServer().getPluginManager().registerEvents(this, this);

        try {
            registerCommand("reloadconfig", "Reloads the config.", new BasicCommand() {
                @Override
                public void execute(CommandSourceStack source, String[] args) {
                    readConfig();
                    rebuild();
                    getServer().getOnlinePlayers().forEach(Player::updateCommands);
                    source.getSender().sendMessage(Component.text("Config reloaded."));
                }

                @Override
                public String permission() {
                    return "plugin-hider.reload";
                }
            });
        } catch (RuntimeException problem) {
            getLogger().warning("Could not register /reloadconfig: " + problem.getMessage());
        }

        getServer().getScheduler().runTask(this, this::rebuild);
    }

    private void readConfig() {
        config.reload();
        commands = readList("commands");

        Set<String> names = new LinkedHashSet<>();
        Set<String> spaces = new LinkedHashSet<>();
        for (String entry : readList("namespaces")) {
            if (entry.contains(":")) {
                names.add(entry);
            } else {
                spaces.add(entry);
            }
        }
        exact = names;
        whole = spaces;
    }

    private void rebuild() {
        if (commands.isEmpty() && exact.isEmpty() && whole.isEmpty()) {
            getLogger().info("No commands to hide.");
            return;
        }

        Set<String> keys = knownKeys();
        Set<String> hidden = new TreeSet<>();
        for (String key : keys) {
            if (isHidden(key)) {
                hidden.add(key);
            }
        }

        Set<String> entries = new LinkedHashSet<>(commands);
        entries.addAll(exact);
        entries.addAll(whole);
        entries.removeIf(entry -> keys.stream().anyMatch(key -> matches(entry, key)));
        for (String entry : entries) {
            getLogger().warning("Config entry '" + entry + "' did not match any command.");
        }

        getLogger().info("Hiding " + hidden.size()
                + " command(s) from players without op or " + BYPASS + ".");
        getLogger().info("Hidden commands: " + String.join(", ", hidden));
    }

    private static boolean matches(String entry, String key) {
        if (entry.contains(":")) {
            return key.equals(entry);
        }
        return label(key).equals(entry) || namespace(key).equals(entry);
    }

    @EventHandler
    public void onCommandSend(PlayerCommandSendEvent event) {
        if (commands.isEmpty() && exact.isEmpty() && whole.isEmpty() || isAllowed(event.getPlayer())) {
            return;
        }

        Collection<String> visible = event.getCommands();
        visible.removeIf(this::isHidden);
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (isAllowed(player)) {
            return;
        }

        String name = commandName(event.getMessage());
        if (name.isEmpty() || !isHidden(name)) {
            return;
        }

        event.setCancelled(true);
        player.sendMessage(config.getMessage("message", DEFAULT_MESSAGE));
    }

    private boolean isAllowed(Player player) {
        return player.isOp() || player.hasPermission(BYPASS);
    }

    private boolean isHidden(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        int colon = key.indexOf(':');
        if (colon < 0) {
            return commands.contains(key);
        }
        return whole.contains(key.substring(0, colon))
                || exact.contains(key)
                || commands.contains(key.substring(colon + 1));
    }

    private Set<String> knownKeys() {
        Set<String> keys = new LinkedHashSet<>();
        if (getServer().getCommandMap().getKnownCommands() == null) {
            return keys;
        }
        for (String key : getServer().getCommandMap().getKnownCommands().keySet()) {
            keys.add(key.toLowerCase(Locale.ROOT));
        }
        return keys;
    }

    private static String commandName(String message) {
        String text = message.trim().replaceFirst("^/+", "");
        int space = text.indexOf(' ');
        return (space < 0 ? text : text.substring(0, space)).toLowerCase(Locale.ROOT);
    }

    private static String label(String key) {
        int colon = key.indexOf(':');
        return colon < 0 ? key : key.substring(colon + 1);
    }

    private static String namespace(String key) {
        int colon = key.indexOf(':');
        return colon < 0 ? "" : key.substring(0, colon);
    }

    private Set<String> readList(String path) {
        Set<String> result = new LinkedHashSet<>();
        List<?> raw = config.get().getList(path);
        if (raw == null) {
            return result;
        }

        for (Object item : raw) {
            if (!(item instanceof String text)) {
                getLogger().warning("Item in '" + path + "' is not text. "
                        + "Put quotes around it, like this: - \"?\"");
                continue;
            }
            String cleaned = text.trim().replaceFirst("^/+", "").toLowerCase(Locale.ROOT);
            if (!cleaned.isEmpty()) {
                result.add(cleaned);
            }
        }
        return result;
    }
}
