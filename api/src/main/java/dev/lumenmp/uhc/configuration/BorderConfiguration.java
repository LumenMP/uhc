package dev.lumenmp.uhc.configuration;

import dev.lumenmp.uhc.option.Option;

import static dev.lumenmp.uhc.option.Option.option;
import static dev.lumenmp.uhc.option.Option.rangedOption;
import static net.kyori.adventure.key.Key.key;

public final class BorderConfiguration {

    public static final Option<Integer> INITIAL_SIZE_OPTION =
            rangedOption(key("uhc", "initial_size"), 300, 1500, 1250);
    public static final Option<Integer> FINAL_SIZE_OPTION = rangedOption(key("uhc", "final_size"), 100, 500, 300);
    public static final Option<Double> SHRINK_SPEED_OPTION = option(key("uhc", "shrink_speed"), 1.0);

    private BorderConfiguration() {}
}
