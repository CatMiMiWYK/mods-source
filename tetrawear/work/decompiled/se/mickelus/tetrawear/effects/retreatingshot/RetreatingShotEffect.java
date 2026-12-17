/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraftforge.event.entity.ProjectileImpactEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.event.ModularProjectileSpawnEvent
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.effects.retreatingshot;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.event.ModularProjectileSpawnEvent;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.abilities.dodge.DodgeDirection;
import se.mickelus.tetrawear.effects.retreatingshot.RetreatingShotMobEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class RetreatingShotEffect {
    public static final ItemEffect itemEffect = ItemEffect.get((String)"retreatingShot");
    private static final String slowDataKey = "tetrawear:retreating_slow";

    public static void onDodge(Player entity, DodgeDirection direction) {
        EffectData effects;
        int effectLevel;
        if (direction == DodgeDirection.back && (effectLevel = (effects = ArmorHelper.getArmorEffects((LivingEntity)entity)).getLevel((Object)itemEffect)) > 0) {
            RetreatingShotEffect.triggerEffect(entity, effectLevel, entity.m_21133_((Attribute)DodgeAttributes.dodgeStrength.get()));
        }
    }

    private static void triggerEffect(Player player, int effectLevel, double dodgeStrength) {
        int durationTicks = (int)(dodgeStrength * 2.0 * 20.0);
        player.m_7292_(new MobEffectInstance((MobEffect)RetreatingShotMobEffect.instance, durationTicks, effectLevel - 1, false, false, true));
    }

    @SubscribeEvent
    public static void onModularProjectileSpawn(ModularProjectileSpawnEvent event) {
        if (!event.getShooter().m_9236_().m_5776_() && event.getShooter().m_21124_((MobEffect)RetreatingShotMobEffect.instance) != null) {
            event.getShooter().m_21195_((MobEffect)RetreatingShotMobEffect.instance);
            short slowDuration = (short)(ArmorHelper.getArmorEffects(event.getShooter()).getEfficiency((Object)itemEffect) * 20.0f);
            if (slowDuration > 0) {
                event.getProjectileEntity().getPersistentData().m_128376_(slowDataKey, slowDuration);
            }
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Entity entity;
        short slowDuration;
        if (!event.getEntity().m_9236_().m_5776_() && event.getEntity().getPersistentData().m_128441_(slowDataKey) && (slowDuration = event.getEntity().getPersistentData().m_128448_(slowDataKey)) > 0 && event.getRayTraceResult().m_6662_() == HitResult.Type.ENTITY && (entity = ((EntityHitResult)event.getRayTraceResult()).m_82443_()) instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity)entity;
            if (livingTarget.m_20096_()) {
                livingTarget.m_20334_(0.0, 0.0, 0.0);
                livingTarget.f_19864_ = true;
            }
            livingTarget.m_7292_(new MobEffectInstance(MobEffects.f_19597_, (int)slowDuration, 8, false, true, true));
        }
    }
}

