package dev.lumenmp.uhc.configuration;

import dev.lumenmp.uhc.option.Option;

import static dev.lumenmp.uhc.option.Option.option;
import static net.kyori.adventure.key.Key.key;

public final class AccessConfiguration {

    public static final Option<Boolean> WHITELIST_OPTION = option(key("uhc", "whitelist"), true);

    private AccessConfiguration() {}
}
