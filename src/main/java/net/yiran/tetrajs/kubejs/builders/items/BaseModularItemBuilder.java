package net.yiran.tetrajs.kubejs.builders.items;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.yiran.tetrajs.items.BaseModularItem;

public class BaseModularItemBuilder extends AbstractWithSlotModularItemBuilder<BaseModularItemBuilder> {
    private ResourceLocation emptyModel;

    public BaseModularItemBuilder(ResourceLocation itemID) {
        super(itemID);
    }

    /** Use this standalone model and the item's translation when no modules are installed. */
    public BaseModularItemBuilder tjs$emptyModel(ResourceLocation model) {
        emptyModel = model;
        return this;
    }

    @Override
    public Item createObject() {
        var item = new BaseModularItem(id, majorsData, minorsData, canHone, honeBase, honeIntegrityMultiplier, synergiesPath);
        item.emptyModel = emptyModel;
        return item;
    }
}
