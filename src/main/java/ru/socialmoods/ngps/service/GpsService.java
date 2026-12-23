package ru.socialmoods.ngps.service;

import cn.nukkit.Player;
import ru.socialmoods.ngps.NGps;
import ru.socialmoods.ngps.utils.result.Result;

public interface GpsService {

    static GpsService getInstance() {
        return NGps.getInstance().getGpsService();
    }

    Result<GpsState> navigate(Player player, double x, double y, double z);

    Result<GpsState> stop(Player player);

    void tick();

    void stopAll();
}
