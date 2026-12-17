/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.DustParticleOptions
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.effects.shadowstep;

import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.effects.shadowstep.ShadowstepMobEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class ShadowstepEffect {
    public static final ItemEffect itemEffect = ItemEffect.get((String)"shadowstep");
    public static final Vector3f particleColor = Vec3.fromRGB24((int)7621375).toVector3f();

    public static void onDodge(Player entity) {
        EffectData effects = ArmorHelper.getArmorEffects((LivingEntity)entity);
        int effectLevel = effects.getLevel((Object)itemEffect);
        if (effectLevel > 0) {
            ShadowstepEffect.triggerEffect(entity, effectLevel, effects.getEfficiency((Object)itemEffect), entity.getAttributeValue((Attribute)DodgeAttributes.dodgeStrength.get()));
        }
    }

    private static void triggerEffect(Player player, int effectLevel, float effectEfficiency, double dodgeStrength) {
        int durationTicks = (int)(dodgeStrength * 3.0 * 20.0);
        player.addEffect(new MobEffectInstance((MobEffect)ShadowstepMobEffect.instance, durationTicks, effectLevel - 1, false, false, true));
        for (int i = 0; i < (int)effectEfficiency; ++i) {
            ShadowstepEffect.disengageAttacker(player);
        }
        if (!player.level().isClientSide()) {
            ShadowstepEffect.spawnPlayerParticles((ServerLevel)player.level(), player.getX(), player.getY() + (double)(player.getBbHeight() / 2.0f), player.getZ());
        }
    }

    private static void disengageAttacker(Player player) {
        List nearbyAttackers;
        if (!player.level().isClientSide() && !(nearbyAttackers = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), other -> player.equals((Object)other.getTarget()))).isEmpty()) {
            Mob attacker = (Mob)nearbyAttackers.get(player.getRandom().nextInt(nearbyAttackers.size()));
            attacker.setTarget(null);
            ShadowstepEffect.spawnAttackerParticles((ServerLevel)attacker.level(), attacker.getX(), attacker.getY() + (double)(attacker.getEyeHeight() * 0.8f), attacker.getZ());
        }
    }

    public static void spawnAttackerParticles(ServerLevel level, double x, double y, double z) {
        level.sendParticles((ParticleOptions)new DustParticleOptions(particleColor, 1.0f), x, y, z, 10, 0.1, 0.1, 0.1, 0.1);
    }

    public static void spawnPlayerParticles(ServerLevel level, double x, double y, double z) {
        level.sendParticles((ParticleOptions)ParticleTypes.SMOKE, x, y, z, 10, 0.1, 0.0, 0.1, (double)0.05f);
        level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, x, y, z, 10, 0.1, 0.0, 0.1, (double)0.03f);
        level.sendParticles((ParticleOptions)new DustParticleOptions(particleColor, 1.0f), x, y, z, 4, 0.1, 0.1, 0.1, (double)0.03f);
    }
}

