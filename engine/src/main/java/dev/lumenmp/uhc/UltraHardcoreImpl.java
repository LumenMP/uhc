package dev.lumenmp.uhc;

import dev.lumenmp.game.GameEngine;
import dev.lumenmp.paper.event.EventService;
import dev.lumenmp.uhc.scenario.ScenarioService;
import dev.lumenmp.uhc.whitelist.WhitelistService;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public record UltraHardcoreImpl(
        EventService eventService,
        Lamp<BukkitCommandActor> lamp,
        GameEngine gameEngine,
        ScenarioService scenarioService,
        WhitelistService whitelistService)
        implements UltraHardcore {}
