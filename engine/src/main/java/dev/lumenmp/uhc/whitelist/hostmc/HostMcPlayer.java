package dev.lumenmp.uhc.whitelist.hostmc;

import com.google.gson.annotations.SerializedName;
import org.jspecify.annotations.Nullable;

import java.util.UUID;
import java.util.regex.Pattern;

record HostMcPlayer(
        @SerializedName("username") String name,
        @SerializedName("uuid") @Nullable String undashedId,
        boolean moderator) {

    private static final Pattern UNDASHED_ID = Pattern.compile("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})");

    @Nullable UUID id() {
        if (this.undashedId == null) {
            return null;
        }
        try {
            return UUID.fromString(UNDASHED_ID.matcher(this.undashedId).replaceFirst("$1-$2-$3-$4-$5"));
        } catch (final IllegalArgumentException exception) {
            return null;
        }
    }
}
