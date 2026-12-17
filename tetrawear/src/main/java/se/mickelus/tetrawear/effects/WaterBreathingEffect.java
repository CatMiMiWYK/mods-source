/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.item.ItemStack
 *  net.neoforged.neoforge.event.TickEvent$Phase
 *  net.neoforged.neoforge.event.TickEvent$PlayerTickEvent
 *  net.neoforged.bus.api.SubscribeEvent
 *  se.mickelus.mutil.util.CastOptional
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetrawear.ArmorItemEffect;
import se.mickelus.tetrawear.item.ModularArmor;

public class WaterBreathingEffect {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().getGameTime() % 20L == 0L && !event.getEntity().isEyeInFluid(FluidTags.WATER)) {
            ItemStack itemStack = event.getEntity().getItemBySlot(EquipmentSlot.HEAD);
            if (itemStack.getItem() instanceof ModularArmor item) {
                int level = item.getEffectLevel(itemStack, ArmorItemEffect.waterBreathing);
                if (level > 0) {
                    event.getEntity().addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, level * 20, 0, false, false, true));
                }
            }
        }
    }
}

