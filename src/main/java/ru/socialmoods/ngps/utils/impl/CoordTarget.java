package ru.socialmoods.ngps.utils.impl;

import cn.nukkit.level.Position;
import ru.socialmoods.ngps.utils.GpsTarget;
import ru.socialmoods.ngps.utils.Language;

public class CoordTarget implements GpsTarget {
    private final Position position;

    public CoordTarget(Position position) {
        this.position = position;
    }

    @Override
    public Position getPosition() {
        return this.position;
    }

    @Override
    public String getLabel() {
        return Language.raw("generic-coordinate-label",
                Math.round(this.position.x), Math.round(this.position.y), Math.round(this.position.z));
    }

    @Override
    public boolean isValid() {
        return true;
    }
}
