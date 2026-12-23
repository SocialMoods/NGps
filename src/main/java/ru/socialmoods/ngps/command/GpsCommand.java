package ru.socialmoods.ngps.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.data.CommandParamType;
import cn.nukkit.command.data.CommandParameter;
import ru.socialmoods.ngps.service.GpsService;
import ru.socialmoods.ngps.utils.Language;

public class GpsCommand extends Command {

    private final GpsService service;

    public GpsCommand(GpsService service) {
        super("gps");
        this.service = service;

        this.setPermission("ngps.command");
        this.setDescription(Language.raw("command-description"));
        this.setPermissionMessage(Language.get("command-no-permission"));

        this.commandParameters.clear();
        this.commandParameters.put("default", new CommandParameter[0]);
        this.commandParameters.put("coordinates", new CommandParameter[]{
                CommandParameter.newType("x", false, CommandParamType.FLOAT),
                CommandParameter.newType("y", false, CommandParamType.FLOAT),
                CommandParameter.newType("z", false, CommandParamType.FLOAT)
        });
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Language.get("command-in-game"));
            return true;
        }
        if (!player.isOnline()) {
            return true;
        }

        if (args.length == 0) {
            this.stop(player, label);
        } else if (args.length == 3) {
            this.navigate(player, args);
        } else {
            player.sendMessage(Language.get("command-usage", label));
        }
        return true;
    }

    private void stop(Player player, String label) {
        switch (this.service.stop(player).reason()) {
            case STOPPED -> player.sendMessage(Language.get("generic-navigation-stopped"));
            case NO_ACTIVE_ROUTE -> player.sendMessage(Language.get("generic-no-active-route", label));
            case ERROR -> player.sendMessage(Language.get("generic-navigation-error"));
            default -> { }
        }
    }

    private void navigate(Player player, String[] args) {
        double x;
        double y;
        double z;
        try {
            x = this.parse(args[0]);
            y = this.parse(args[1]);
            z = this.parse(args[2]);
        } catch (NumberFormatException exception) {
            player.sendMessage(Language.get("command-invalid-coordinates"));
            return;
        }

        switch (this.service.navigate(player, x, y, z).reason()) {
            case STARTED -> player.sendMessage(Language.get("generic-navigation-started",
                    Math.round(x), Math.round(y), Math.round(z)));
            case ARRIVED -> player.sendMessage(Language.get("generic-target-reached"));
            case INVALID_COORDINATES -> player.sendMessage(Language.get("command-invalid-coordinates"));
            case ERROR -> player.sendMessage(Language.get("generic-navigation-error"));
            default -> { }
        }
    }

    private double parse(String value) {
        return Double.parseDouble(value.replace(',', '.'));
    }
}
