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
 *  net.minecraft.world.item.BowItem
 *  net.minecraft.world.item.CrossbowItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.event.entity.living.LivingEntityUseItemEvent$Start
 *  net.minecraftforge.event.entity.living.LivingEntityUseItemEvent$Tick
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.items.modular.impl.bow.ModularBowItem
 *  se.mickelus.tetra.items.modular.impl.crossbow.AbstractModularCrossbowItem
 *  se.mickelus.tetra.properties.TetraAttributes
 */
package se.mickelus.tetrawear.systems.energy.effects;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.items.modular.impl.bow.ModularBowItem;
import se.mickelus.tetra.items.modular.impl.crossbow.AbstractModularCrossbowItem;
import se.mickelus.tetra.properties.TetraAttributes;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergyHelper;
import se.mickelus.tetrawear.systems.energy.EnergySystem;

public class EnergyBowEffect {
    public static final TagKey<Item> include = TagKey.m_203882_((ResourceKey)Registries.f_256913_, (ResourceLocation)new ResourceLocation("tetrawear", "energy_bow_include"));
    public static final TagKey<Item> exclude = TagKey.m_203882_((ResourceKey)Registries.f_256913_, (ResourceLocation)new ResourceLocation("tetrawear", "energy_bow_exclude"));

    @SubscribeEvent
    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (EnergyBowEffect.isBow(event.getItem()) && EnergySystem.isEffectivelyEnabled(player) && EnergyBowEffect.wouldDrain(player) && EnergyHelper.isExhausted(player)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onItemUseTick(LivingEntityUseItemEvent.Tick event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (EnergyBowEffect.isBow(event.getItem()) && EnergySystem.isEffectivelyEnabled(player)) {
                if (EnergyBowEffect.wouldDrain(player) && EnergyHelper.isExhausted(player)) {
                    event.setCanceled(true);
                } else {
                    EnergyBowEffect.drainEnergy(player);
                }
            }
        }
    }

    public static boolean isBow(ItemStack itemStack) {
        if (itemStack.m_204117_(exclude)) {
            return false;
        }
        if (itemStack.m_204117_(include)) {
            return true;
        }
        Item item = itemStack.m_41720_();
        if (item instanceof ModularBowItem || item instanceof AbstractModularCrossbowItem) {
            return true;
        }
        return (Boolean)ConfigHandler.server.energyBowIncludeAllRangedWeapons.get() != false && (item instanceof BowItem || item instanceof CrossbowItem);
    }

    private static boolean hasDrawAttribute(Player player) {
        return EnergyHelper.hasAttributeModifiers(player, (Attribute)TetraAttributes.drawStrength.get()) || EnergyHelper.hasAttributeModifiers(player, (Attribute)TetraAttributes.drawSpeed.get());
    }

    private static boolean isEnabled(Player player) {
        return switch ((EnergyConfigMode)((Object)ConfigHandler.server.energyBowEnabled.get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> EnergyBowEffect.hasDrawAttribute(player);
        };
    }

    private static boolean wouldDrain(Player player) {
        return EnergyBowEffect.isEnabled(player) && (Double)ConfigHandler.server.energyBowDrawTickCost.get() > 0.0;
    }

    private static void drainEnergy(Player player) {
        double cost = (Double)ConfigHandler.server.energyBowDrawTickCost.get();
        if (EnergyBowEffect.isEnabled(player) && cost > 0.0) {
            EnergyHelper.drain(player, EnergyHelper.costWithAttribute(player, cost, (Attribute)EnergyAttributes.energyItemUseCostAttribute.get()));
        } else if (((Boolean)ConfigHandler.server.energyBowAlwaysPreventRegen.get()).booleanValue() && EnergySystem.canUseEnergy(player)) {
            EnergyHelper.triggerCooldown(player);
        }
    }
}

