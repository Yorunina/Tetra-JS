package net.yiran.tetrajs;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.yiran.tetrajs.items.BaseModularItem;
import net.yiran.tetrajs.kubejs.events.StatBarRegisterEventJS;
import net.yiran.tetrajs.kubejs.events.StatSorterRegisterEventJS;
import net.yiran.tetrajs.kubejs.events.TetraJSEvents;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.items.InitializableItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = TetraJS.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TetraJSClient {
    private static final Map<ModelResourceLocation, ResourceLocation> emptyModels = new HashMap<>();

    @SubscribeEvent
    public static void registerEmptyModels(ModelEvent.RegisterAdditional event) {
        emptyModels.clear();
        ForgeRegistries.ITEMS.getEntries().forEach(entry -> {
            if (entry.getValue() instanceof BaseModularItem item && item.emptyModel != null) {
                event.register(item.emptyModel);
                emptyModels.put(new ModelResourceLocation(entry.getKey().location(), "inventory"), item.emptyModel);
            }
        });
    }

    // Tetra skips getModels entirely for tagless stacks. Delegate assembled stacks unchanged.
    @SubscribeEvent
    public static void bakeEmptyModels(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        emptyModels.forEach((id, location) -> {
            var fallback = models.get(location);
            if (fallback == null) return;
            models.computeIfPresent(id, (key, original) -> new BakedModelWrapper<>(original) {
                private final ItemOverrides overrides = new ItemOverrides() {
                    @Override
                    public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                        if (stack.getItem() instanceof BaseModularItem item && item.useEmptyModel(stack)) return fallback;
                        return original.getOverrides().resolve(original, stack, level, entity, seed);
                    }
                };

                @Override
                public ItemOverrides getOverrides() {
                    return overrides;
                }
            });
        });
    }

    public static void itemClientInit(List<InitializableItem> items){
        for (InitializableItem item : items) {
            item.clientInit();
        }
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        var registerEvent = new StatBarRegisterEventJS();
        TetraJSEvents.StatBarRegister.post(registerEvent);
        registerEvent.getStatBars().forEach(builder -> {
            GuiStatBar arg = builder.build();
            WorkbenchStatsGui.addBar(arg);
            HoloStatsGui.addBar(arg);
        });
        TetraJSEvents.StatSorterRegister.post(new StatSorterRegisterEventJS());
    }
}
