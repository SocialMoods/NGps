package ru.socialmoods.ngps;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.scheduler.TaskHandler;
import lombok.Getter;
import ru.socialmoods.ngps.command.GpsAdminCommand;
import ru.socialmoods.ngps.command.GpsCommand;
import ru.socialmoods.ngps.repository.MemorySessionRepository;
import ru.socialmoods.ngps.repository.SessionRepository;
import ru.socialmoods.ngps.service.GpsService;
import ru.socialmoods.ngps.service.GpsServiceImpl;
import ru.socialmoods.ngps.task.GpsTask;
import ru.socialmoods.ngps.utils.Language;

public class NGps extends PluginBase {

    @Getter
    private static NGps instance;

    @Getter
    private GpsService gpsService;
    private SessionRepository sessionRepository;
    private TaskHandler gpsTaskHandler;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        this.saveDefaultConfig();

        Settings.load(this);
        Language.init(this);

        this.sessionRepository = new MemorySessionRepository();
        this.gpsService = new GpsServiceImpl(this, this.sessionRepository);
        this.gpsTaskHandler = this.getServer().getScheduler().scheduleRepeatingTask(new GpsTask(this, this.gpsService), 1);

        this.getServer().getCommandMap().register("NGps", new GpsCommand(this.gpsService));
        this.getServer().getCommandMap().register("NGps", new GpsAdminCommand(this));
    }

    @Override
    public void onDisable() {
        if (this.gpsTaskHandler != null) {
            this.gpsTaskHandler.cancel();
        }
        if (this.gpsService != null) {
            this.gpsService.stopAll();
        }
        if (this.sessionRepository != null) {
            this.sessionRepository.close();
        }
    }
}
