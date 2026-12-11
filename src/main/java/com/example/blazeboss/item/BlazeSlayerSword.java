package com.example.blazeboss.item;

import com.example.blazeboss.entity.BlazeBossEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;

public class BlazeSlayerSword extends SwordItem {
    public BlazeSlayerSword(ToolMaterial toolMaterial, Settings settings) {
        super(toolMaterial, settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.getWorld().isClient) {
            if (target instanceof BlazeBossEntity) {
                if (attacker instanceof PlayerEntity player) {
                    target.damage(target.getDamageSources().playerAttack(player), Float.MAX_VALUE);
                } else {
                    target.damage(target.getDamageSources().mobAttack(attacker), Float.MAX_VALUE);
                }
            } else {
                // أي موب آخر: 0 ضرر (نرجّع صحته لو نقصت من ضربة السيف)
                target.setHealth(target.getMaxHealth());
            }
        }
        return true;
    }
}
