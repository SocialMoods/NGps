package ru.socialmoods.ngps.repository;

import cn.nukkit.Player;
import ru.socialmoods.ngps.utils.Session;

import java.util.Map;
import java.util.Optional;

public interface SessionRepository {

    Optional<Session> replace(Player player, Session session);

    Optional<Session> remove(Player player);

    Map<Player, Session> loadAll();

    void close();
}
