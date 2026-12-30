package dev.lumenmp.uhc.player;

import java.time.Duration;
import java.time.Instant;

public record DisconnectionAllowance(Duration timeLeft, Instant disconnectedAt) {

    public Duration timeLeftAt(final Instant instant) {
        final Duration remaining = this.timeLeft.minus(Duration.between(this.disconnectedAt, instant));
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }
}
