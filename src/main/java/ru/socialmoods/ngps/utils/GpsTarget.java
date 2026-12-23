package ru.socialmoods.ngps.utils;

import cn.nukkit.level.Position;

public interface GpsTarget {
    Position getPosition();

    String getLabel();

    boolean isValid();
}