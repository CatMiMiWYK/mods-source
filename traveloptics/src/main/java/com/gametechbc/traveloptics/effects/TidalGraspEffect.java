package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class TidalGraspEffect extends MobEffect {
   public TidalGraspEffect() {
      super(MobEffectCategory.BENEFICIAL, 9636843);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      MobEffectInstance effectInstance = entity.getEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
      Level level = entity.level();
      if (effectInstance != null) {
         int duration = effectInstance.getDuration();
         if (duration == 2) {
            level.playSound(
               null,
               entity.getX(),
               entity.getY(),
               entity.getZ(),
               (SoundEvent)TravelopticsSounds.TIDAL_GRASP_SMACK.get(),
               SoundSource.NEUTRAL,
               2.0F,
               1.0F
            );
            ScreenShake_Entity.ScreenShake(level, entity.position(), 15.0F, 0.02F, 10, 20);
            AABB effectArea = entity.getBoundingBox().inflate(6.0);

            for (LivingEntity nearbyEntity : entity.level().getEntitiesOfClass(LivingEntity.class, effectArea)) {
               if (nearbyEntity.hasEffect(TravelopticsEffects.TIDAL_GRASP_HELPER)) {
                  nearbyEntity.addEffect(new MobEffectInstance(ACEffectRegistry.STUNNED, 60, 0, false, true));
                  nearbyEntity.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 60, 2, false, true));
                  DamageSources.applyDamage(
                     nearbyEntity, (float)amplifier, ((AbstractSpell)TravelopticsSpells.TIDAL_GRASP_SPELL.get()).getDamageSource(entity, entity)
                  );
                  if (!entity.level().isClientSide() && entity.level() instanceof ServerLevel serverLevel) {
                     serverLevel.sendParticles(
                        (SimpleParticleType)ACParticleRegistry.BIG_SPLASH.get(),
                        nearbyEntity.getX(),
                        nearbyEntity.getY() + 0.7F,
                        nearbyEntity.getZ(),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                     );
                  }
               }
            }
         }
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
