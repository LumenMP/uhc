package dev.lumenmp.uhc.player;

public record KillCount(int kills) {

    public static final KillCount ZERO = new KillCount(0);

    public KillCount increment() {
        return new KillCount(this.kills + 1);
    }
}
