package dev.lumen.client.module;

public enum Category {
    HUD("HUD"),
    GAMEPLAY("Gameplay"),
    VISUAL("Visual");

    private final String title;

    Category(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
