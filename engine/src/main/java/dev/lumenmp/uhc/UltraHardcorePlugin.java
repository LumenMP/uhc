package dev.lumenmp.uhc;

import dev.lumenmp.game.GameEngine;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.event.EventService;
import dev.lumenmp.uhc.command.HostCommand;
import dev.lumenmp.uhc.command.TeamCommand;
import dev.lumenmp.uhc.command.WhitelistCommand;
import dev.lumenmp.uhc.command.annotation.RequireHost;
import dev.lumenmp.uhc.item.ConfigurationItem;
import dev.lumenmp.uhc.listener.AccessListener;
import dev.lumenmp.uhc.scenario.ScenarioServiceImpl;
import dev.lumenmp.uhc.scenario.defaults.CobblestoneOnlyScenario;
import dev.lumenmp.uhc.scenario.defaults.CutCleanScenario;
import dev.lumenmp.uhc.scenario.defaults.HasteyBoysScenario;
import dev.lumenmp.uhc.scenario.defaults.HorselessScenario;
import dev.lumenmp.uhc.scenario.defaults.InstantInventoryScenario;
import dev.lumenmp.uhc.scenario.defaults.NoFallScenario;
import dev.lumenmp.uhc.scenario.defaults.SafeMinersScenario;
import dev.lumenmp.uhc.scenario.defaults.TimberScenario;
import dev.lumenmp.uhc.scenario.defaults.TimeBombScenario;
import dev.lumenmp.uhc.scenario.defaults.VeinMinerScenario;
import dev.lumenmp.uhc.whitelist.WhitelistServiceImpl;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class UltraHardcorePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        final GameEngine gameEngine = GameEngine.gameEngine();
        final LumenEngine paperEngine = gameEngine.paperEngine();
        final EventService eventService = paperEngine.eventService(this);
        final var scenarioService = new ScenarioServiceImpl(eventService);
        scenarioService.registerScenario(new CobblestoneOnlyScenario());
        scenarioService.registerScenario(new CutCleanScenario());
        scenarioService.registerScenario(new HasteyBoysScenario());
        scenarioService.registerScenario(new HorselessScenario());
        scenarioService.registerScenario(new InstantInventoryScenario());
        scenarioService.registerScenario(new NoFallScenario());
        scenarioService.registerScenario(new SafeMinersScenario());
        scenarioService.registerScenario(new TimberScenario(this));
        scenarioService.registerScenario(new TimeBombScenario(this));
        scenarioService.registerScenario(new VeinMinerScenario(this));
        final var ultraHardcore = new UltraHardcoreImpl(
                eventService,
                paperEngine
                        .lampBuilder(this)
                        .permissionForAnnotation(
                                RequireHost.class,
                                _ -> actor -> !actor.isPlayer()
                                        || gameEngine.hostService().hasHostAccess(actor.uniqueId()))
                        .build(),
                gameEngine,
                scenarioService,
                new WhitelistServiceImpl());
        this.getServer()
                .getServicesManager()
                .register(UltraHardcore.class, ultraHardcore, this, ServicePriority.Normal);

        final var game = new UltraHardcoreGame(this, ultraHardcore, scenarioService);
        paperEngine.itemService().registerItem(new ConfigurationItem(game));
        gameEngine.gameService().game(game);
        ultraHardcore.eventService().registerListener(new AccessListener(game, ultraHardcore.whitelistService()));
        ultraHardcore
                .lamp()
                .register(
                        new HostCommand(game),
                        new TeamCommand(game),
                        new WhitelistCommand(game, ultraHardcore.whitelistService()));
    }
}
