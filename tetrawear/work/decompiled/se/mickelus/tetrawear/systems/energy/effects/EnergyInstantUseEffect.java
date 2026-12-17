/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.common.ForgeConfigSpec$EnumValue
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteract
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteractSpecific
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickItem
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package se.mickelus.tetrawear.systems.energy.effects;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergyHelper;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.effects.EnergyAttackEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyBlockEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyBowEffect;

public class EnergyInstantUseEffect {
    public static final String schedulerKey = "TW_energy_instant_use_modifier_removal_";
    public static final TagKey<Item> include = TagKey.m_203882_((ResourceKey)Registries.f_256913_, (ResourceLocation)new ResourceLocation("tetrawear", "energy_instant_use_include"));
    public static final TagKey<Item> exclude = TagKey.m_203882_((ResourceKey)Registries.f_256913_, (ResourceLocation)new ResourceLocation("tetrawear", "energy_instant_use_exclude"));

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        EnergyInstantUseEffect.onInstantUse((PlayerInteractEvent)event, Target.UNTARGETED);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        EnergyInstantUseEffect.onInstantUse((PlayerInteractEvent)event, Target.BLOCK);
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        EnergyInstantUseEffect.onInstantUse((PlayerInteractEvent)event, Target.ENTITY);
    }

    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        EnergyInstantUseEffect.onInstantUse((PlayerInteractEvent)event, Target.ENTITY);
    }

    public static void onInstantUse(PlayerInteractEvent event, Target target) {
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        if (EnergySystem.isEffectivelyEnabled(player) && EnergyInstantUseEffect.isCorrectEffectHandler(itemStack) && EnergyInstantUseEffect.affectsPlayer(player, itemStack, target) && (Double)ConfigHandler.server.energyInstantUseCost.get() > 0.0 && EnergyInstantUseEffect.affectsItem(itemStack)) {
            if (EnergyHelper.isExhausted(player)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            } else if (!player.m_9236_().m_5776_()) {
                EnergyAttackEffect.removeTransientModifiers(player);
                EnergyAttackEffect.transferModifiers(player);
                TetraWearMod.serverScheduler.schedule(schedulerKey + player.m_20148_(), 0, () -> EnergyAttackEffect.removeTransientModifiers(player));
            }
        }
    }

    public static void onSuccessfulUse(Player player, ItemStack itemStack, InteractionResult result, Target target) {
        if (EnergySystem.isEffectivelyEnabled(player) && EnergyInstantUseEffect.isCorrectEffectHandler(itemStack) && EnergyInstantUseEffect.isSuccessfulResult(result) && !player.m_6117_()) {
            if (EnergyInstantUseEffect.affectsPlayer(player, itemStack, target) && EnergyInstantUseEffect.affectsItem(itemStack) && (Double)ConfigHandler.server.energyInstantUseCost.get() > 0.0) {
                EnergyHelper.drain(player, EnergyHelper.costWithAttribute(player, (Double)ConfigHandler.server.energyInstantUseCost.get(), (Attribute)EnergyAttributes.energyItemUseCostAttribute.get()));
            } else if (((Boolean)ConfigHandler.server.energyInstantUseAlwaysPreventRegen.get()).booleanValue()) {
                EnergyHelper.triggerCooldown(player);
            }
        }
    }

    private static boolean isCorrectEffectHandler(ItemStack itemStack) {
        return !EnergyBowEffect.isBow(itemStack) && !EnergyBlockEffect.isBlockingItem(itemStack);
    }

    private static boolean affectsItem(ItemStack itemStack) {
        return EnergyHelper.resolveByTag(itemStack, include, exclude, (Boolean)ConfigHandler.server.energyInstantUseIncludeAllItems.get());
    }

    private static boolean affectsPlayer(Player player, ItemStack itemStack, Target target) {
        return switch ((EnergyConfigMode)((Object)EnergyInstantUseEffect.configForTarget(target).get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> EnergyHelper.hasAttributeModifiers(player, (Attribute)EnergyAttributes.energyAttackDamageAttribute.get()) && EnergyHelper.itemHasAttribute(itemStack, Attributes.f_22281_);
        };
    }

    private static ForgeConfigSpec.EnumValue<EnergyConfigMode> configForTarget(Target target) {
        return switch (target) {
            default -> throw new IncompatibleClassChangeError();
            case Target.BLOCK -> ConfigHandler.server.energyInstantUseBlockEnabled;
            case Target.ENTITY -> ConfigHandler.server.energyInstantUseEntityEnabled;
            case Target.UNTARGETED -> ConfigHandler.server.energyInstantUseUntargetedEnabled;
        };
    }

    private static boolean isSuccessfulResult(InteractionResult result) {
        return result == InteractionResult.SUCCESS || result == InteractionResult.CONSUME || result == InteractionResult.CONSUME_PARTIAL;
    }

    public static enum Target {
        BLOCK,
        ENTITY,
        UNTARGETED;

    }
}

