package dev.beecube31.crazyae2.core.config;

import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Client-only settings for the CrazyAE colorizer. Kept in a normal Forge
 * client config spec so the values persist between sessions.
 */
public final class CrazyAEClientConfig {
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        final Pair<Client, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = pair.getLeft();
        CLIENT_SPEC = pair.getRight();
    }

    private CrazyAEClientConfig() {
    }

    public static final class Client {
        public final ForgeConfigSpec.IntValue colorizerColorRed;
        public final ForgeConfigSpec.IntValue colorizerColorGreen;
        public final ForgeConfigSpec.IntValue colorizerColorBlue;

        public final ForgeConfigSpec.IntValue colorizerTextColorRed;
        public final ForgeConfigSpec.IntValue colorizerTextColorGreen;
        public final ForgeConfigSpec.IntValue colorizerTextColorBlue;

        public final ForgeConfigSpec.BooleanValue isColorizingEnabled;

        private Client(ForgeConfigSpec.Builder builder) {
            builder.comment("CrazyAE colorizer options").push("colorizing");

            this.colorizerColorRed = builder.defineInRange("colorizerColorRed", 255, 0, 255);
            this.colorizerColorGreen = builder.defineInRange("colorizerColorGreen", 255, 0, 255);
            this.colorizerColorBlue = builder.defineInRange("colorizerColorBlue", 255, 0, 255);

            this.colorizerTextColorRed = builder.defineInRange("colorizerTextColorRed", 0, 0, 255);
            this.colorizerTextColorGreen = builder.defineInRange("colorizerTextColorGreen", 0, 0, 255);
            this.colorizerTextColorBlue = builder.defineInRange("colorizerTextColorBlue", 0, 0, 255);

            this.isColorizingEnabled = builder.define("isColorizingEnabled", true);

            builder.pop();
        }

        public int getGuiColor() {
            return (this.colorizerColorRed.get() << 16)
                    | (this.colorizerColorGreen.get() << 8)
                    | this.colorizerColorBlue.get();
        }

        public void setGuiColorizerColors(int red, int green, int blue) {
            this.colorizerColorRed.set(red);
            this.colorizerColorGreen.set(green);
            this.colorizerColorBlue.set(blue);
            this.refreshOpenScreen();
        }

        public void setTextColorizerColors(int red, int green, int blue) {
            this.colorizerTextColorRed.set(red);
            this.colorizerTextColorGreen.set(green);
            this.colorizerTextColorBlue.set(blue);
            this.refreshOpenScreen();
        }

        public boolean isColorizingEnabled() {
            return this.isColorizingEnabled.get();
        }

        private void refreshOpenScreen() {
            if (Minecraft.getInstance().screen instanceof CrazyAEBaseScreen<?>) {
                ((CrazyAEBaseScreen<?>) Minecraft.getInstance().screen).updateColorizingSettings();
            }
        }
    }
}
