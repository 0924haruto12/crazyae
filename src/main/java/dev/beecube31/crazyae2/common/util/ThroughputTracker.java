package dev.beecube31.crazyae2.common.util;

import appeng.api.storage.data.IAEItemStack;
import appeng.util.IWideReadableNumberConverter;
import appeng.util.ReadableNumberConverter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;

import java.util.Locale;

/**
 * Tracks the change rate of a displayed stack and formats it for the throughput
 * monitors. Rates are stored per second and converted to the selected unit for
 * display.
 */
public final class ThroughputTracker {
    private static final IWideReadableNumberConverter NUMBER_CONVERTER = ReadableNumberConverter.INSTANCE;

    public enum Unit {
        TICK("t", 1.0 / 20.0),
        SECOND("s", 1.0),
        MINUTE("m", 60.0),
        HOUR("h", 3600.0);

        private final String suffix;
        private final double multiplier;

        Unit(String suffix, double multiplier) {
            this.suffix = suffix;
            this.multiplier = multiplier;
        }

        public String getSuffix() {
            return this.suffix;
        }

        public String getTranslationKey() {
            return "message.crazyae.throughput_unit." + this.name().toLowerCase(Locale.ROOT);
        }
    }

    private static final double ALPHA = 0.5;

    private long lastAmount = -1;
    private double emaRatePerSec;
    private double lastSyncedRate;
    private Unit unit = Unit.SECOND;

    public void reset() {
        this.lastAmount = -1;
        this.emaRatePerSec = 0;
        this.lastSyncedRate = 0;
    }

    public boolean sample(long amount, int ticksSinceLast) {
        if (this.lastAmount == -1) {
            this.lastAmount = amount;
            return false;
        }

        long delta = amount - this.lastAmount;
        this.lastAmount = amount;

        double seconds = ticksSinceLast / 20.0;
        double sample = delta / (seconds > 0 ? seconds : 1.0);
        this.emaRatePerSec = ALPHA * sample + (1.0 - ALPHA) * this.emaRatePerSec;

        if (Math.abs(this.emaRatePerSec - this.lastSyncedRate) > 0.5) {
            this.lastSyncedRate = this.emaRatePerSec;
            return true;
        }
        return false;
    }

    public Unit cycleUnit() {
        this.unit = Unit.values()[(this.unit.ordinal() + 1) % Unit.values().length];
        return this.unit;
    }

    public Unit getUnit() {
        return this.unit;
    }

    public void write(PacketBuffer data) {
        data.writeDouble(this.emaRatePerSec);
        data.writeByte(this.unit.ordinal());
    }

    public boolean read(PacketBuffer data) {
        double newRate = data.readDouble();
        Unit newUnit = Unit.values()[Math.floorMod(data.readByte(), Unit.values().length)];
        boolean changed = newRate != this.emaRatePerSec || newUnit != this.unit;
        this.emaRatePerSec = newRate;
        this.unit = newUnit;
        return changed;
    }

    public void save(CompoundNBT data) {
        data.putByte("throughputUnit", (byte) this.unit.ordinal());
    }

    public void load(CompoundNBT data) {
        this.unit = Unit.values()[Math.floorMod(data.getByte("throughputUnit"), Unit.values().length)];
    }

    private long roundedRate() {
        return Math.round(this.emaRatePerSec * this.unit.multiplier);
    }

    public String formatRate() {
        long rate = this.roundedRate();
        String value;
        if (Math.abs(rate) >= 1000000) {
            value = String.format(Locale.ROOT, "%.1fM", rate / 1000000.0);
        } else if (Math.abs(rate) >= 1000) {
            value = String.format(Locale.ROOT, "%.1fK", rate / 1000.0);
        } else {
            value = String.valueOf(rate);
        }

        if (rate > 0) {
            value = "+" + value;
        }

        return value + "/" + this.unit.getSuffix();
    }

    public int rateColor() {
        long rate = this.roundedRate();
        if (rate > 0) {
            return 0x22DD22;
        }
        if (rate < 0) {
            return 0xDD2222;
        }
        return 0x555555;
    }

    public static String formatAmount(IAEItemStack stack) {
        return NUMBER_CONVERTER.toWideReadableForm(stack.getStackSize());
    }
}
