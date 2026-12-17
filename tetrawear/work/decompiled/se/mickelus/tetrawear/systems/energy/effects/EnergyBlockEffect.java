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
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.common.ToolActions
 *  net.minecraftforge.event.entity.living.LivingEntityUseItemEvent$Start
 *  net.minecraftforge.event.entity.living.LivingEntityUseItemEvent$Tick
 *  net.minecraftforge.event.entity.living.ShieldBlockEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package se.mickelus.tetrawear.systems.energy.effects;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyHelper;
import se.mickelus.tetrawear.systems.energy.EnergySystem;

public class EnergyBlockEffect {
    public static final TagKey<Item> include = TagKey.m_203882_((ResourceKey)Registries.f_256913_, (ResourceLocation)new ResourceLocation("tetrawear", "energy_shield_include"));
    public static final TagKey<Item> exclude = TagKey.m_203882_((ResourceKey)Registries.f_256913_, (ResourceLocation)new ResourceLocation("tetrawear", "energy_shield_exclude"));

    @SubscribeEvent
    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (EnergyBlockEffect.isBlockingItem(event.getItem()) && EnergySystem.isEffectivelyEnabled(player) && EnergyBlockEffect.wouldDrain() && EnergyHelper.isExhausted(player)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onItemUseTick(LivingEntityUseItemEvent.Tick event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (EnergyBlockEffect.isBlockingItem(event.getItem()) && EnergySystem.isEffectivelyEnabled(player)) {
                double cost = (Double)ConfigHandler.server.energyShieldTickCost.get();
                if (EnergyBlockEffect.wouldDrain() && EnergyHelper.isExhausted(player)) {
                    event.setCanceled(true);
                } else if (cost > 0.0) {
                    EnergyHelper.drain(player, EnergyHelper.costWithAttribute(player, cost, (Attribute)EnergyAttributes.energyItemUseCostAttribute.get()));
                } else if (((Boolean)ConfigHandler.server.energyShieldAlwaysPreventRegen.get()).booleanValue() && EnergySystem.canUseEnergy(player)) {
                    EnergyHelper.triggerCooldown(player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        Player player;
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player && EnergyBlockEffect.isBlockingItem((player = (Player)livingEntity).m_21211_()) && EnergySystem.isEffectivelyEnabled(player)) {
            double cost = (Double)ConfigHandler.server.energyShieldBlockCostFlat.get() + (Double)ConfigHandler.server.energyShieldBlockCostFactor.get() * (double)event.getBlockedDamage();
            EnergyHelper.drain(player, EnergyHelper.costWithAttribute(player, cost, (Attribute)EnergyAttributes.energyItemUseCostAttribute.get()));
        }
    }

    public static boolean isBlockingItem(ItemStack itemStack) {
        return itemStack.canPerformAction(ToolActions.SHIELD_BLOCK) && EnergyHelper.resolveByTag(itemStack, include, exclude, (Boolean)ConfigHandler.server.energyShieldIncludeAllItems.get());
    }

    private static boolean wouldDrain() {
        return (Double)ConfigHandler.server.energyShieldTickCost.get() > 0.0 || (Double)ConfigHandler.server.energyShieldBlockCostFactor.get() > 0.0 || (Double)ConfigHandler.server.energyShieldBlockCostFlat.get() > 0.0;
    }
}

