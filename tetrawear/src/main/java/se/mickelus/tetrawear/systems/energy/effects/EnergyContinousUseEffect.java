/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent
 *  net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent$Finish
 *  net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent$Start
 *  net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent$Stop
 *  net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent$Tick
 *  net.neoforged.bus.api.SubscribeEvent
 */
package se.mickelus.tetrawear.systems.energy.effects;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergyHelper;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.effects.EnergyAttackEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyBlockEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyBowEffect;

public class EnergyContinousUseEffect {
    public static final TagKey<Item> include = TagKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_continuous_use_include"));
    public static final TagKey<Item> exclude = TagKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)ResourceLocation.fromNamespaceAndPath("tetrawear", "energy_continuous_use_exclude"));

    @SubscribeEvent
    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (EnergyContinousUseEffect.isCorrectEffectHandler(event.getItem()) && EnergyContinousUseEffect.affectsItem((LivingEntity)player, event.getItem()) && EnergySystem.isEffectivelyEnabled(player) && EnergyContinousUseEffect.affectsPlayer(player, event.getItem()) && EnergyContinousUseEffect.wouldDrain()) {
                if (EnergyHelper.isExhausted(player)) {
                    event.setCanceled(true);
                } else if (!player.level().isClientSide()) {
                    EnergyAttackEffect.removeTransientModifiers(player);
                    EnergyAttackEffect.transferModifiers(player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemUseTick(LivingEntityUseItemEvent.Tick event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (EnergyContinousUseEffect.isCorrectEffectHandler(event.getItem()) && EnergySystem.isEffectivelyEnabled(player)) {
                if (EnergyContinousUseEffect.affectsPlayer(player, event.getItem()) && EnergyContinousUseEffect.affectsItem((LivingEntity)player, event.getItem()) && EnergyContinousUseEffect.wouldDrain()) {
                    if (EnergyHelper.isExhausted(player)) {
                        event.setCanceled(true);
                        EnergyAttackEffect.removeTransientModifiers(player);
                    } else {
                        EnergyContinousUseEffect.drainEnergy(player);
                    }
                } else if (((Boolean)ConfigHandler.server.energyContinuousUseAlwaysPreventRegen.get()).booleanValue()) {
                    EnergyHelper.triggerCooldown(player);
                }
            }
        }
    }

    private static void onItemUseEnd(LivingEntityUseItemEvent event) {
        Player player;
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player && EnergyContinousUseEffect.affectsItem((LivingEntity)(player = (Player)livingEntity), event.getItem()) && EnergySystem.isEffectivelyEnabled(player) && !player.level().isClientSide()) {
            EnergyAttackEffect.removeTransientModifiers(player);
        }
    }

    @SubscribeEvent
    public static void onItemUseStop(LivingEntityUseItemEvent.Stop event) {
        EnergyContinousUseEffect.onItemUseEnd((LivingEntityUseItemEvent)event);
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        EnergyContinousUseEffect.onItemUseEnd((LivingEntityUseItemEvent)event);
    }

    private static boolean isCorrectEffectHandler(ItemStack itemStack) {
        return !EnergyBowEffect.isBow(itemStack) && !EnergyBlockEffect.isBlockingItem(itemStack);
    }

    private static boolean affectsItem(LivingEntity entity, ItemStack itemStack) {
        return itemStack.getFoodProperties(entity) == null && EnergyHelper.resolveByTag(itemStack, include, exclude, (Boolean)ConfigHandler.server.energyContinuousUseIncludeAllItems.get());
    }

    private static boolean affectsPlayer(Player player, ItemStack itemStack) {
        return switch ((EnergyConfigMode)((Object)ConfigHandler.server.energyContinuousUseEnabled.get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> EnergyHelper.hasAttributeModifiers(player, EnergyAttributes.energyAttackDamageAttribute) && EnergyHelper.itemHasAttribute(itemStack, Attributes.ATTACK_DAMAGE);
        };
    }

    private static boolean wouldDrain() {
        return (Double)ConfigHandler.server.energyContinuousUseTickCost.get() > 0.0;
    }

    private static void drainEnergy(Player player) {
        EnergyHelper.drain(player, EnergyHelper.costWithAttribute(player, (Double)ConfigHandler.server.energyContinuousUseTickCost.get(), EnergyAttributes.energyItemUseCostAttribute));
    }
}

