package dev.beecube31.crazyae2.common.enums.crafting;

/**
 * All CrazyAE crafting storage / co-processing unit variants.
 *
 * <p>AE2 8.4.7's {@code AbstractCraftingUnitBlock.CraftingUnitType} is a fixed
 * enum which cannot be extended, therefore the real CrazyAE type is stored on
 * the block and read back by the tile entity.</p>
 */
public enum CrazyAECraftingUnitType {
    // Storage units (bytes)
    STORAGE_1MB(1L << 20, 0, "1mb_crafting_storage"),
    STORAGE_4MB(1L << 22, 0, "4mb_crafting_storage"),
    STORAGE_16MB(1L << 24, 0, "16mb_crafting_storage"),
    STORAGE_64MB(1L << 26, 0, "64mb_crafting_storage"),
    STORAGE_256MB(1L << 28, 0, "256mb_crafting_storage"),
    STORAGE_1GB(1L << 30, 0, "1gb_crafting_storage"),
    STORAGE_2GB(1L << 31, 0, "2gb_crafting_storage"),
    STORAGE_8GB(1L << 33, 0, "8gb_crafting_storage"),
    STORAGE_32GB(1L << 35, 0, "32gb_crafting_storage"),
    STORAGE_128GB(1L << 37, 0, "128gb_crafting_storage"),
    STORAGE_CREATIVE(1L << 52, 0, "creative_crafting_storage"),

    // Co-processing units (threads)
    ACCELERATOR_4X(0, 4, "4x_crafting_accelerator"),
    ACCELERATOR_16X(0, 16, "16x_crafting_accelerator"),
    ACCELERATOR_64X(0, 64, "64x_crafting_accelerator"),
    ACCELERATOR_256X(0, 256, "256x_crafting_accelerator"),
    ACCELERATOR_1024X(0, 1024, "1024x_crafting_accelerator"),
    ACCELERATOR_4096X(0, 4096, "4096x_crafting_accelerator"),
    ACCELERATOR_16384X(0, 16384, "16384x_crafting_accelerator"),
    ACCELERATOR_65536X(0, 65536, "65536x_crafting_accelerator"),
    ACCELERATOR_262144X(0, 262144, "262144x_crafting_accelerator"),
    ACCELERATOR_1048576X(0, 1048576, "1048576x_crafting_accelerator"),
    ACCELERATOR_4194304X(0, 4194304, "4194304x_crafting_accelerator"),
    ACCELERATOR_CREATIVE(0, 1 << 28, "creative_crafting_accelerator"),

    // Standalone combining machine (storage/threads supplied by its inventory)
    COMBINER(0, 0, "crafting_units_combiner");

    private final long storageBytes;
    private final int acceleratorThreads;
    private final String name;

    CrazyAECraftingUnitType(long storageBytes, int acceleratorThreads, String name) {
        this.storageBytes = storageBytes;
        this.acceleratorThreads = acceleratorThreads;
        this.name = name;
    }

    public long getStorageBytes() {
        return this.storageBytes;
    }

    public int getAcceleratorThreads() {
        return this.acceleratorThreads;
    }

    public boolean isStorage() {
        return this.storageBytes > 0;
    }

    public boolean isAccelerator() {
        return this.acceleratorThreads > 0;
    }

    public boolean isCreative() {
        return this == STORAGE_CREATIVE || this == ACCELERATOR_CREATIVE;
    }

    public String getName() {
        return this.name;
    }

    public static CrazyAECraftingUnitType byName(String name) {
        for (final CrazyAECraftingUnitType type : values()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return null;
    }
}
