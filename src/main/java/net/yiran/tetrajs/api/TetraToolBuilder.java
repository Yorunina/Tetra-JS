package net.yiran.tetrajs.api;

import net.minecraft.world.item.ItemStack;
import javax.annotation.Nullable;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.ItemUpgradeRegistry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class TetraToolBuilder {
    private final ItemStack template;
    private final List<Improvement> improvements = new ArrayList<>();
    private Integer remaining;

    TetraToolBuilder(ItemStack source) {
        if (source == null || source.isEmpty()) {
            template = ItemStack.EMPTY;
            return;
        }
        ItemStack copy = source.copyWithCount(1);
        template = copy.getItem() instanceof IModularItem ? copy : ItemUpgradeRegistry.instance.getReplacement(copy);
    }

    public TetraToolBuilder improve(String key) {
        return improve(key, 0);
    }

    public TetraToolBuilder improve(String key, int level) {
        return improveAt(null, key, level);
    }

    public TetraToolBuilder improveAt(@Nullable String slot, String key, int level) {
        improvements.add(new Improvement(slot, key, level));
        return this;
    }

    public TetraToolBuilder remainingDurability(int value) {
        remaining = value;
        return this;
    }

    @Nullable
    public ItemStack build() {
        if (template.isEmpty() || !(template.getItem() instanceof IModularItem item)) return null;
        ItemStack stack = template.copy();
        ItemModuleMajor[] modules = item.getMajorModules(stack);
        if (Arrays.stream(modules).noneMatch(Objects::nonNull)) return null;

        ItemModuleMajor[] targets = new ItemModuleMajor[improvements.size()];
        for (int i = 0; i < targets.length; i++) {
            Improvement entry = improvements.get(i);
            targets[i] = entry.resolve(modules);
            if (targets[i] == null) return null;
            targets[i].addImprovement(stack, entry.key, entry.level);
        }
        // A later improvement can remove an earlier one through Tetra's collision rules.
        for (int i = 0; i < targets.length; i++) {
            if (targets[i].getImprovement(stack, improvements.get(i).key) == null) return null;
        }

        IModularItem.updateIdentifier(stack);
        if (remaining != null) {
            int max = stack.getMaxDamage();
            if (remaining <= 0 || remaining > max || item.isBroken(max - remaining, max)) return null;
            stack.setDamageValue(max - remaining);
        }
        return stack;
    }

    private record Improvement(@Nullable String slot, String key, int level) {
        @Nullable
        ItemModuleMajor resolve(ItemModuleMajor[] modules) {
            if (key == null || key.isBlank() || level < 0) return null;
            for (ItemModuleMajor module : modules) {
                if (module != null && (slot == null || slot.equals(module.getSlot()))
                        && module.acceptsImprovementLevel(key, level)) return module;
            }
            return null;
        }
    }
}
