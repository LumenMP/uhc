package dev.lumenmp.uhc.whitelist;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class WhitelistServiceImpl implements WhitelistService {

    private final Map<UUID, WhitelistEntry> entries = new ConcurrentHashMap<>();

    @Override
    public Collection<WhitelistEntry> entries() {
        return List.copyOf(this.entries.values());
    }

    @Override
    public boolean whitelist(
            final UUID id, final String name, final @Nullable UUID executor, final WhitelistSource source) {
        return this.entries.putIfAbsent(id, new WhitelistEntry(id, name, executor, source, Instant.now())) == null;
    }

    @Override
    public boolean unwhitelist(final UUID id) {
        return this.entries.remove(id) != null;
    }

    @Override
    public boolean whitelisted(final UUID id) {
        return this.entries.containsKey(id);
    }

    @Override
    public void clear() {
        this.entries.clear();
    }
}
