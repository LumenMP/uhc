package dev.lumenmp.uhc.configuration;

import dev.lumenmp.uhc.option.Option;

import static dev.lumenmp.uhc.option.Option.rangedOption;
import static net.kyori.adventure.key.Key.key;

public final class TimerConfiguration {

    public static final Option<Integer> INVINCIBILITY_OPTION = rangedOption(key("uhc", "invincibility"), 30, 120, 60);
    public static final Option<Integer> PVP_OPTION = rangedOption(key("uhc", "pvp"), 15 * 60, 60 * 60, 20 * 60);
    public static final Option<Integer> BORDER_OPTION =
            rangedOption(key("uhc", "border"), 60 * 60, 2 * 60 * 60, 90 * 60);

    private TimerConfiguration() {}
}
