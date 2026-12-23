package ru.socialmoods.ngps.utils;

import cn.nukkit.math.Vector3f;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Session {
    private CameraLabel label;
    private GpsTarget target;
    private String lastText = "";
    private Vector3f offset;

    public Session(CameraLabel label, GpsTarget target) {
        this.label = label;
        this.target = target;
    }
}
