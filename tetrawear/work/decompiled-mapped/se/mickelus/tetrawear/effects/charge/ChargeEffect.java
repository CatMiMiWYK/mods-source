/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.entity.player.AttackEntityEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.effects.charge;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.abilities.dodge.DodgeDirection;
import se.mickelus.tetrawear.effects.charge.ChargeDamageMobEffect;
import se.mickelus.tetrawear.effects.charge.ChargeKnockbackMobEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class ChargeEffect {
    public static final ItemEffect itemEffect = ItemEffect.get((String)"charge");

    public static void onDodge(Player entity, DodgeDirection direction) {
        if (direction == DodgeDirection.front) {
            EffectData effects = ArmorHelper.getArmorEffects((LivingEntity)entity);
            ChargeEffect.triggerEffect(entity, effects.getLevel((Object)itemEffect), (int)effects.getEfficiency((Object)itemEffect), entity.getAttributeValue((Attribute)DodgeAttributes.dodgeStrength.get()));
        }
    }

    private static void triggerEffect(Player player, int damageAmplifier, int knockbackAmplifier, double dodgeStrength) {
        int durationTicks = (int)(dodgeStrength * 2.0 * 20.0);
        if (damageAmplifier > 0) {
            player.addEffect(new MobEffectInstance((MobEffect)ChargeDamageMobEffect.instance, durationTicks, damageAmplifier - 1, false, false, true));
        }
        if (knockbackAmplifier > 0) {
            player.addEffect(new MobEffectInstance((MobEffect)ChargeKnockbackMobEffect.instance, durationTicks, knockbackAmplifier - 1, false, false, false));
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            if (event.getEntity().getEffect((MobEffect)ChargeDamageMobEffect.instance) != null) {
                TetraWearMod.serverScheduler.schedule(0, () -> event.getEntity().removeEffect((MobEffect)ChargeDamageMobEffect.instance));
            }
            if (event.getEntity().getEffect((MobEffect)ChargeKnockbackMobEffect.instance) != null) {
                TetraWearMod.serverScheduler.schedule(0, () -> event.getEntity().removeEffect((MobEffect)ChargeKnockbackMobEffect.instance));
            }
        }
    }
}

