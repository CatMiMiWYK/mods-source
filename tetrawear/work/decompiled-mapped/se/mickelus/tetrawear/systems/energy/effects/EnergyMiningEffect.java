/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.cache.Cache
 *  com.google.common.cache.CacheBuilder
 *  net.minecraft.client.Minecraft
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.entity.player.PlayerEvent$BreakSpeed
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$LeftClickBlock
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$LeftClickBlock$Action
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.DistExecutor
 */
package se.mickelus.tetrawear.systems.energy.effects;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.PlayerEnergy;

public class EnergyMiningEffect {
    private static final Cache<UUID, Long> prolongedDrainCache = CacheBuilder.newBuilder().maximumSize(512L).expireAfterWrite(5L, TimeUnit.SECONDS).build();

    private static void addProlongedDrain(Player player, int ticks) {
        prolongedDrainCache.put((Object)player.getUUID(), (Object)(player.level().getGameTime() + (long)ticks));
    }

    private static boolean hasProlongedDrain(Player player) {
        Long expiryTime = (Long)prolongedDrainCache.getIfPresent((Object)player.getUUID());
        return expiryTime != null && expiryTime >= player.level().getGameTime();
    }

    private static boolean isEffectActive(Player player) {
        return switch ((EnergyConfigMode)((Object)ConfigHandler.server.energyMiningEnabled.get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> {
                AttributeInstance attribute = player.getAttribute((Attribute)EnergyAttributes.energyHarvestSpeedAttribute.get());
                if (attribute != null && !attribute.getModifiers().isEmpty()) {
                    yield true;
                }
                yield false;
            }
        };
    }

    private static boolean shouldDisableEnergyRegeneration(Player player) {
        if (!EnergySystem.isEffectivelyEnabled(player)) {
            return false;
        }
        if (((Boolean)ConfigHandler.server.energyMiningAlwaysPreventRegen.get()).booleanValue()) {
            return true;
        }
        return EnergyMiningEffect.getEnergyDrain(player) > 0.0 && EnergyMiningEffect.isEffectActive(player);
    }

    private static boolean shouldDrainEnergy(Player player) {
        return EnergySystem.isEffectivelyEnabled(player) && EnergyMiningEffect.getEnergyDrain(player) > 0.0 && EnergyMiningEffect.isEffectActive(player);
    }

    private static double getEnergyDrain(Player player) {
        if (EnergyMiningEffect.isEffectActive(player)) {
            AttributeInstance attribute = player.getAttribute((Attribute)EnergyAttributes.energyHarvestCostAttribute.get());
            if (attribute != null && !attribute.getModifiers().isEmpty()) {
                attribute.setBaseValue(((Double)ConfigHandler.server.energyMiningCost.get()).doubleValue());
                return attribute.getValue();
            }
            return (Double)ConfigHandler.server.energyMiningCost.get();
        }
        return 0.0;
    }

    private static double getEnergySpeedMultiplier(Player player) {
        AttributeInstance attribute = player.getAttribute((Attribute)EnergyAttributes.energyHarvestSpeedAttribute.get());
        if (attribute != null && !attribute.getModifiers().isEmpty()) {
            return attribute.getValue() + (Double)ConfigHandler.server.energyMiningMultiplier.get() - 1.0;
        }
        return ConfigHandler.server.energyMiningEnabled.get() == EnergyConfigMode.REQUIRES_ATTRIBUTE ? 1.0 : (Double)ConfigHandler.server.energyMiningMultiplier.get();
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (EnergyMiningEffect.shouldDisableEnergyRegeneration(event.getEntity())) {
            EnergySystem.getOrCreate(event.getEntity()).triggerCooldown();
        }
        if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && EnergyMiningEffect.shouldDrainEnergy(event.getEntity())) {
            EnergyMiningEffect.addProlongedDrain(event.getEntity(), 10);
        }
    }

    public static void onEnergyTick(Player player, PlayerEnergy instance) {
        if (EnergyMiningEffect.isDestroyingBlock(player) || EnergyMiningEffect.hasProlongedDrain(player)) {
            if (EnergyMiningEffect.shouldDrainEnergy(player) && !instance.exhausted) {
                instance.drain(EnergyMiningEffect.getEnergyDrain(player));
            } else if (EnergyMiningEffect.shouldDisableEnergyRegeneration(player)) {
                instance.triggerCooldown();
            }
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (!EnergySystem.isEffectivelyEnabled(player)) {
            return;
        }
        PlayerEnergy energy = EnergySystem.get(player);
        if (energy != null && energy.exhausted) {
            event.setNewSpeed(event.getNewSpeed() * ((Double)ConfigHandler.server.exhaustMiningMultiplier.get()).floatValue());
        } else if (EnergyMiningEffect.isEffectActive(player) && EnergySystem.canUseEnergy(player)) {
            event.setNewSpeed(event.getNewSpeed() * (float)EnergyMiningEffect.getEnergySpeedMultiplier(player));
        }
    }

    private static boolean isDestroyingBlock(Player player) {
        return (Boolean)DistExecutor.unsafeRunForDist(() -> () -> Minecraft.getInstance().gameMode != null && Minecraft.getInstance().gameMode.isDestroying(), () -> () -> ((ServerPlayer)player).gameMode.isDestroyingBlock);
    }
}

