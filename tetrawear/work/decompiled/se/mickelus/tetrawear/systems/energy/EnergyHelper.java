/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package se.mickelus.tetrawear.systems.energy;

import java.util.Optional;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.PlayerEnergy;

public class EnergyHelper {
    public static final String schedulerKey = "TW_energy_sync_";

    public static boolean resolveByTag(ItemStack itemStack, TagKey<Item> include, TagKey<Item> exclude, boolean includeAll) {
        return includeAll ? !itemStack.m_204117_(exclude) : itemStack.m_204117_(include);
    }

    public static boolean hasAttributeModifiers(Player player, Attribute attribute) {
        AttributeInstance instance = player.m_21051_(attribute);
        return instance != null && !instance.m_22122_().isEmpty();
    }

    public static boolean itemHasAttribute(ItemStack itemStack, Attribute attribute) {
        return itemStack.m_41638_(EquipmentSlot.MAINHAND).containsKey((Object)attribute);
    }

    public static double costWithAttribute(Player player, double baseCost, Attribute costAttribute) {
        AttributeInstance instance = player.m_21051_(costAttribute);
        if (instance != null && !instance.m_22122_().isEmpty()) {
            return instance.m_22135_() * baseCost;
        }
        return baseCost;
    }

    public static void drain(Player player, double cost) {
        if (cost > 0.0 && EnergySystem.canUseEnergy(player)) {
            EnergySystem.getOrCreate(player).drain(cost);
        }
    }

    public static boolean isExhausted(Player player) {
        PlayerEnergy energy = EnergySystem.get(player);
        return energy != null && energy.exhausted;
    }

    public static void triggerCooldown(Player player) {
        Optional.ofNullable(EnergySystem.get(player)).ifPresent(PlayerEnergy::triggerCooldown);
    }

    public static void scheduleSync(Player player) {
        if (!player.m_9236_().m_5776_()) {
            TetraWearMod.serverScheduler.schedule(schedulerKey + player.m_20148_(), 0, () -> Optional.ofNullable(EnergySystem.get(player)).ifPresent(PlayerEnergy::syncToClient));
        }
    }
}

