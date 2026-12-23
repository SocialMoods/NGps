package ru.socialmoods.ngps.command;

import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.data.CommandParameter;
import ru.socialmoods.ngps.utils.Language;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public abstract class BaseCommand extends Command {

    private final Map<String, BaseSubCommand> subcommands = new LinkedHashMap<>();

    protected BaseCommand(String name, String descriptionKey) {
        super(name, Language.raw(descriptionKey));
        this.setPermissionMessage(Language.get("command-no-permission"));
        this.commandParameters.clear();
    }

    protected void registerSubCommand(BaseSubCommand command) {
        String name = command.getName();
        this.subcommands.put(name, command);

        CommandParameter[] arguments = command.getParameters();
        CommandParameter[] parameters = new CommandParameter[arguments.length + 1];
        parameters[0] = CommandParameter.newEnum(name, false, new String[]{name});
        System.arraycopy(arguments, 0, parameters, 1, arguments.length);
        this.commandParameters.put(name, parameters);
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        BaseSubCommand command = args.length == 0 ? null
                : this.subcommands.get(args[0].toLowerCase(Locale.ROOT));
        int offset = command == null ? 0 : 1;
        Map<Integer, String> arguments = new LinkedHashMap<>();
        for (int i = offset; i < args.length; i++) {
            arguments.put(i - offset, args[i]);
        }
        if (command == null) {
            this.executeDefault(sender, label, arguments);
        } else {
            command.execute(sender, label, arguments);
        }
        return true;
    }

    protected abstract void executeDefault(CommandSender sender, String label, Map<Integer, String> args);
}
