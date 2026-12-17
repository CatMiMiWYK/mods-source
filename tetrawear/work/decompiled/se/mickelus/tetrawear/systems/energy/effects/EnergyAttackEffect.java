/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.InputEvent$InteractionKeyMappingTriggered
 *  net.minecraftforge.event.entity.player.AttackEntityEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.mutil.network.AbstractPacket
 *  se.mickelus.mutil.network.PacketHandler
 */
package se.mickelus.tetrawear.systems.energy.effects;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.mutil.network.AbstractPacket;
import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.PlayerEnergy;
import se.mickelus.tetrawear.systems.energy.effects.MissedSwingDrainEnergyPacket;

public class EnergyAttackEffect {
    public static final String schedulerKey = "TW_energy_damage_removal_";
    private static final UUID additionModifierIdentifier = UUID.fromString("ce4b9c42-630c-460f-9cf1-b639aafdcc09");
    private static final UUID multiplyBaseModifierIdentifier = UUID.fromString("e9c48201-0fa6-4d75-b9df-d4447a8983c7");
    private static final UUID multiplyTotalModifierIdentifier = UUID.fromString("0f47017f-9c45-44e3-a0ef-b0593311ec6d");
    private static final UUID exhaustedModifierIdentifier = UUID.fromString("a7d3f8e1-5b2c-4a9d-8e6f-1c3b5a7d9e2f");

    public static void init(PacketHandler packetHandler) {
    }

    @OnlyIn(value=Dist.CLIENT)
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.isAttack() && !event.isCanceled() && (mc.f_91077_ == null || HitResult.Type.MISS.equals((Object)mc.f_91077_.m_6662_())) && EnergySystem.isEffectivelyEnabled((Player)mc.f_91074_) && EnergySystem.canUseEnergy((Player)mc.f_91074_)) {
            if (EnergyAttackEffect.shouldMissCostEnergy((Player)mc.f_91074_)) {
                TetraWearMod.packetHandler.sendToServer((AbstractPacket)new MissedSwingDrainEnergyPacket(false));
                EnergyAttackEffect.drainEnergy((Player)mc.f_91074_);
            } else if (EnergyAttackEffect.shouldDisableEnergyRegeneration((Player)mc.f_91074_)) {
                TetraWearMod.packetHandler.sendToServer((AbstractPacket)new MissedSwingDrainEnergyPacket(true));
                EnergySystem.getOrCreate((Player)mc.f_91074_).triggerCooldown();
            }
        }
    }

    @SubscribeEvent
    public static void onAttackEntityEvent(AttackEntityEvent event) {
        Player attacker = event.getEntity();
        if (!EnergySystem.isEffectivelyEnabled(attacker)) {
            return;
        }
        if (!event.getEntity().m_9236_().m_5776_()) {
            EnergyAttackEffect.removeTransientModifiers(attacker);
            PlayerEnergy energy = EnergySystem.get(attacker);
            if (energy != null && energy.exhausted) {
                EnergyAttackEffect.applyExhaustionPenalty(attacker);
                TetraWearMod.serverScheduler.schedule(schedulerKey + attacker.m_20148_(), 0, () -> EnergyAttackEffect.removeTransientModifiers(attacker));
            } else if (EnergyAttackEffect.isEffectActive(attacker) && EnergySystem.canUseEnergy(attacker)) {
                EnergyAttackEffect.transferModifiers(attacker);
                TetraWearMod.serverScheduler.schedule(schedulerKey + attacker.m_20148_(), 0, () -> EnergyAttackEffect.removeTransientModifiers(attacker));
                EnergyAttackEffect.drainEnergy(attacker);
            }
        } else if (EnergyAttackEffect.isEffectActive(attacker) && EnergySystem.canUseEnergy(attacker)) {
            EnergyAttackEffect.drainEnergy(attacker);
        }
    }

    public static void applyExhaustionPenalty(Player player) {
        AttributeInstance damageAttribute = player.m_21051_(Attributes.f_22281_);
        double exhaustMultiplier = (Double)ConfigHandler.server.exhaustAttackMultiplier.get() - 1.0;
        if (exhaustMultiplier != 0.0) {
            damageAttribute.m_22118_(new AttributeModifier(exhaustedModifierIdentifier, "tetrawear_energy_exhaustion_penalty", exhaustMultiplier, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    public static void transferModifiers(Player player) {
        AttributeInstance energyDamageAttribute = player.m_21051_((Attribute)EnergyAttributes.energyAttackDamageAttribute.get());
        AttributeInstance damageAttribute = player.m_21051_(Attributes.f_22281_);
        if (energyDamageAttribute != null && !energyDamageAttribute.m_22122_().isEmpty()) {
            double multiplyTotalAmount;
            double multiplyBaseAmount;
            Map<AttributeModifier.Operation, List<AttributeModifier>> groupedModifiers = energyDamageAttribute.m_22122_().stream().collect(Collectors.groupingBy(AttributeModifier::m_22217_));
            double additionAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADDITION, Collections.emptyList()).stream().mapToDouble(AttributeModifier::m_22218_).sum();
            if (additionAmount != 0.0) {
                damageAttribute.m_22118_(new AttributeModifier(additionModifierIdentifier, "tetrawear_energy_attack_bonus", additionAmount, AttributeModifier.Operation.ADDITION));
            }
            if ((multiplyBaseAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.MULTIPLY_BASE, Collections.emptyList()).stream().mapToDouble(AttributeModifier::m_22218_).sum()) != 0.0) {
                damageAttribute.m_22118_(new AttributeModifier(multiplyBaseModifierIdentifier, "tetrawear_energy_attack_bonus", multiplyBaseAmount, AttributeModifier.Operation.MULTIPLY_BASE));
            }
            if ((multiplyTotalAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.MULTIPLY_TOTAL, Collections.emptyList()).stream().mapToDouble(AttributeModifier::m_22218_).map(amount -> amount + 1.0).reduce(1.0, (a, b) -> a * b) * (Double)ConfigHandler.server.energyAttackMultiplier.get() - 1.0) != 0.0) {
                damageAttribute.m_22118_(new AttributeModifier(multiplyTotalModifierIdentifier, "tetrawear_energy_attack_bonus", multiplyTotalAmount, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        } else if (ConfigHandler.server.energyAttackEnabled.get() == EnergyConfigMode.ON) {
            damageAttribute.m_22118_(new AttributeModifier(multiplyTotalModifierIdentifier, "tetrawear_energy_attack_bonus", (Double)ConfigHandler.server.energyAttackMultiplier.get() - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    public static void removeTransientModifiers(Player player) {
        AttributeInstance attribute = player.m_21051_(Attributes.f_22281_);
        attribute.m_22120_(additionModifierIdentifier);
        attribute.m_22120_(multiplyBaseModifierIdentifier);
        attribute.m_22120_(multiplyTotalModifierIdentifier);
        attribute.m_22120_(exhaustedModifierIdentifier);
    }

    public static void drainEnergy(Player player) {
        if (EnergyAttackEffect.shouldCostEnergy(player)) {
            EnergySystem.getOrCreate(player).drain(EnergyAttackEffect.getEnergyCost(player));
        } else if (EnergyAttackEffect.shouldDisableEnergyRegeneration(player)) {
            EnergySystem.getOrCreate(player).triggerCooldown();
        }
    }

    private static boolean isEffectActive(Player player) {
        return switch ((EnergyConfigMode)((Object)ConfigHandler.server.energyAttackEnabled.get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> {
                AttributeInstance attribute = player.m_21051_((Attribute)EnergyAttributes.energyAttackDamageAttribute.get());
                if (attribute != null && !attribute.m_22122_().isEmpty()) {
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
        if (((Boolean)ConfigHandler.server.energyAttackAlwaysPreventRegen.get()).booleanValue()) {
            return true;
        }
        return EnergyAttackEffect.getEnergyCost(player) > 0.0 && EnergyAttackEffect.isEffectActive(player);
    }

    private static boolean shouldMissCostEnergy(Player player) {
        return switch ((EnergyConfigMode)((Object)ConfigHandler.server.energyAttackMissCostEnabled.get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> EnergyAttackEffect.isEffectActive(player);
        };
    }

    private static boolean shouldCostEnergy(Player player) {
        return EnergySystem.isEffectivelyEnabled(player) && EnergyAttackEffect.getEnergyCost(player) > 0.0 && EnergyAttackEffect.isEffectActive(player);
    }

    private static double getAttackSpeedCostMultiplier(Player player) {
        return Mth.m_144851_((double)player.m_21133_(Attributes.f_22283_), (double)0.0, (double)4.0, (double)((Double)ConfigHandler.server.energyAttackSpeedCostMultiplier.get()), (double)1.0);
    }

    private static double getEnergyCost(Player player) {
        if (EnergyAttackEffect.isEffectActive(player)) {
            double speedMultiplier = EnergyAttackEffect.getAttackSpeedCostMultiplier(player);
            AttributeInstance attribute = player.m_21051_((Attribute)EnergyAttributes.energyAttackCostAttribute.get());
            if (attribute != null && !attribute.m_22122_().isEmpty()) {
                attribute.m_22100_(((Double)ConfigHandler.server.energyAttackCost.get()).doubleValue());
                return attribute.m_22135_() * speedMultiplier;
            }
            return (Double)ConfigHandler.server.energyAttackCost.get() * speedMultiplier;
        }
        return 0.0;
    }
}

