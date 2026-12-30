package dev.lumenmp.uhc.util;

import java.time.Duration;

public final class TimeFormat {

    private TimeFormat() {}

    public static String format(final Duration duration) {
        final long hours = duration.toHours();
        final int minutes = duration.toMinutesPart();
        final int seconds = duration.toSecondsPart();
        return hours > 0
                ? "%02d:%02d:%02d".formatted(hours, minutes, seconds)
                : "%02d:%02d".formatted(minutes, seconds);
    }
}
