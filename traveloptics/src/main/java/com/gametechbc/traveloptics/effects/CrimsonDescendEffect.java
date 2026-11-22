package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CrimsonDescendEffect extends MobEffect {
   private static final double FALL_SPEED = -6.0;
   private static final double KNOCKBACK_STRENGTH = 1.2;
   private static final int DAMAGE_BASE = 0;
   private static final int RADIUS = 8;

   public CrimsonDescendEffect() {
      super(MobEffectCategory.BENEFICIAL, 4915330);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity.onGround()) {
         entity.level().playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      }

      if (!entity.level().isClientSide) {
         Vec3 velocity = entity.getDeltaMovement();
         if (entity.isFallFlying()) {
            entity.setDeltaMovement(velocity.add(0.0, -6.0, 0.0));
         }

         if (entity.onGround()) {
            this.executeShockwave(entity, amplifier);
            MagicManager.spawnParticles(
               entity.level(),
               new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.BLOOD.get()).getTargetingColor(), 8.0F),
               entity.getX(),
               entity.getY() + 0.165F,
               entity.getZ(),
               1,
               0.0,
               0.0,
               0.0,
               0.0,
               true
            );
            ScreenShake_Entity.ScreenShake(entity.level(), entity.position(), 8.0F, 0.03F, 10, 20);
            entity.removeEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
         }
      }

      if (!entity.level().isClientSide() && entity.level() instanceof ServerLevel serverLevel) {
         int particleCount = 5;

         for (int i = 0; i < particleCount; i++) {
            double offsetX = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            double offsetY = entity.getRandom().nextDouble() * (double)entity.getBbHeight();
            double offsetZ = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            double velocityX = (entity.getRandom().nextDouble() - 0.5) * 0.2;
            double velocityY = (entity.getRandom().nextDouble() - 0.5) * 0.2;
            double velocityZ = (entity.getRandom().nextDouble() - 0.5) * 0.2;
            serverLevel.sendParticles(
               ParticleHelper.BLOOD,
               entity.getX() + offsetX,
               entity.getY() + offsetY,
               entity.getZ() + offsetZ,
               1,
               velocityX,
               velocityY,
               velocityZ,
               0.0
            );
         }
      }
      return true;
   }

   private void executeShockwave(LivingEntity entity, int amplifier) {
      if (entity.level() instanceof ServerLevel level) {
         BlockPos var13 = entity.blockPosition();
         AABB area = new AABB(var13).inflate(8.0);
         double damage = (double)(0 + amplifier);
         float healMultiplier = level.isNight() ? 0.15F : 0.1F;
         float healing = 0.0F;

         for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (target != entity) {
               Vec3 knockback = target.position().subtract(entity.position()).normalize().scale(1.2);
               target.setDeltaMovement(knockback);
               target.hurt(entity.damageSources().mobAttack(entity), (float)damage);
               healing += entity.getMaxHealth() * healMultiplier;
            }
         }

         entity.heal(healing);
      }
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
