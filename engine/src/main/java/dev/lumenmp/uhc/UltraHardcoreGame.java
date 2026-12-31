package dev.lumenmp.uhc;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.game.type.GameType;
import dev.lumenmp.game.world.WorldProvider;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.uhc.phase.PlayingPhase;
import dev.lumenmp.uhc.phase.StartingPhase;
import dev.lumenmp.uhc.phase.WaitingPhase;
import dev.lumenmp.uhc.scenario.ScenarioServiceImpl;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static dev.lumenmp.uhc.configuration.BorderConfiguration.INITIAL_SIZE_OPTION;

public final class UltraHardcoreGame implements GameType {

    private static final int SCATTER_HEIGHT = 200;
    private static final int SCATTER_BORDER_MARGIN = 50;

    private final Plugin plugin;
    private final UltraHardcore ultraHardcore;
    private final ScenarioServiceImpl scenarioService;
    private final Map<UUID, String> playerNames = new HashMap<>();

    public UltraHardcoreGame(
            final Plugin plugin, final UltraHardcore ultraHardcore, final ScenarioServiceImpl scenarioService) {
        this.plugin = plugin;
        this.ultraHardcore = ultraHardcore;
        this.scenarioService = scenarioService;
    }

    @Override
    public String id() {
        return "uhc";
    }

    @Override
    public TranslationKey name() {
        return UltraHardcoreTranslationKeys.BASE_KEY.append("name");
    }

    @Override
    public Collection<String> developers() {
        return List.of("kurai");
    }

    @Override
    public WorldProvider worldProvider() {
        return this::world;
    }

    @Override
    public Phase initialPhase() {
        return new WaitingPhase(this);
    }

    public Plugin plugin() {
        return this.plugin;
    }

    public UltraHardcore ultraHardcore() {
        return this.ultraHardcore;
    }

    public ScenarioServiceImpl scenarioService() {
        return this.scenarioService;
    }

    public LumenEngine paperEngine() {
        return this.ultraHardcore.gameEngine().paperEngine();
    }

    public boolean hasHostAccess(final UUID playerId) {
        return this.ultraHardcore.gameEngine().hostService().hasHostAccess(playerId);
    }

    public Location lobbyLocation() {
        return this.world().getSpawnLocation();
    }

    public Collection<World> gameWorlds(final Match match) {
        return this.plugin.getServer().getWorlds().stream()
                .filter(world -> world.equals(match.world()) || world.getEnvironment() == World.Environment.NETHER)
                .toList();
    }

    public Location randomScatterLocation(final Match match) {
        return this.scatterLocation(match, ThreadLocalRandom.current().nextDouble(2 * Math.PI));
    }

    public Location scatterLocation(final Match match, final double angle) {
        final double borderRadius = match.phase() instanceof PlayingPhase
                ? match.world().getWorldBorder().getSize() / 2
                : INITIAL_SIZE_OPTION.value();
        final double radius = Math.max(0, borderRadius - SCATTER_BORDER_MARGIN);
        return new Location(match.world(), radius * Math.cos(angle), SCATTER_HEIGHT, radius * Math.sin(angle));
    }

    public String playerName(final UUID id) {
        return this.playerNames.computeIfAbsent(id, this::findPlayerName);
    }

    private String findPlayerName(final UUID id) {
        final Player player = this.plugin.getServer().getPlayer(id);
        if (player != null) {
            return player.getName();
        }

        return this.paperEngine()
                .client()
                .profileService()
                .findProfileById(id)
                .map(Profile::name)
                .orElseGet(id::toString);
    }

    public Match match() {
        return this.ultraHardcore.gameEngine().gameService().match();
    }

    public boolean startCountdown(final Match match) {
        if (!(match.phase() instanceof WaitingPhase)) {
            return false;
        }

        match.phase(new StartingPhase(this));
        return true;
    }

    public boolean cancelCountdown(final Match match) {
        if (!(match.phase() instanceof StartingPhase)) {
            return false;
        }

        match.phase(new WaitingPhase(this));
        return true;
    }

    private World world() {
        return this.plugin.getServer().getWorlds().getFirst();
    }
}
