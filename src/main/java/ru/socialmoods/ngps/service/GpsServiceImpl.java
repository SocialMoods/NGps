package ru.socialmoods.ngps.service;

import cn.nukkit.Player;
import cn.nukkit.level.Position;
import cn.nukkit.math.Vector3f;
import ru.socialmoods.ngps.NGps;
import ru.socialmoods.ngps.repository.SessionRepository;
import ru.socialmoods.ngps.utils.CameraLabel;
import ru.socialmoods.ngps.utils.Language;
import ru.socialmoods.ngps.utils.Session;
import ru.socialmoods.ngps.utils.impl.CoordTarget;
import ru.socialmoods.ngps.utils.result.Result;

public class GpsServiceImpl implements GpsService {

    private static final double stopDistance = 10.0;

    private final NGps plugin;
    private final SessionRepository repository;

    public GpsServiceImpl(NGps plugin, SessionRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
    }

    @Override
    public Result<GpsState> navigate(Player player, double x, double y, double z) {
        if (!player.isOnline() || player.getLevel() == null) {
            return Result.failure(GpsState.PLAYER_OFFLINE);
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return Result.failure(GpsState.INVALID_COORDINATES);
        }
        try {
            if (Math.hypot(x - player.x, z - player.z) <= stopDistance) {
                this.removeRoute(player);
                return Result.success(GpsState.ARRIVED);
            }
            Position position = new Position(x, y, z, player.getLevel());
            Session session = new Session(new CameraLabel(player), new CoordTarget(position));
            this.repository.replace(player, session).ifPresent(previous -> this.hide(player, previous));
            this.updateRoute(player, session);
            return Result.success(GpsState.STARTED);
        } catch (RuntimeException error) {
            this.plugin.getLogger().error("Failed to start GPS route", error);
            return Result.failure(GpsState.ERROR);
        }
    }

    @Override
    public Result<GpsState> stop(Player player) {
        if (!player.isOnline()) {
            return Result.failure(GpsState.PLAYER_OFFLINE);
        }
        try {
            return this.removeRoute(player) ? Result.success(GpsState.STOPPED) : Result.failure(GpsState.NO_ACTIVE_ROUTE);
        } catch (RuntimeException error) {
            this.plugin.getLogger().error("Failed to stop GPS route", error);
            return Result.failure(GpsState.ERROR);
        }
    }

    private boolean removeRoute(Player player) {
        var route = this.repository.remove(player);
        route.ifPresent(session -> this.hide(player, session));
        return route.isPresent();
    }

    private void hide(Player player, Session session) {
        if (player.isOnline()) {
            session.getLabel().hide();
        }
    }

    @Override
    public void stopAll() {
        for (Player player : this.repository.loadAll().keySet()) {
            try {
                this.removeRoute(player);
            } catch (RuntimeException error) {
                this.plugin.getLogger().error("Failed to stop GPS route during shutdown", error);
            }
        }
    }

    @Override
    public void tick() {
        this.repository.loadAll().forEach((player, session) -> {
            try {
                this.updateRoute(player, session);
            } catch (RuntimeException error) {
                this.plugin.getLogger().error("Failed to update GPS route", error);
            }
        });
    }

    private void updateRoute(Player player, Session session) {
        if (!player.isOnline()) {
            this.removeRoute(player);
            return;
        }
        Position target = session.getTarget().getPosition();
        if (!session.getTarget().isValid() || target == null || target.getLevel() != player.getLevel()) {
            this.removeRoute(player);
            return;
        }

        double dx = target.x - player.x;
        double dz = target.z - player.z;
        double distance = Math.hypot(dx, dz);

        if (distance <= stopDistance) {
            if (this.removeRoute(player) && player.isOnline()) {
                player.sendMessage(Language.get("generic-target-reached"));
            }
            return;
        }

        double angle = Math.atan2(dz, dx);
        Vector3f desiredOffset = new Vector3f(
                (float) (Math.cos(angle) * 3.8),
                0.2f,
                (float) (Math.sin(angle) * 3.8));
        Vector3f currentOffset = session.getOffset();
        Vector3f offset = this.smoothOffset(currentOffset, desiredOffset);
        String text = Language.raw("generic-navigation-label", session.getTarget().getLabel(), Math.round(distance));

        if (offset == currentOffset && text.equals(session.getLastText())) {
            return;
        }
        if (session.getLabel().isShown()) {
            session.getLabel().update(text, offset);
        } else {
            session.getLabel().show(text, offset);
        }
        session.setOffset(offset);
        session.setLastText(text);
    }

    private Vector3f smoothOffset(Vector3f current, Vector3f desired) {
        if (current == null) {
            return desired;
        }
        float deltaX = (desired.x - current.x) * 0.15f;
        float deltaZ = (desired.z - current.z) * 0.15f;
        if (Math.hypot(deltaX, deltaZ) < 0.01) {
            return current;
        }
        return new Vector3f(current.x + deltaX, desired.y, current.z + deltaZ);
    }
}
