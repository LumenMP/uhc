package dev.lumenmp.uhc.option;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Keyed;

public sealed interface Option<T> extends Keyed permits OptionImpl, RangedOption {

    static <T> Option<T> option(final Key key, final T defaultValue) {
        return new OptionImpl<>(key, defaultValue);
    }

    static Option<Integer> rangedOption(final Key key, final int min, final int max, final int defaultValue) {
        return new RangedOption(key, min, max, defaultValue);
    }

    T value();

    void value(final T value);
}
