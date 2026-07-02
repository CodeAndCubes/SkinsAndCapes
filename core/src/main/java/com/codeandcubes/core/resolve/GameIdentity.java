package com.codeandcubes.core.resolve;

import java.util.Objects;
import java.util.UUID;

public final class GameIdentity {

    private final String nickname;
    private final UUID uuid;

    public GameIdentity(String nickname, UUID uuid) {
        this.nickname = nickname;
        this.uuid = uuid;
    }

    public static GameIdentity of(String nickname) {
        return new GameIdentity(nickname, null);
    }

    public String nickname() {
        return nickname;
    }

    public UUID uuid() {
        return uuid;
    }

    public boolean hasUuid() {
        return uuid != null;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GameIdentity)) {
            return false;
        }
        GameIdentity that = (GameIdentity) other;
        return Objects.equals(nickname, that.nickname) && Objects.equals(uuid, that.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nickname, uuid);
    }

    @Override
    public String toString() {
        return "GameIdentity{" + nickname + ", " + uuid + "}";
    }
}
