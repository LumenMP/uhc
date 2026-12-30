package dev.lumenmp.uhc.whitelist;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

public record WhitelistEntry(
        UUID id, String name, @Nullable UUID executor, WhitelistSource source, Instant whitelistedAt) {}
