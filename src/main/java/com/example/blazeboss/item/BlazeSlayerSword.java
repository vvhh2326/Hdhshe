package com.example.blazeboss.item;

import com.example.blazeboss.entity.BlazeBossEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BlazeSlayerSword extends Item {
    public BlazeSlayerSword(Settings settings) {
        super(settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.getWorld().isClient) {
            if (target instanceof BlazeBossEntity) {
                target.kill();
            } else if (attacker instanceof PlayerEntity player) {
                if (target.getWorld().getRandom().nextBoolean()) {
                    target.damage(target.getDamageSources().playerAttack(player), 1.0f);
                }
            }
        }
        return true;
    }
}
