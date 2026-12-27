package net.yiran.tetrajs;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.ConfigValue<Boolean> CreateSingleCreativeTab;
    public static final ForgeConfigSpec.ConfigValue<Boolean> EnableTemperatureHealing;

    static {
        CreateSingleCreativeTab = BUILDER
                .define("CreateSingleCreativeTab", true);
        EnableTemperatureHealing = BUILDER
                .define("EnableTemperatureHealing", true);
        SPEC = BUILDER.build();
    }
}
