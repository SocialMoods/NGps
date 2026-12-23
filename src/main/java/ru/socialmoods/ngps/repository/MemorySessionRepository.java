package ru.socialmoods.ngps.repository;

import cn.nukkit.Player;
import ru.socialmoods.ngps.utils.Session;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class MemorySessionRepository implements SessionRepository {

    private final Map<Player, Session> sessions = new HashMap<>();

    @Override
    public Optional<Session> replace(Player player, Session session) {
        return Optional.ofNullable(this.sessions.put(player, session));
    }

    @Override
    public Optional<Session> remove(Player player) {
        return Optional.ofNullable(this.sessions.remove(player));
    }

    @Override
    public Map<Player, Session> loadAll() {
        return Map.copyOf(this.sessions);
    }

    @Override
    public void close() {
        this.sessions.clear();
    }
}
