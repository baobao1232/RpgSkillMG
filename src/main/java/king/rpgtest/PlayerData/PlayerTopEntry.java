package king.rpgtest.PlayerData;

import java.util.UUID;

public class PlayerTopEntry implements Comparable<PlayerTopEntry> {
    private final String name;
    private final int level;
    private final UUID uuid;
    private final String className;

    public PlayerTopEntry(String name, int level, UUID uuid, String className) {
        this.name = name;
        this.level = level;
        this.uuid = uuid;
        this.className = className;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getClassName() {
        return className;
    }

    @Override
    public int compareTo(PlayerTopEntry other) {
        return Integer.compare(other.level, this.level);
    }
}
