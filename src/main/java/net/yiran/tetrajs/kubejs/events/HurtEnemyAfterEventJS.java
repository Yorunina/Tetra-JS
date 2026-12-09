package net.yiran.tetrajs.kubejs.events;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** A modular item hit after the item's native hit callbacks finish. */
public class HurtEnemyAfterEventJS extends HurtEnemyEventJS {
    public HurtEnemyAfterEventJS(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super(stack, target, attacker);
    }
}