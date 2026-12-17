/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.TagKey
 *  net.minecraft.util.Mth
 *  net.minecraft.world.damagesource.DamageType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package se.mickelus.tetrawear.systems.energy.effects;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergyHelper;
import se.mickelus.tetrawear.systems.energy.EnergySystem;

public class EnergyDefensiveEffect {
    public static final TagKey<DamageType> bypassesEnergyArmor = TagKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)new ResourceLocation("tetrawear", "bypasses_energy_armor"));
    private static final UUID armorAdditionModifierIdentifier = UUID.fromString("3f393698-f624-49f6-bfb1-5d55e3a8c5b7");
    private static final UUID armorMultiplyBaseModifierIdentifier = UUID.fromString("3a2fe6c0-e3b6-4af9-9d39-ee961556d6cc");
    private static final UUID armorMultiplyTotalModifierIdentifier = UUID.fromString("74f86492-567b-47e3-b17d-1595133492c9");
    private static final UUID toughnessAdditionModifierIdentifier = UUID.fromString("91b7ae4f-fb88-4262-a631-09044561164a");
    private static final UUID toughnessMultiplyBaseModifierIdentifier = UUID.fromString("e7ed02d1-ff73-4843-857f-edbc5d26b7ae");
    private static final UUID toughnessMultiplyTotalModifierIdentifier = UUID.fromString("308efab0-fbcb-4f8f-beb1-f227ddeefe49");

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        Player player;
        LivingEntity livingEntity;
        if (!event.isCanceled() && !event.getSource().is(bypassesEnergyArmor) && (livingEntity = event.getEntity()) instanceof Player && EnergySystem.isEffectivelyEnabled(player = (Player)livingEntity)) {
            if (!player.level().isClientSide()) {
                EnergyDefensiveEffect.updateModifiers(player);
            }
            if (!EnergyHelper.isExhausted(player) && EnergyDefensiveEffect.isEffectActive(player)) {
                EnergyDefensiveEffect.drainEnergy(player, event.getAmount());
                EnergyHelper.scheduleSync(player);
            } else if (EnergyDefensiveEffect.shouldDisableEnergyRegeneration(player)) {
                EnergySystem.getOrCreate(player).triggerCooldown();
                EnergyHelper.scheduleSync(player);
            }
        }
    }

    public static void updateModifiers(Player player) {
        if (EnergySystem.isEffectivelyEnabled(player) && EnergyDefensiveEffect.isEffectActive(player) && !EnergyHelper.isExhausted(player)) {
            EnergyDefensiveEffect.syncModifiers(player, (Attribute)EnergyAttributes.energyArmorAttribute.get(), Attributes.ARMOR, "tetrawear_energy_armor_bonus", armorAdditionModifierIdentifier, armorMultiplyBaseModifierIdentifier, armorMultiplyTotalModifierIdentifier);
            EnergyDefensiveEffect.syncModifiers(player, (Attribute)EnergyAttributes.energyToughnessAttribute.get(), Attributes.ARMOR_TOUGHNESS, "tetrawear_energy_toughness_bonus", toughnessAdditionModifierIdentifier, toughnessMultiplyBaseModifierIdentifier, toughnessMultiplyTotalModifierIdentifier);
        } else {
            EnergyDefensiveEffect.removeTransientModifiers(player);
        }
    }

    private static void syncModifiers(Player player, Attribute from, Attribute to, String name, UUID additionId, UUID multiplyBaseId, UUID multiplyTotalId) {
        AttributeInstance toInstance = player.getAttribute(to);
        if (toInstance == null) {
            return;
        }
        Map groupedModifiers = Optional.ofNullable(player.getAttribute(from)).map(fromInstance -> fromInstance.getModifiers().stream().collect(Collectors.groupingBy(AttributeModifier::getOperation))).orElseGet(Collections::emptyMap);
        double additionAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADDITION, Collections.emptyList()).stream().mapToDouble(AttributeModifier::getAmount).sum();
        EnergyDefensiveEffect.applyModifier(toInstance, additionId, name, additionAmount, AttributeModifier.Operation.ADDITION);
        double multiplyBaseAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.MULTIPLY_BASE, Collections.emptyList()).stream().mapToDouble(AttributeModifier::getAmount).sum();
        EnergyDefensiveEffect.applyModifier(toInstance, multiplyBaseId, name, multiplyBaseAmount, AttributeModifier.Operation.MULTIPLY_BASE);
        double multiplyTotalAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.MULTIPLY_TOTAL, Collections.emptyList()).stream().mapToDouble(AttributeModifier::getAmount).map(amount -> amount + 1.0).reduce(1.0, (a, b) -> a * b) - 1.0;
        EnergyDefensiveEffect.applyModifier(toInstance, multiplyTotalId, name, multiplyTotalAmount, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private static void applyModifier(AttributeInstance instance, UUID id, String name, double amount, AttributeModifier.Operation operation) {
        AttributeModifier existing = instance.getModifier(id);
        if (existing != null) {
            if (existing.getAmount() == amount) {
                return;
            }
            instance.removeModifier(id);
        }
        if (amount != 0.0) {
            instance.addTransientModifier(new AttributeModifier(id, name, amount, operation));
        }
    }

    public static void removeTransientModifiers(Player player) {
        AttributeInstance toughnessInstance;
        AttributeInstance armorInstance = player.getAttribute(Attributes.ARMOR);
        if (armorInstance != null) {
            armorInstance.removeModifier(armorAdditionModifierIdentifier);
            armorInstance.removeModifier(armorMultiplyBaseModifierIdentifier);
            armorInstance.removeModifier(armorMultiplyTotalModifierIdentifier);
        }
        if ((toughnessInstance = player.getAttribute(Attributes.ARMOR_TOUGHNESS)) != null) {
            toughnessInstance.removeModifier(toughnessAdditionModifierIdentifier);
            toughnessInstance.removeModifier(toughnessMultiplyBaseModifierIdentifier);
            toughnessInstance.removeModifier(toughnessMultiplyTotalModifierIdentifier);
        }
    }

    private static void drainEnergy(Player player, double damage) {
        if (EnergyDefensiveEffect.shouldCostEnergy(player)) {
            EnergySystem.getOrCreate(player).drain(EnergyDefensiveEffect.getEnergyCost(player, damage));
        } else if (EnergyDefensiveEffect.shouldDisableEnergyRegeneration(player)) {
            EnergySystem.getOrCreate(player).triggerCooldown();
        }
    }

    private static boolean isAnyAttributePresent(Player player) {
        return Optional.ofNullable(player.getAttribute((Attribute)EnergyAttributes.energyArmorAttribute.get())).filter(attribute -> !attribute.getModifiers().isEmpty()).isPresent() || Optional.ofNullable(player.getAttribute((Attribute)EnergyAttributes.energyToughnessAttribute.get())).filter(attribute -> !attribute.getModifiers().isEmpty()).isPresent();
    }

    private static boolean isEffectActive(Player player) {
        return switch ((EnergyConfigMode)((Object)ConfigHandler.server.energyDefenceEnabled.get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> EnergyDefensiveEffect.isAnyAttributePresent(player);
        };
    }

    private static boolean shouldDisableEnergyRegeneration(Player player) {
        if (!EnergySystem.isEffectivelyEnabled(player)) {
            return false;
        }
        if (((Boolean)ConfigHandler.server.energyDefenceAlwaysPreventRegen.get()).booleanValue()) {
            return true;
        }
        return EnergyDefensiveEffect.getEnergyCost(player, 1.0) > 0.0 && EnergyDefensiveEffect.isEffectActive(player);
    }

    private static boolean shouldCostEnergy(Player player) {
        return EnergySystem.isEffectivelyEnabled(player) && EnergyDefensiveEffect.getEnergyCost(player, 1.0) > 0.0 && EnergyDefensiveEffect.isEffectActive(player);
    }

    private static double getEnergyCost(Player player, double damage) {
        if (EnergyDefensiveEffect.isEffectActive(player)) {
            return Optional.ofNullable(player.getAttribute((Attribute)EnergyAttributes.energyDefenceCostAttribute.get())).filter(attribute -> !attribute.getModifiers().isEmpty()).map(AttributeInstance::getValue).orElse(1.0) * Mth.clamp((double)((Double)ConfigHandler.server.energyDefenceCostFactor.get() * damage), (double)((Double)ConfigHandler.server.energyDefenceMinCost.get()), (double)((Double)ConfigHandler.server.energyDefenceMaxCost.get()));
        }
        return 0.0;
    }
}

