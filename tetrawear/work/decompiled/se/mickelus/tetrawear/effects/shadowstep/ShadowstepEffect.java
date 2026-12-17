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
    public static final Vector3f particleColor = Vec3.m_82501_((int)7621375).m_252839_();

    public static void onDodge(Player entity) {
        EffectData effects = ArmorHelper.getArmorEffects((LivingEntity)entity);
        int effectLevel = effects.getLevel((Object)itemEffect);
        if (effectLevel > 0) {
            ShadowstepEffect.triggerEffect(entity, effectLevel, effects.getEfficiency((Object)itemEffect), entity.m_21133_((Attribute)DodgeAttributes.dodgeStrength.get()));
        }
    }

    private static void triggerEffect(Player player, int effectLevel, float effectEfficiency, double dodgeStrength) {
        int durationTicks = (int)(dodgeStrength * 3.0 * 20.0);
        player.m_7292_(new MobEffectInstance((MobEffect)ShadowstepMobEffect.instance, durationTicks, effectLevel - 1, false, false, true));
        for (int i = 0; i < (int)effectEfficiency; ++i) {
            ShadowstepEffect.disengageAttacker(player);
        }
        if (!player.m_9236_().m_5776_()) {
            ShadowstepEffect.spawnPlayerParticles((ServerLevel)player.m_9236_(), player.m_20185_(), player.m_20186_() + (double)(player.m_20206_() / 2.0f), player.m_20189_());
        }
    }

    private static void disengageAttacker(Player player) {
        List nearbyAttackers;
        if (!player.m_9236_().m_5776_() && !(nearbyAttackers = player.m_9236_().m_6443_(Mob.class, player.m_20191_().m_82400_(32.0), other -> player.equals((Object)other.m_5448_()))).isEmpty()) {
            Mob attacker = (Mob)nearbyAttackers.get(player.m_217043_().m_188503_(nearbyAttackers.size()));
            attacker.m_6710_(null);
            ShadowstepEffect.spawnAttackerParticles((ServerLevel)attacker.m_9236_(), attacker.m_20185_(), attacker.m_20186_() + (double)(attacker.m_20192_() * 0.8f), attacker.m_20189_());
        }
    }

    public static void spawnAttackerParticles(ServerLevel level, double x, double y, double z) {
        level.m_8767_((ParticleOptions)new DustParticleOptions(particleColor, 1.0f), x, y, z, 10, 0.1, 0.1, 0.1, 0.1);
    }

    public static void spawnPlayerParticles(ServerLevel level, double x, double y, double z) {
        level.m_8767_((ParticleOptions)ParticleTypes.f_123762_, x, y, z, 10, 0.1, 0.0, 0.1, (double)0.05f);
        level.m_8767_((ParticleOptions)ParticleTypes.f_123755_, x, y, z, 10, 0.1, 0.0, 0.1, (double)0.03f);
        level.m_8767_((ParticleOptions)new DustParticleOptions(particleColor, 1.0f), x, y, z, 4, 0.1, 0.1, 0.1, (double)0.03f);
    }
}

