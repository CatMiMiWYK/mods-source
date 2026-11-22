package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class VortexPunchEffect extends MobEffect {
   private float damage = 20.0F;

   public VortexPunchEffect() {
      super(MobEffectCategory.BENEFICIAL, 10423267);
   }

   public void setDamage(float damage) {
      this.damage = damage;
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      Level level = entity.level();
      MobEffectInstance effectInstance = entity.getEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
      if (effectInstance != null) {
         int duration = effectInstance.getDuration();
         int spellLevel = amplifier + 1;
         double range = 2.0 * (double)spellLevel;
         if (duration == 9) {
            Entity nearestVortex = this.findNearestVortex(entity, level, range);
            if (nearestVortex != null) {
               Vec3 targetPos = nearestVortex.position();
               Vec3 offset = entity.getLookAngle().scale(-2.8);
               Vec3 teleportPos = targetPos.add(offset);
               entity.teleportTo(teleportPos.x, teleportPos.y + 0.5, teleportPos.z);
            } else if (entity instanceof Player player) {
               player.displayClientMessage(Component.translatable("effect.traveloptics.void_vortex.warning").withStyle(ChatFormatting.RED), true);
            }
         }

         if (duration == 2 && !level.isClientSide()) {
            Entity nearestVortex = this.findNearestVortex(entity, level, 5.0);
            if (nearestVortex != null) {
               for (LivingEntity nearbyEntity : level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(3.0))) {
                  if (nearbyEntity != entity) {
                     DamageSources.applyDamage(
                        nearbyEntity, this.damage, ((AbstractSpell)TravelopticsSpells.VORTEX_PUNCH_SPELL.get()).getDamageSource(entity, entity)
                     );
                     Vec3 currentVelocity = nearbyEntity.getDeltaMovement();
                     Vec3 knockUpVelocity = new Vec3(currentVelocity.x, 1.0, currentVelocity.z);
                     nearbyEntity.setDeltaMovement(knockUpVelocity);
                     nearbyEntity.hasImpulse = true;
                     MagicManager.spawnParticles(
                        level,
                        ParticleHelper.UNSTABLE_ENDER,
                        nearbyEntity.getX(),
                        nearbyEntity.getY(),
                        nearbyEntity.getZ(),
                        30,
                        0.0,
                        0.5,
                        0.0,
                        0.3,
                        false
                     );
                     MagicManager.spawnParticles(
                        level,
                        ParticleTypes.POOF,
                        nearbyEntity.getX(),
                        nearbyEntity.getY(),
                        nearbyEntity.getZ(),
                        20,
                        0.0,
                        0.5,
                        0.0,
                        0.3,
                        false
                     );
                  }
               }
            }
         }

         if (duration == 2) {
            level.playSound(
               null, entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ModSounds.ENDER_GUARDIAN_FIST.get(), SoundSource.PLAYERS, 1.0F, 1.0F
            );
            ScreenShake_Entity.ScreenShake(level, entity.position(), 15.0F, 0.02F, 10, 20);
         }
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   private Entity findNearestVortex(LivingEntity entity, Level level, double range) {
      AABB searchArea = entity.getBoundingBox().inflate(range);

      for (Entity nearbyEntity : level.getEntities(entity, searchArea)) {
         if (nearbyEntity.getType() == ModEntities.VOID_VORTEX.get()) {
            return nearbyEntity;
         }
      }

      return null;
   }
}
