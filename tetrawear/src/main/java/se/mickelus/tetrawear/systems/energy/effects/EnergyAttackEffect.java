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
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 *  net.neoforged.neoforge.client.event.InputEvent$InteractionKeyMappingTriggered
 *  net.neoforged.neoforge.event.entity.player.AttackEntityEvent
 *  net.neoforged.bus.api.EventPriority
 *  net.neoforged.bus.api.SubscribeEvent
 *  se.mickelus.mutil.network.AbstractPacket
 *  se.mickelus.mutil.network.PacketHandler
 */
package se.mickelus.tetrawear.systems.energy.effects;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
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
    private static final ResourceLocation additionModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_attack_add");
    private static final ResourceLocation multiplyBaseModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_attack_base");
    private static final ResourceLocation multiplyTotalModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_attack_total");
    private static final ResourceLocation exhaustedModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_attack_exhausted");

    public static void init(PacketHandler packetHandler) {
    }

    @OnlyIn(value=Dist.CLIENT)
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.isAttack() && !event.isCanceled() && (mc.hitResult == null || HitResult.Type.MISS.equals((Object)mc.hitResult.getType())) && EnergySystem.isEffectivelyEnabled((Player)mc.player) && EnergySystem.canUseEnergy((Player)mc.player)) {
            if (EnergyAttackEffect.shouldMissCostEnergy((Player)mc.player)) {
                TetraWearMod.packetHandler.sendToServer((AbstractPacket)new MissedSwingDrainEnergyPacket(false));
                EnergyAttackEffect.drainEnergy((Player)mc.player);
            } else if (EnergyAttackEffect.shouldDisableEnergyRegeneration((Player)mc.player)) {
                TetraWearMod.packetHandler.sendToServer((AbstractPacket)new MissedSwingDrainEnergyPacket(true));
                EnergySystem.getOrCreate((Player)mc.player).triggerCooldown();
            }
        }
    }

    @SubscribeEvent
    public static void onAttackEntityEvent(AttackEntityEvent event) {
        Player attacker = event.getEntity();
        if (!EnergySystem.isEffectivelyEnabled(attacker)) {
            return;
        }
        if (!event.getEntity().level().isClientSide()) {
            EnergyAttackEffect.removeTransientModifiers(attacker);
            PlayerEnergy energy = EnergySystem.get(attacker);
            if (energy != null && energy.exhausted) {
                EnergyAttackEffect.applyExhaustionPenalty(attacker);
                TetraWearMod.serverScheduler.schedule(schedulerKey + attacker.getUUID(), 0, () -> EnergyAttackEffect.removeTransientModifiers(attacker));
            } else if (EnergyAttackEffect.isEffectActive(attacker) && EnergySystem.canUseEnergy(attacker)) {
                EnergyAttackEffect.transferModifiers(attacker);
                TetraWearMod.serverScheduler.schedule(schedulerKey + attacker.getUUID(), 0, () -> EnergyAttackEffect.removeTransientModifiers(attacker));
                EnergyAttackEffect.drainEnergy(attacker);
            }
        } else if (EnergyAttackEffect.isEffectActive(attacker) && EnergySystem.canUseEnergy(attacker)) {
            EnergyAttackEffect.drainEnergy(attacker);
        }
    }

    public static void applyExhaustionPenalty(Player player) {
        AttributeInstance damageAttribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        double exhaustMultiplier = (Double)ConfigHandler.server.exhaustAttackMultiplier.get() - 1.0;
        if (exhaustMultiplier != 0.0) {
            damageAttribute.addTransientModifier(new AttributeModifier(exhaustedModifierIdentifier, exhaustMultiplier, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    public static void transferModifiers(Player player) {
        AttributeInstance energyDamageAttribute = player.getAttribute(EnergyAttributes.energyAttackDamageAttribute);
        AttributeInstance damageAttribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (energyDamageAttribute != null && !energyDamageAttribute.getModifiers().isEmpty()) {
            double multiplyTotalAmount;
            double multiplyBaseAmount;
            Map<AttributeModifier.Operation, List<AttributeModifier>> groupedModifiers = energyDamageAttribute.getModifiers().stream().collect(Collectors.groupingBy(AttributeModifier::operation));
            double additionAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADD_VALUE, Collections.emptyList()).stream().mapToDouble(AttributeModifier::amount).sum();
            if (additionAmount != 0.0) {
                damageAttribute.addTransientModifier(new AttributeModifier(additionModifierIdentifier, additionAmount, AttributeModifier.Operation.ADD_VALUE));
            }
            if ((multiplyBaseAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADD_MULTIPLIED_BASE, Collections.emptyList()).stream().mapToDouble(AttributeModifier::amount).sum()) != 0.0) {
                damageAttribute.addTransientModifier(new AttributeModifier(multiplyBaseModifierIdentifier, multiplyBaseAmount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
            if ((multiplyTotalAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, Collections.emptyList()).stream().mapToDouble(AttributeModifier::amount).map(amount -> amount + 1.0).reduce(1.0, (a, b) -> a * b) * (Double)ConfigHandler.server.energyAttackMultiplier.get() - 1.0) != 0.0) {
                damageAttribute.addTransientModifier(new AttributeModifier(multiplyTotalModifierIdentifier, multiplyTotalAmount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        } else if (ConfigHandler.server.energyAttackEnabled.get() == EnergyConfigMode.ON) {
            damageAttribute.addTransientModifier(new AttributeModifier(multiplyTotalModifierIdentifier, (Double)ConfigHandler.server.energyAttackMultiplier.get() - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    public static void removeTransientModifiers(Player player) {
        AttributeInstance attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        attribute.removeModifier(additionModifierIdentifier);
        attribute.removeModifier(multiplyBaseModifierIdentifier);
        attribute.removeModifier(multiplyTotalModifierIdentifier);
        attribute.removeModifier(exhaustedModifierIdentifier);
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
                AttributeInstance attribute = player.getAttribute(EnergyAttributes.energyAttackDamageAttribute);
                if (attribute != null && !attribute.getModifiers().isEmpty()) {
                    yield true;
                }
                yield false;
            }
        };
    }

    static boolean shouldDisableEnergyRegeneration(Player player) {
        if (!EnergySystem.isEffectivelyEnabled(player)) {
            return false;
        }
        if (((Boolean)ConfigHandler.server.energyAttackAlwaysPreventRegen.get()).booleanValue()) {
            return true;
        }
        return EnergyAttackEffect.getEnergyCost(player) > 0.0 && EnergyAttackEffect.isEffectActive(player);
    }

    static boolean shouldMissCostEnergy(Player player) {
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
        return Mth.clampedMap((double)player.getAttributeValue(Attributes.ATTACK_SPEED), (double)0.0, (double)4.0, (double)((Double)ConfigHandler.server.energyAttackSpeedCostMultiplier.get()), (double)1.0);
    }

    private static double getEnergyCost(Player player) {
        if (EnergyAttackEffect.isEffectActive(player)) {
            double speedMultiplier = EnergyAttackEffect.getAttackSpeedCostMultiplier(player);
            AttributeInstance attribute = player.getAttribute(EnergyAttributes.energyAttackCostAttribute);
            if (attribute != null && !attribute.getModifiers().isEmpty()) {
                attribute.setBaseValue(((Double)ConfigHandler.server.energyAttackCost.get()).doubleValue());
                return attribute.getValue() * speedMultiplier;
            }
            return (Double)ConfigHandler.server.energyAttackCost.get() * speedMultiplier;
        }
        return 0.0;
    }
}

