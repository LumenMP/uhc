package dev.lumenmp.uhc.option;

import net.kyori.adventure.key.Key;

final class RangedOption implements Option<Integer> {

    private final Key key;
    private final int min;
    private final int max;

    private int value;

    RangedOption(final Key key, final int min, final int max, final int defaultValue) {
        this.key = key;
        this.min = min;
        this.max = max;
        this.value(defaultValue);
    }

    @Override
    public Key key() {
        return this.key;
    }

    @Override
    public Integer value() {
        return this.value;
    }

    @Override
    public void value(final Integer value) {
        this.value = Math.clamp(value, this.min, this.max);
    }
}
