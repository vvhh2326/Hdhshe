package com.example.blazeboss.item;

import com.example.blazeboss.entity.BlazeBossEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.util.math.random.Random;

public class BlazeSlayerSword extends SwordItem {
    public BlazeSlayerSword(ToolMaterial toolMaterial, Settings settings) {
        super(toolMaterial, settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.getWorld().isClient) {
            if (target instanceof BlazeBossEntity) {
                if (attacker instanceof PlayerEntity player) {
                    target.damage(target.getDamageSources().playerAttack(player), 10000.0f);
                } else {
                    target.damage(target.getDamageSources().mobAttack(attacker), 10000.0f);
                }
                if (target.isAlive()) {
                    target.kill();
                }
            } else if (attacker instanceof PlayerEntity player) {
                Random random = target.getWorld().getRandom();
                if (random.nextBoolean()) {
                    target.damage(target.getDamageSources().playerAttack(player), 1.0f);
                }
            }
        }
        return true;
    }
}
