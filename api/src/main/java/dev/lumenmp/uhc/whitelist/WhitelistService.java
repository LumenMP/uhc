package dev.lumenmp.uhc.whitelist;

import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public interface WhitelistService {

    Collection<WhitelistEntry> entries();

    boolean whitelist(
            final UUID id, final String name, final @Nullable UUID executor, final WhitelistSource source);

    boolean unwhitelist(final UUID id);

    boolean whitelisted(final UUID id);

    void clear();
}
