package dev.lumenmp.uhc.whitelist.hostmc;

import org.jspecify.annotations.Nullable;

import java.util.List;

record HostMcGame(@Nullable List<HostMcPlayer> players) {

    HostMcGame {
        players = players == null ? List.of() : players;
    }
}
