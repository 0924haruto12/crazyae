package dev.beecube31.crazyae2.core.config;

public final class CrazyAEConfig {
    private CrazyAEConfig() {
    }

    public static double basicSolarPanelGenPerTick = 128;
    public static double basicSolarPanelGenPerTickNight = 64;
    public static double basicSolarPanelCapacity = 100000;

    public static double improvedSolarPanelGenPerTick = 512;
    public static double improvedSolarPanelGenPerTickNight = 256;
    public static double improvedSolarPanelCapacity = 400000;

    public static double advancedSolarPanelGenPerTick = 6144;
    public static double advancedSolarPanelGenPerTickNight = 3072;
    public static double advancedSolarPanelCapacity = 16000000;

    public static double perfectSolarPanelGenPerTick = 32768;
    public static double perfectSolarPanelGenPerTickNight = 16384;
    public static double perfectSolarPanelCapacity = 64000000;

    public static double quantumSolarPanelGenPerTick = 524288;
    public static double quantumSolarPanelGenPerTickNight = 262144;
    public static double quantumSolarPanelCapacity = 256000000;

    public static int trashcanBaseOperations = 32;
    public static int trashcanEnergyBaseOperations = 2000;

    public static double impEnergyCellCap = 262144 * 64;
    public static double advEnergyCellCap = 262144 * 440;
    public static double perEnergyCellCap = 262144 * 3072;
    public static double quantumEnergyCellCap = 262144D * 65536D;

    // Improved molecular assembler
    public static int improvedMolecularAssemblerMaxQueueSize = 256;
    public static int improvedMolecularAssemblerCraftsPerTickBase = 8;
    public static int improvedMolecularAssemblerCraftsPerTick1 = 16;
    public static int improvedMolecularAssemblerCraftsPerTick2 = 32;
    public static int improvedMolecularAssemblerCraftsPerTick3 = 64;
    public static int improvedMolecularAssemblerCraftsPerTick4 = 96;
    public static int improvedMolecularAssemblerCraftsPerTick5 = 128;

    // Quantum CPU batch execution. Bounded by default so a crafting CPU with
    // millions of co-processors cannot freeze the server tick.
    public static int maxQuantumOpsPerTick = 65536;
    public static int maxQuantumBatchPerProvider = 4096;
}
