package dev.lumenmp.uhc.option;

import net.kyori.adventure.key.Key;

final class OptionImpl<T> implements Option<T> {

    private final Key key;

    private volatile T value;

    OptionImpl(final Key key, final T defaultValue) {
        this.key = key;
        this.value = defaultValue;
    }

    @Override
    public Key key() {
        return this.key;
    }

    @Override
    public T value() {
        return this.value;
    }

    @Override
    public void value(final T value) {
        this.value = value;
    }
}
