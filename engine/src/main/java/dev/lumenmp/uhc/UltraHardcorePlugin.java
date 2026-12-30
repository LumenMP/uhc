package dev.lumenmp.uhc;

import dev.lumenmp.game.GameEngine;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.uhc.command.HostCommand;
import dev.lumenmp.uhc.command.TeamCommand;
import dev.lumenmp.uhc.command.WhitelistCommand;
import dev.lumenmp.uhc.item.ConfigurationItem;
import dev.lumenmp.uhc.listener.AccessListener;
import dev.lumenmp.uhc.whitelist.WhitelistServiceImpl;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class UltraHardcorePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        final GameEngine gameEngine = GameEngine.gameEngine();
        final LumenEngine paperEngine = gameEngine.paperEngine();
        final var ultraHardcore = new UltraHardcoreImpl(
                paperEngine.eventService(this),
                paperEngine.lampBuilder(this).build(),
                gameEngine,
                new WhitelistServiceImpl());
        this.getServer()
                .getServicesManager()
                .register(UltraHardcore.class, ultraHardcore, this, ServicePriority.Normal);

        final var game = new UltraHardcoreGame(this, ultraHardcore);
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
