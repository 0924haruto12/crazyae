package dev.beecube31.crazyae2.common.enums;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * The custom upgrade types CrazyAE adds on top of AE2's {@code Upgrades} enum.
 * Each type describes its own tooltip lines so the cards can be advertised on
 * CrazyAE machines without depending on AE2's built-in upgrade registry.
 */
public enum CrazyUpgradeType {
    IMPROVED_SPEED("item.crazyae.improved_speed_card", 4, "item.crazyae.improved_speed_card.desc"),
    ADVANCED_SPEED("item.crazyae.advanced_speed_card", 4, "item.crazyae.advanced_speed_card.desc"),
    STACKS("item.crazyae.stacks_card", 4, "item.crazyae.stacks_card.desc");

    private final String translationKey;
    private final int maxInstalled;
    private final String descriptionKey;

    CrazyUpgradeType(String translationKey, int maxInstalled, String descriptionKey) {
        this.translationKey = translationKey;
        this.maxInstalled = maxInstalled;
        this.descriptionKey = descriptionKey;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public int getMaxInstalled() {
        return this.maxInstalled;
    }

    public ITextComponent getDisplayName() {
        return new TranslationTextComponent(this.translationKey);
    }

    public ITextComponent getDescription() {
        return new TranslationTextComponent(this.descriptionKey);
    }
}
