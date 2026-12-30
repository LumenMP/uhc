package dev.lumenmp.uhc;

import dev.lumenmp.game.GameEngine;
import dev.lumenmp.paper.event.EventService;
import dev.lumenmp.uhc.scenario.ScenarioService;
import dev.lumenmp.uhc.whitelist.WhitelistService;
import org.bukkit.Bukkit;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public interface UltraHardcore {

    static UltraHardcore ultraHardcore() {
        final UltraHardcore engine = Bukkit.getServicesManager().load(UltraHardcore.class);
        if (engine == null) {
            throw new IllegalStateException("UHC-Engine is not enabled");
        }

        return engine;
    }

    EventService eventService();

    Lamp<BukkitCommandActor> lamp();

    GameEngine gameEngine();

    ScenarioService scenarioService();

    WhitelistService whitelistService();
}
