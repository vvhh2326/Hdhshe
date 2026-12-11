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
                    target.damage(target.getDamageSources().playerAttack(player), Float.MAX_VALUE);
                } else {
                    target.damage(target.getDamageSources().mobAttack(attacker), Float.MAX_VALUE);
                }
            } else {
                Random random = target.getWorld().getRandom();
                boolean dealOneDamage = random.nextBoolean(); // أحياناً يدمج 1 وأحياناً 0
                float desiredHealth = dealOneDamage
                        ? Math.max(1.0f, target.getMaxHealth() - 1.0f)
                        : target.getMaxHealth();
                if (target.getHealth() > desiredHealth) {
                    target.setHealth(desiredHealth);
                }
            }
        }
        return true;
    }
}
