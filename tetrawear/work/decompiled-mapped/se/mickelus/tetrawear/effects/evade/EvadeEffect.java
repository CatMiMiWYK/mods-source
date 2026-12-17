/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.effects.evade;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.effects.evade.EvadeMobEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class EvadeEffect {
    public static final ItemEffect itemEffect = ItemEffect.get((String)"evade");

    public static void onDodge(Player entity) {
        EffectData effects = ArmorHelper.getArmorEffects((LivingEntity)entity);
        int effectLevel = effects.getLevel((Object)itemEffect);
        if (effectLevel > 0) {
            EvadeEffect.triggerEffect(entity, effectLevel, entity.getAttributeValue((Attribute)DodgeAttributes.dodgeStrength.get()));
        }
    }

    private static void triggerEffect(Player player, int effectLevel, double dodgeStrength) {
        int durationTicks = (int)(dodgeStrength * 2.0 * 20.0);
        player.addEffect(new MobEffectInstance((MobEffect)EvadeMobEffect.instance, durationTicks, effectLevel - 1, false, false, true));
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        MobEffectInstance current;
        if (!event.getEntity().level().isClientSide() && (current = event.getEntity().getEffect((MobEffect)EvadeMobEffect.instance)) != null) {
            event.setCanceled(true);
            event.getEntity().removeEffect((MobEffect)EvadeMobEffect.instance);
            if (current.getAmplifier() > 0) {
                event.getEntity().addEffect(new MobEffectInstance((MobEffect)EvadeMobEffect.instance, current.getDuration(), current.getAmplifier() - 1, false, false, true));
            }
        }
    }
}

