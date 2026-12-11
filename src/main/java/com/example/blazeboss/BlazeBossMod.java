package com.example.blazeboss;

import com.example.blazeboss.entity.BlazeBossEntity;
import com.example.blazeboss.item.BlazeSlayerSword;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class BlazeBossMod implements ModInitializer {
    public static final String MOD_ID = "blazeboss";

    public static final EntityType<BlazeBossEntity> BLAZE_BOSS = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "blaze_boss"),
            EntityType.Builder.create(BlazeBossEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.2f, 3.6f)
                    .build()
    );

    public static final Item BLAZE_SLAYER_SWORD = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "blaze_slayer_sword"),
            new BlazeSlayerSword(ToolMaterials.NETHERITE, new Item.Settings().fireproof())
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(BLAZE_BOSS, BlazeBossEntity.createBossAttributes());
    }
}
