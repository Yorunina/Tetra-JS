package net.yiran.tetrajs.items;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.yiran.tetrajs.TetraJS;
import net.yiran.tetrajs.api.ShowModelHelper;
import net.yiran.tetrajs.util.SlotData;
import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.ItemModularHandheld;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetra.module.data.SynergyData;
import se.mickelus.tetra.module.schematic.RepairSchematic;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BaseModularItem extends ItemModularHandheld implements ITetraJSItem {
    @Nullable public ResourceLocation emptyModel;
    public GuiModuleOffsets majorOffsets;
    public GuiModuleOffsets minorOffsets;
    public String[] synergiesPath;
    public Cache<String, List<String>> showModuleCache;


    public BaseModularItem(ResourceLocation itemID, List<SlotData> majorsData, List<SlotData> minorsData, boolean canHone, int honeBase, int honeIntegrityMultiplier, String[] synergiesPath) {
        super(new Properties().stacksTo(1));
        slotInit(majorsData, minorsData);
        showModuleCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
        SchematicRegistry.instance.registerSchematic(new RepairSchematic(this, itemID.getPath()));
        this.canHone = canHone;
        this.honeBase = honeBase;
        this.honeIntegrityMultiplier = honeIntegrityMultiplier;
        this.synergiesPath = synergiesPath;
        TetraJS.items.add(this);

    }

    @Override
    public void commonInit(PacketHandler packetHandler) {
        synergyDataSync();
    }

    @Override
    public GuiModuleOffsets getMinorGuiOffsets(ItemStack itemStack) {
        return this.minorOffsets;
    }

    @Override
    public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
        return this.majorOffsets;
    }

    @Override
    public void setMajorOffsets(GuiModuleOffsets majorOffsets) {
        this.majorOffsets = majorOffsets;
    }

    @Override
    public void setMinorOffsets(GuiModuleOffsets minorOffsets) {
        this.minorOffsets = minorOffsets;
    }

    @Override
    public void setMajorModuleKeys(String[] majorModuleKeys) {
        this.majorModuleKeys = majorModuleKeys;
    }

    @Override
    public void setMinorModuleKeys(String[] minorModuleKeys) {
        this.minorModuleKeys = minorModuleKeys;
    }

    @Override
    public void setRequiredModules(String[] requiredModules) {
        this.requiredModules = requiredModules;
    }

    @Override
    public void setSynergies(SynergyData[] synergyData) {
        this.synergies = synergyData;
    }

    @Override
    public String[] getSynergiesPath() {
        return synergiesPath;
    }

    public boolean useEmptyModel(ItemStack stack) {
        if (emptyModel == null) return false;
        var tag = stack.getTag();
        if (tag == null) return true;
        for (String key : majorModuleKeys) if (tag.contains(key)) return false;
        for (String key : minorModuleKeys) if (tag.contains(key)) return false;
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return useEmptyModel(stack) ? Component.translatable(getDescriptionId(stack)) : super.getName(stack);
    }

    @OnlyIn(Dist.CLIENT)
    public ImmutableList<IModuleModel> getModels(ItemStack itemStack, @Nullable LivingEntity entity) {
        return ShowModelHelper.getModels(itemStack, entity, this::getSynergyData, this::getAllModules);
    }

}
