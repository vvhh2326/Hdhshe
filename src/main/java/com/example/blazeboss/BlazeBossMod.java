package com.example.blazeboss;

import com.example.blazeboss.entity.BlazeBossEntity;
import com.example.blazeboss.item.BlazeSlayerSword;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v2.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class BlazeBossMod implements ModInitializer {
    public static final String MOD_ID = "blazeboss";

    public static final EntityType<BlazeBossEntity> BLAZE_BOSS = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "blaze_boss"),
            EntityType.Builder.create(BlazeBossEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.8f)
                    .build()
    );

    public static final Item BLAZE_SLAYER_SWORD = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "blaze_slayer_sword"),
            new BlazeSlayerSword(ToolMaterials.NETHERITE, new Item.Settings()
                    .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 3, -2.4f)))
    );

    private static final List<PendingBossSpawn> PENDING_SPAWNS = new LinkedList<>();

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(BLAZE_BOSS, BlazeBossEntity.createBossAttributes());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("summonboss")
                    .executes(BlazeBossMod::startBossCountdown));
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<PendingBossSpawn> iterator = PENDING_SPAWNS.iterator();
            while (iterator.hasNext()) {
                PendingBossSpawn task = iterator.next();
                task.ticksRemaining--;

                if (task.ticksRemaining > 0 && task.ticksRemaining % 20 == 0) {
                    int secondsLeft = task.ticksRemaining / 20;
                    sendCountdownWarning(task.world, task.pos, secondsLeft);
                }

                if (task.ticksRemaining <= 0) {
                    BlazeBossEntity boss = BLAZE_BOSS.spawn(task.world, task.pos, SpawnReason.COMMAND);
                    if (boss != null) {
                        sendSpawnAlert(task.world, task.pos);
                    }
                    iterator.remove();
                }
            }
        });
    }

    private static int startBossCountdown(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();
        BlockPos spawnPos = BlockPos.ofFloored(source.getPosition());

        PENDING_SPAWNS.add(new PendingBossSpawn(world, spawnPos, 20 * 20));
        sendCountdownWarning(world, spawnPos, 20);

        source.sendFeedback(() -> Text.literal("بدأ العد التنازلي لظهور زعيم البليز (20 ثانية)!")
                .formatted(Formatting.GOLD), false);
        return 1;
    }

    private static void sendCountdownWarning(ServerWorld world, BlockPos pos, int secondsLeft) {
        Text title = Text.literal("⚠ تحذير: زعيم البليز ⚠").formatted(Formatting.RED, Formatting.BOLD);
        Text subtitle = Text.literal("يرسبن خلال " + secondsLeft + " ثانية")
                .formatted(secondsLeft <= 5 ? Formatting.DARK_RED : Formatting.YELLOW);

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64 * 64) {
                player.networkHandler.sendPacket(new TitleFadeS2CPacket(5, 25, 5));
                player.networkHandler.sendPacket(new TitleS2CPacket(title));
                player.networkHandler.sendPacket(new SubtitleS2CPacket(subtitle));
            }
        }
    }

    private static void sendSpawnAlert(ServerWorld world, BlockPos pos) {
        Text title = Text.literal("🔥 ظهر زعيم البليز الناري! 🔥").formatted(Formatting.GOLD, Formatting.BOLD);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64 * 64) {
                player.networkHandler.sendPacket(new TitleFadeS2CPacket(5, 30, 10));
                player.networkHandler.sendPacket(new TitleS2CPacket(title));
            }
        }
    }

    private static class PendingBossSpawn {
        final ServerWorld world;
        final BlockPos pos;
        int ticksRemaining;

        PendingBossSpawn(ServerWorld world, BlockPos pos, int ticksRemaining) {
            this.world = world;
            this.pos = pos;
            this.ticksRemaining = ticksRemaining;
        }
    }
                                         }
