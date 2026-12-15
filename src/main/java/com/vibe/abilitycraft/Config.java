package com.vibe.abilitycraft;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue POINTS_PER_HIT = BUILDER
            .comment("Points earned when landing a hit on another entity")
            .defineInRange("pointsPerHit", 1, 0, 100);
    public static final ForgeConfigSpec.IntValue UNLOCK_COST = BUILDER
            .comment("Points spent to unlock a fundamental")
            .defineInRange("unlockCost", 10, 0, 10000);
    public static final ForgeConfigSpec.IntValue CRAFT_BASE_COST = BUILDER
            .comment("Points spent to craft an ability with a single fundamental")
            .defineInRange("craftBaseCost", 5, 0, 10000);
    public static final ForgeConfigSpec.IntValue CRAFT_EXTRA_COST = BUILDER
            .comment("Extra points spent per fundamental beyond the first")
            .defineInRange("craftExtraCost", 5, 0, 10000);
    public static final ForgeConfigSpec.IntValue BASE_COOLDOWN_TICKS = BUILDER
            .comment("Base cooldown in ticks before modifiers")
            .defineInRange("baseCooldownTicks", 80, 0, 24000);
    public static final ForgeConfigSpec.IntValue STARTING_POINTS = BUILDER
            .comment("Points given to new players")
            .defineInRange("startingPoints", 20, 0, 10000);

    public static final ForgeConfigSpec SPEC = BUILDER.build();
}
