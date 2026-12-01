package net.yiran.tetrajs.compat.chestcavity;

import net.minecraft.resources.ResourceLocation;
import se.mickelus.tetra.effect.ItemEffect;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TetraOrganRegistry {
    private static final Map<ItemEffect, Mapping> MAPPINGS = new LinkedHashMap<>();

    private TetraOrganRegistry() {
    }

    public static void register(String effectId, String scoreId, double multiplier) {
        register(effectId, scoreId, multiplier, 0.0);
    }

    public static void register(String effectId, String scoreId, double multiplier, double base) {
        ItemEffect effect = ItemEffect.get(effectId);
        if (effect == null) {
            throw new IllegalArgumentException("Unknown Tetra effect: " + effectId);
        }
        MAPPINGS.put(effect, new Mapping(new ResourceLocation(scoreId), (float) multiplier, (float) base));
    }

    static Mapping getMapping(ItemEffect effect) {
        return MAPPINGS.get(effect);
    }

    record Mapping(ResourceLocation score, float multiplier, float base) {
    }
}
