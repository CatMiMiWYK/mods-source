package com.gametechbc.traveloptics.entity.projectiles;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class TectonicRiftEntity extends AoeEntity {
   private DamageSource damageSource;

   public TectonicRiftEntity(EntityType<TectonicRiftEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public TectonicRiftEntity(Level level) {
      this(TravelopticsEntities.TECTONIC_RIFT_FIELD.get(), level);
   }

   public void applyEffect(LivingEntity target) {
      if (this.damageSource == null) {
         this.damageSource = new DamageSource(DamageSources.getHolderFromResource(target, ISSDamageTypes.FIRE_FIELD), this, this.getOwner());
      }

      DamageSources.ignoreNextKnockback(target);
      target.hurt(this.damageSource, this.getDamage());
      target.igniteForSeconds(7);
   }

   public EntityDimensions getDimensions(Pose pPose) {
      return EntityDimensions.scalable(this.getRadius() * 1.5F, this.getRadius() * 1.5F);
   }

   public void tick() {
      super.tick();
      if (this.tickCount == 1 && !this.level().isClientSide) {
         ScreenShake_Entity.ScreenShake(this.level(), this.position(), this.getRadius() + 12.0F, 0.038F, this.duration, this.duration + 10);
         this.level().playSound(null, this.blockPosition(), (SoundEvent)TravelopticsSounds.TECTONIC_RIFT_ERUPTION.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      if (!this.level().isClientSide && this.tickCount >= 200) {
         this.discard();
      }

      if (this.level().isClientSide) {
         double radius = (double)this.getRadius();
         double innerRadius = 5.0;

         for (int i = 0; i < 15; i++) {
            double angle = this.level().random.nextDouble() * 2.0 * Math.PI;
            double distance = innerRadius + this.level().random.nextDouble() * (radius - innerRadius);
            double xOffset = Math.cos(angle) * distance;
            double zOffset = Math.sin(angle) * distance;
            double x = this.getX() + xOffset;
            double y = this.getY() + this.level().random.nextDouble();
            double z = this.getZ() + zOffset;
            double motionY = 0.3 + this.level().random.nextDouble() * 0.4;

            ParticleOptions particle = switch (this.level().random.nextInt(3)) {
               case 0 -> (SimpleParticleType)ACParticleRegistry.TEPHRA_FLAME.get();
               case 1 -> (SimpleParticleType)ACParticleRegistry.TEPHRA.get();
               case 2 -> (SimpleParticleType)ACParticleRegistry.TEPHRA_SMALL.get();
               default -> (SimpleParticleType)ACParticleRegistry.TEPHRA_FLAME.get();
            };
            this.level().addParticle(particle, x, y, z, 0.0, motionY, 0.0);
         }
      }
   }

   public float getParticleCount() {
      return 0.15F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }
}
