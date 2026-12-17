/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.mutil.util.CastOptional
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.mutil.util.CastOptional;
import se.mickelus.tetrawear.ArmorItemEffect;
import se.mickelus.tetrawear.item.ModularArmor;

public class WaterBreathingEffect {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player.m_9236_().m_46467_() % 20L == 0L && !event.player.m_204029_(FluidTags.f_13131_)) {
            ItemStack itemStack = event.player.m_6844_(EquipmentSlot.HEAD);
            CastOptional.cast((Object)itemStack.m_41720_(), ModularArmor.class).map(item -> item.getEffectLevel(itemStack, ArmorItemEffect.waterBreathing)).filter(level -> level > 0).ifPresent(level -> event.player.m_7292_(new MobEffectInstance(MobEffects.f_19608_, level * 20, 0, false, false, true)));
        }
    }
}

