package se.mickelus.tetrawear.systems.energy;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetrawear.TetraWearMod;

public class EnergyHelper {
    public static final String schedulerKey = "TW_energy_sync_";

    public static boolean resolveByTag(ItemStack itemStack, TagKey<Item> include, TagKey<Item> exclude, boolean includeAll) {
        return includeAll ? !itemStack.is(exclude) : itemStack.is(include);
    }

    public static boolean hasAttributeModifiers(Player player, Holder<Attribute> attribute) {
        AttributeInstance instance = player.getAttribute(attribute);
        return instance != null && !instance.getModifiers().isEmpty();
    }

    public static boolean itemHasAttribute(ItemStack itemStack, Holder<Attribute> attribute) {
        boolean[] present = {false};
        itemStack.forEachModifier(EquipmentSlot.MAINHAND, (holder, modifier) -> {
            if (holder.equals(attribute)) {
                present[0] = true;
            }
        });
        return present[0];
    }

    public static double costWithAttribute(Player player, double baseCost, Holder<Attribute> costAttribute) {
        AttributeInstance instance = player.getAttribute(costAttribute);
        if (instance != null && !instance.getModifiers().isEmpty()) {
            return instance.getValue() * baseCost;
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
        if (!player.level().isClientSide()) {
            TetraWearMod.serverScheduler.schedule(schedulerKey + player.getUUID(), 0, () -> Optional.ofNullable(EnergySystem.get(player)).ifPresent(PlayerEnergy::syncToClient));
        }
    }
}
