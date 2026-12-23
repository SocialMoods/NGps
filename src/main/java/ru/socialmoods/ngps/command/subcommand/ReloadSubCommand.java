package ru.socialmoods.ngps.command.subcommand;

import cn.nukkit.Player;
import ru.socialmoods.ngps.NGps;
import ru.socialmoods.ngps.Settings;
import ru.socialmoods.ngps.command.BaseSubCommand;
import ru.socialmoods.ngps.utils.Language;

import java.util.Map;

public class ReloadSubCommand extends BaseSubCommand {

    private final NGps plugin;

    public ReloadSubCommand(NGps plugin) {
        super("reload", "ngps.admin");
        this.plugin = plugin;
    }

    @Override
    protected void execute(Player player, String label, Map<Integer, String> args) {
        if (!args.isEmpty()) {
            player.sendMessage(Language.get("command-usage-reload", label));
            return;
        }
        try {
            Settings.reload(this.plugin);
        } catch (RuntimeException error) {
            this.plugin.getLogger().error("Failed to reload NGps configuration", error);
            player.sendMessage(Language.get("generic-reload-error"));
            return;
        }
        player.sendMessage(Language.get("generic-reloaded"));
    }
}
