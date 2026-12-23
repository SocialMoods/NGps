package ru.socialmoods.ngps.command;

import cn.nukkit.Player;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.data.CommandParameter;
import lombok.Getter;
import ru.socialmoods.ngps.utils.Language;

import java.util.Map;

public abstract class BaseSubCommand {

    @Getter
    private final String name;
    private final String permission;

    protected BaseSubCommand(String name, String permission) {
        this.name = name;
        this.permission = permission;
    }

    public CommandParameter[] getParameters() {
        return new CommandParameter[0];
    }

    public void execute(CommandSender sender, String label, Map<Integer, String> args) {
        if (!sender.hasPermission(this.permission)) {
            sender.sendMessage(Language.get("command-no-permission"));
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Language.get("command-in-game"));
            return;
        }
        if (player.isOnline()) {
            this.execute(player, label, args);
        }
    }

    protected abstract void execute(Player player, String label, Map<Integer, String> args);
}
