package dev.lumenmp.uhc.configuration;

import dev.lumenmp.uhc.option.Option;

import static dev.lumenmp.uhc.option.Option.option;
import static dev.lumenmp.uhc.option.Option.rangedOption;
import static net.kyori.adventure.key.Key.key;

public final class DisconnectionConfiguration {

    public static final Option<Integer> TIME_OPTION =
            rangedOption(key("uhc", "disconnection_time"), 5 * 60, 20 * 60, 15 * 60);
    public static final Option<DisconnectionStrategy> STRATEGY_OPTION =
            option(key("uhc", "disconnection_strategy"), DisconnectionStrategy.CUMULATIVE);

    private DisconnectionConfiguration() {}
}
