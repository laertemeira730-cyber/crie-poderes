package com.vibe.abilitycraft;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue UNLOCK_COST_LEVELS = BUILDER
            .comment("XP levels spent to unlock a fundamental")
            .defineInRange("unlockCostLevels", 5, 0, 1000);
    public static final ForgeConfigSpec.IntValue CRAFT_BASE_COST_LEVELS = BUILDER
            .comment("XP levels spent to craft an ability with a single fundamental")
            .defineInRange("craftBaseCostLevels", 3, 0, 1000);
    public static final ForgeConfigSpec.IntValue CRAFT_EXTRA_COST_LEVELS = BUILDER
            .comment("Extra XP levels spent per fundamental beyond the first")
            .defineInRange("craftExtraCostLevels", 2, 0, 1000);
    public static final ForgeConfigSpec.IntValue BASE_COOLDOWN_TICKS = BUILDER
            .comment("Base cooldown in ticks before modifiers")
            .defineInRange("baseCooldownTicks", 80, 0, 24000);

    public static final ForgeConfigSpec SPEC = BUILDER.build();
}
