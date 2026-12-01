package net.yiran.tetrajs.compat.chestcavity;

import net.minecraft.world.item.ItemStack;
import net.tigereye.chestcavity.chestcavities.json.organs.OrganData;
import net.tigereye.chestcavity.interfaces.OrganDataProvider;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.IModularItem;

public class TetraOrganDataProvider implements OrganDataProvider {
    @Override
    public OrganData getOrganData(ItemStack itemStack) {
        if (!(itemStack.getItem() instanceof IModularItem modularItem)) {
            return null;
        }

        OrganData organData = new OrganData();
        for (ItemEffect effect : modularItem.getEffects(itemStack)) {
            TetraOrganRegistry.Mapping mapping = TetraOrganRegistry.getMapping(effect);
            if (mapping == null) continue;

            int level = modularItem.getEffectLevel(itemStack, effect);
            if (level <= 0) continue;
            organData.organScores.merge(mapping.score(), mapping.base() + level * mapping.multiplier(), Float::sum);
        }
        return organData.isEmpty() ? null : organData;
    }
}
