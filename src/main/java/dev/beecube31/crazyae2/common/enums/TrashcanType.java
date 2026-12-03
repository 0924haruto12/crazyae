package dev.beecube31.crazyae2.common.enums;

public enum TrashcanType {
    ITEMS("gui.crazyae.trashcan_items"),
    FLUIDS("gui.crazyae.trashcan_fluids"),
    ENERGY("gui.crazyae.trashcan_energy");

    private final String translationKey;

    TrashcanType(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }
}
