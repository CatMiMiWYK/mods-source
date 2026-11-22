package com.gametechbc.traveloptics.entity.projectiles;

import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWaterBoltEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.github.alexmodguy.alexscaves.server.entity.item.WaterBoltEntity;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class WaterFieldEntity extends AoeEntity {
   private int tickCounter;
   private float directBoltDamage = 50.0F;
   private float aoeBoltDamage = 30.0F;

   public WaterFieldEntity(EntityType<WaterFieldEntity> entityType, Level level) {
      super(entityType, level);
   }

   public WaterFieldEntity(Level level) {
      this(TravelopticsEntities.WATER_FIELD.get(), level);
   }

   public void tick() {
      super.tick();
      this.tickCounter++;
      if (!this.level().isClientSide && this.tickCounter % 15 == 0) {
         this.summonWaterBolt();
      }
   }

   private void summonWaterBolt() {
      double radius = (double)this.getRadius();
      double angle = this.random.nextDouble() * Math.PI * 2.0;
      double distance = this.random.nextDouble() * radius;
      double offsetX = distance * Math.cos(angle);
      double offsetZ = distance * Math.sin(angle);
      double x = this.getX() + offsetX;
      double y = this.getY() + 10.0;
      double z = this.getZ() + offsetZ;
      ExtendedWaterBoltEntity waterBolt = new ExtendedWaterBoltEntity(
         TravelopticsEntities.EXTENDED_WATER_BOLT.get(), this.level()
      );
      waterBolt.setPos(x, y, z);
      waterBolt.setOwner(this.getOwner());
      if (this.getOwner() == null || waterBolt.getOwner() == null || !waterBolt.getOwner().equals(this.getOwner())) {
         waterBolt.setDirectDamageAmount(this.directBoltDamage);
         waterBolt.setAoeRadius(2.5F);
         waterBolt.setAoeDamageAmount(this.aoeBoltDamage);
         this.level().addFreshEntity(waterBolt);
      }
   }

   public void applyEffect(LivingEntity target) {
   }

   public float getParticleCount() {
      return 1.2F * this.getRadius();
   }

   protected float particleYOffset() {
      return 0.25F;
   }

   protected float getParticleSpeedModifier() {
      return 1.4F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.of(ParticleHelper.ACID);
   }

   public float getDirectWaterBoltDamage() {
      return this.directBoltDamage;
   }

   public void setDirectWaterBoltDamage(float waterBoltDamage) {
      this.directBoltDamage = waterBoltDamage;
   }

   public float getAoeWaterBoltDamage() {
      return this.aoeBoltDamage;
   }

   public void setAoeWaterBoltDamage(float aoeWaterBoltDamage) {
      this.aoeBoltDamage = aoeWaterBoltDamage;
   }
}
