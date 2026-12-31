package io.github.xatalvix.happytail.common;

public enum Gender {
    MALE("М"),
    FEMALE("Ж"),
    UNKNOWN("Не указан");

    private final String displayName;

    Gender(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
