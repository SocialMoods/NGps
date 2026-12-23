package ru.socialmoods.ngps.task;

import cn.nukkit.scheduler.PluginTask;
import ru.socialmoods.ngps.NGps;
import ru.socialmoods.ngps.service.GpsService;

public class GpsTask extends PluginTask<NGps> {

    private final GpsService service;

    public GpsTask(NGps plugin, GpsService service) {
        super(plugin);
        this.service = service;
    }

    @Override
    public void onRun(int currentTick) {
        this.service.tick();
    }
}
