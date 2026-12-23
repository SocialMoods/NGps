package ru.socialmoods.ngps.command;

import cn.nukkit.command.CommandSender;
import ru.socialmoods.ngps.NGps;
import ru.socialmoods.ngps.command.subcommand.ReloadSubCommand;
import ru.socialmoods.ngps.utils.Language;

import java.util.Map;

public class GpsAdminCommand extends BaseCommand {

    public GpsAdminCommand(NGps plugin) {
        super("gpsadmin", "command-admin-description");
        this.setPermission("ngps.admin");
        this.registerSubCommand(new ReloadSubCommand(plugin));
    }

    @Override
    protected void executeDefault(CommandSender sender, String label, Map<Integer, String> args) {
        sender.sendMessage(Language.get("command-usage-reload", label));
    }
}
