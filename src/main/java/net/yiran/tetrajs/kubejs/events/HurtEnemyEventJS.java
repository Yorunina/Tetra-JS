package net.yiran.tetrajs.kubejs.events;

import dev.latvian.mods.kubejs.event.EventJS;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A modular item hit after the main attack damage. */
public class HurtEnemyEventJS extends EventJS {
    private final ItemStack stack;
    private final LivingEntity target;
    private final LivingEntity attacker;

    public HurtEnemyEventJS(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        this.stack = stack;
        this.target = target;
        this.attacker = attacker;
    }

    public ItemStack getStack() {
        return stack;
    }

    public LivingEntity getTarget() {
        return target;
    }

    public LivingEntity getAttacker() {
        return attacker;
    }

    public Level getLevel() {
        return attacker.level();
    }
}