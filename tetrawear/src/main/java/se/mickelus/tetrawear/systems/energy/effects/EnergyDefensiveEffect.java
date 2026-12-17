package se.mickelus.tetrawear.systems.energy.effects;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergyHelper;
import se.mickelus.tetrawear.systems.energy.EnergySystem;

public class EnergyDefensiveEffect {
    public static final TagKey<DamageType> bypassesEnergyArmor = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tetrawear", "bypasses_energy_armor"));
    private static final ResourceLocation armorAdditionModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_armor_add");
    private static final ResourceLocation armorMultiplyBaseModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_armor_base");
    private static final ResourceLocation armorMultiplyTotalModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_armor_total");
    private static final ResourceLocation toughnessAdditionModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_toughness_add");
    private static final ResourceLocation toughnessMultiplyBaseModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_toughness_base");
    private static final ResourceLocation toughnessMultiplyTotalModifierIdentifier = ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_toughness_total");

    @SubscribeEvent
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        if (!event.isCanceled() && !event.getSource().is(bypassesEnergyArmor) && event.getEntity() instanceof Player player && EnergySystem.isEffectivelyEnabled(player)) {
            if (!player.level().isClientSide()) {
                updateModifiers(player);
            }
            if (!EnergyHelper.isExhausted(player) && isEffectActive(player)) {
                drainEnergy(player, event.getAmount());
                EnergyHelper.scheduleSync(player);
            } else if (shouldDisableEnergyRegeneration(player)) {
                EnergySystem.getOrCreate(player).triggerCooldown();
                EnergyHelper.scheduleSync(player);
            }
        }
    }

    public static void updateModifiers(Player player) {
        if (EnergySystem.isEffectivelyEnabled(player) && isEffectActive(player) && !EnergyHelper.isExhausted(player)) {
            syncModifiers(player, EnergyAttributes.energyArmorAttribute, Attributes.ARMOR, armorAdditionModifierIdentifier, armorMultiplyBaseModifierIdentifier, armorMultiplyTotalModifierIdentifier);
            syncModifiers(player, EnergyAttributes.energyToughnessAttribute, Attributes.ARMOR_TOUGHNESS, toughnessAdditionModifierIdentifier, toughnessMultiplyBaseModifierIdentifier, toughnessMultiplyTotalModifierIdentifier);
        } else {
            removeTransientModifiers(player);
        }
    }

    private static void syncModifiers(Player player, Holder<Attribute> from, Holder<Attribute> to, ResourceLocation additionId, ResourceLocation multiplyBaseId, ResourceLocation multiplyTotalId) {
        AttributeInstance toInstance = player.getAttribute(to);
        if (toInstance == null) {
            return;
        }
        Map<AttributeModifier.Operation, List<AttributeModifier>> groupedModifiers = Optional.ofNullable(player.getAttribute(from)).map(fromInstance -> fromInstance.getModifiers().stream().collect(Collectors.groupingBy(AttributeModifier::operation))).orElseGet(Collections::emptyMap);
        double additionAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADD_VALUE, Collections.emptyList()).stream().mapToDouble(AttributeModifier::amount).sum();
        applyModifier(toInstance, additionId, additionAmount, AttributeModifier.Operation.ADD_VALUE);
        double multiplyBaseAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADD_MULTIPLIED_BASE, Collections.emptyList()).stream().mapToDouble(AttributeModifier::amount).sum();
        applyModifier(toInstance, multiplyBaseId, multiplyBaseAmount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        double multiplyTotalAmount = groupedModifiers.getOrDefault(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, Collections.emptyList()).stream().mapToDouble(AttributeModifier::amount).map(amount -> amount + 1.0).reduce(1.0, (a, b) -> a * b) - 1.0;
        applyModifier(toInstance, multiplyTotalId, multiplyTotalAmount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void applyModifier(AttributeInstance instance, ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        AttributeModifier existing = instance.getModifier(id);
        if (existing != null) {
            if (existing.amount() == amount) {
                return;
            }
            instance.removeModifier(id);
        }
        if (amount != 0.0) {
            instance.addTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    public static void removeTransientModifiers(Player player) {
        AttributeInstance armorInstance = player.getAttribute(Attributes.ARMOR);
        if (armorInstance != null) {
            armorInstance.removeModifier(armorAdditionModifierIdentifier);
            armorInstance.removeModifier(armorMultiplyBaseModifierIdentifier);
            armorInstance.removeModifier(armorMultiplyTotalModifierIdentifier);
        }
        AttributeInstance toughnessInstance = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (toughnessInstance != null) {
            toughnessInstance.removeModifier(toughnessAdditionModifierIdentifier);
            toughnessInstance.removeModifier(toughnessMultiplyBaseModifierIdentifier);
            toughnessInstance.removeModifier(toughnessMultiplyTotalModifierIdentifier);
        }
    }

    private static void drainEnergy(Player player, double damage) {
        if (shouldCostEnergy(player)) {
            EnergySystem.getOrCreate(player).drain(getEnergyCost(player, damage));
        } else if (shouldDisableEnergyRegeneration(player)) {
            EnergySystem.getOrCreate(player).triggerCooldown();
        }
    }

    private static boolean isAnyAttributePresent(Player player) {
        return EnergyHelper.hasAttributeModifiers(player, EnergyAttributes.energyArmorAttribute) || EnergyHelper.hasAttributeModifiers(player, EnergyAttributes.energyToughnessAttribute);
    }

    private static boolean isEffectActive(Player player) {
        return switch (ConfigHandler.server.energyDefenceEnabled.get()) {
            case ON -> true;
            case OFF -> false;
            case REQUIRES_ATTRIBUTE -> isAnyAttributePresent(player);
        };
    }

    private static boolean shouldDisableEnergyRegeneration(Player player) {
        if (!EnergySystem.isEffectivelyEnabled(player)) {
            return false;
        }
        if (ConfigHandler.server.energyDefenceAlwaysPreventRegen.get()) {
            return true;
        }
        return getEnergyCost(player, 1.0) > 0.0 && isEffectActive(player);
    }

    private static boolean shouldCostEnergy(Player player) {
        return EnergySystem.isEffectivelyEnabled(player) && getEnergyCost(player, 1.0) > 0.0 && isEffectActive(player);
    }

    private static double getEnergyCost(Player player, double damage) {
        if (isEffectActive(player)) {
            return Optional.ofNullable(player.getAttribute(EnergyAttributes.energyDefenceCostAttribute)).filter(attribute -> !attribute.getModifiers().isEmpty()).map(AttributeInstance::getValue).orElse(1.0) * Mth.clamp(ConfigHandler.server.energyDefenceCostFactor.get() * damage, ConfigHandler.server.energyDefenceMinCost.get(), ConfigHandler.server.energyDefenceMaxCost.get());
        }
        return 0.0;
    }
}
