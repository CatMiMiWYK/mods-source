/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraftforge.event.entity.player.PlayerEvent$BreakSpeed
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.util.ArmorHelper;

public class HarvestSpeedEffect {
    public static final ItemEffect effect = ItemEffect.get((String)"harvestSpeed");

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        EffectData effects = ArmorHelper.getArmorEffects((LivingEntity)event.getEntity());
        if (effects.contains((Object)effect)) {
            event.setNewSpeed(event.getNewSpeed() * Math.max(0.0f, 1.0f + (float)effects.getLevel((Object)effect) / 100.0f));
        }
    }
}

