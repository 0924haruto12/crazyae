package dev.beecube31.crazyae2.common.parts;

import appeng.api.config.Upgrades;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;

/**
 * Transfer budget calculation shared by the improved import/export buses.
 *
 * <p>AE2's buses move at most 96 items per operation. The improved buses start
 * at 256, double per AE2 speed card and additionally scale with CrazyAE's
 * stacks/speed cards.</p>
 */
public final class CrazyBusSpeed {
    private CrazyBusSpeed() {
    }

    public static int operations(CrazyUpgradeInventory upgrades) {
        int ops = 256 << Math.min(upgrades.getInstalledUpgrades(Upgrades.SPEED), 4);

        switch (upgrades.getInstalledCustom(CrazyUpgradeType.STACKS)) {
            case 1:
                ops += 8 * 96;
                break;
            case 2:
                ops += 8 * 192;
                break;
            case 3:
                ops += 8 * 384;
                break;
            case 4:
                ops += 8 * 512;
                break;
            default:
                break;
        }

        if (upgrades.getInstalledCustom(CrazyUpgradeType.IMPROVED_SPEED) > 0) {
            ops += 512;
        }

        if (upgrades.getInstalledCustom(CrazyUpgradeType.ADVANCED_SPEED) > 0) {
            ops += 4096;
        }

        return ops;
    }
}
