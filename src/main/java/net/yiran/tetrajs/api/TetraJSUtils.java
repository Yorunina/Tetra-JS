package net.yiran.tetrajs.api;

import dev.latvian.mods.kubejs.typings.Info;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import javax.annotation.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import se.mickelus.tetra.TetraMod;
import se.mickelus.tetra.aspect.ItemAspect;
import se.mickelus.tetra.blocks.scroll.ScrollData;
import se.mickelus.tetra.blocks.scroll.ScrollItem;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.ModuleRegistry;
import se.mickelus.tetra.module.schematic.OutcomeMaterial;

public class TetraJSUtils {
    public static TetraJSUtils INSTANCE = new TetraJSUtils();

    @Info("检测一个物品是否为tetra的材料")
    public boolean stackIsTetraMaterial(ItemStack stack) {
        return DataManager.instance.materialData
                .getData()
                .values()
                .stream()
                .map(data -> data.material)
                .map(OutcomeMaterial::getPredicate)
                .filter(Objects::nonNull)
                .anyMatch(itemPredicate -> itemPredicate.matches(stack));
    }

    @Info("检测一个物品是否为tetra工具")
    public boolean isModularItem(Item item) {
        return item instanceof IModularItem;
    }

    @Info("根据 Tetra 替换表或已有模块化物品创建工具模板，不修改原物品")
    public TetraToolBuilder tool(ItemStack source) {
        return new TetraToolBuilder(source);
    }

    @Nullable
    @Info("创建带指定零级改进的工具，自动选择兼容主模块，失败返回 null")
    public ItemStack createTool(ItemStack source, String improvement) {
        return tool(source).improve(improvement).build();
    }

    @Nullable
    @Info("在工具副本上替换同槽模块并施加改进，变体、改进或完整度不合法时返回 null")
    public ItemStack createToolWithModule(ItemStack source, ResourceLocation moduleId, String variant,
                                          String improvement, int level) {
        ItemModule module = ModuleRegistry.instance.getModule(moduleId);
        if (module == null || variant == null || variant.isBlank()) return null;
        ItemStack template = tool(source).build();
        if (template == null || !(template.getItem() instanceof IModularItem item)) return null;
        String slot = module.getSlot();
        ItemModule current = item.getModuleFromSlot(template, slot);
        if (current == null) return null;
        current.removeModule(template);
        module.addModule(template, variant, null);

        ItemStack stack = tool(template).improveAt(slot, improvement, level).build();
        if (stack == null || IModularItem.getIntegrityCost(stack) > IModularItem.getIntegrityGain(stack)) return null;
        // Tetra can return a default variant for an unknown key.
        var applied = module.getVariantData(stack);
        return applied != null && variant.equals(applied.key) ? stack : null;
    }

    @Info("获取改进等级,不存在则返回-1")
    public int getImprovementLevel(ItemStack stack, String slot, String improvement) {
        if (stack.getItem() instanceof IModularItem modularItem) {
            if (modularItem.getModuleFromSlot(stack, slot) instanceof ItemModuleMajor moduleMajor) {
                return moduleMajor.getImprovementLevel(stack, improvement);
            }
        }
        return -1;
    }

    @Info("给物品添加改进")
    public void addImprovement(ItemStack stack, String slot, String improvement, int level) {
        if (stack.getItem() instanceof IModularItem modularItem) {
            if (modularItem.getModuleFromSlot(stack, slot) instanceof ItemModuleMajor moduleMajor) {
                moduleMajor.addImprovement(stack, improvement, level);
            }
        }
    }

    @Info("给物品添加改进,并检查添加的是否为更高级的改进,如果不是则取消添加，成功添加返回true")
    public boolean addCheckedImprovement(ItemStack stack, String slot, String improvement, int level) {
        if (stack.getItem() instanceof IModularItem modularItem) {
            if (modularItem.getModuleFromSlot(stack, slot) instanceof ItemModuleMajor moduleMajor) {
                if (level > moduleMajor.getImprovementLevel(stack, improvement)) {
                    moduleMajor.addImprovement(stack, improvement, level);
                    return true;
                }
            }
        }
        return false;
    }

    public int getAspectLevel(ItemStack stack, String slot, ItemAspect aspect) {
        if (stack.getItem() instanceof IModularItem modularItem) {
            ItemModule itemModule = modularItem.getModuleFromSlot(stack, slot);
            if (itemModule != null) {
                return itemModule.getAspects(stack).getLevel(aspect);
            }
        }
        return -1;
    }

    public Set<ItemAspect> getAspects(ItemStack stack, String slot, ItemAspect aspect) {
        if (stack.getItem() instanceof IModularItem modularItem) {
            ItemModule itemModule = modularItem.getModuleFromSlot(stack, slot);
            if (itemModule != null) {
                return itemModule.getAspects(stack).getValues();
            }
        }
        return Set.of();
    }

    public boolean hasAspectLevel(ItemStack stack, String slot, ItemAspect aspect) {
        if (stack.getItem() instanceof IModularItem modularItem) {
            ItemModule itemModule = modularItem.getModuleFromSlot(stack, slot);
            if (itemModule != null) {
                return itemModule.hasAspect(stack, aspect);
            }
        }
        return false;
    }


    public ItemStack setupScrollData(String key, String details, String[] schematics, String[] craftEffects, boolean isIntricate, int material, int tint, int[] glyphs) {
        ScrollData data = new ScrollData(key, Optional.ofNullable(details), isIntricate, material, tint, Arrays.stream(glyphs).boxed().collect(Collectors.toList()),
                Arrays.stream(schematics).map(s -> new ResourceLocation(TetraMod.MOD_ID, s))
                        .collect(Collectors.toList()),
                Arrays.stream(craftEffects).map(s -> new ResourceLocation(TetraMod.MOD_ID, s))
                        .collect(Collectors.toList()));
        ItemStack itemStack = new ItemStack(ScrollItem.instance);
        data.write(itemStack);
        return itemStack;
    }
}