package com.gametechbc.traveloptics.entity.extended_projectiles;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;

import com.github.L_Ender.cataclysm.config.CMCommonConfig.Harbinger;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Harbinger_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Wither_Howitzer_Entity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ExtendedWitherHowitzerEntity extends Wither_Howitzer_Entity {
   private float entityHitDamage;
   private float aoeEntityDamage;

   public ExtendedWitherHowitzerEntity(EntityType<ExtendedWitherHowitzerEntity> type, Level world) {
      super((EntityType<Wither_Howitzer_Entity>)(EntityType<?>)type, world);
      this.entityHitDamage = 2.0F;
      this.aoeEntityDamage = 1.0F;
   }

   public ExtendedWitherHowitzerEntity(
      EntityType<? extends ExtendedWitherHowitzerEntity> type, Level world, LivingEntity thrower, float entityHitDamage, float aoeEntityDamage
   ) {
      super((EntityType<Wither_Howitzer_Entity>)(EntityType<?>)type, world, thrower);
      this.entityHitDamage = entityHitDamage;
      this.aoeEntityDamage = aoeEntityDamage;
   }

   protected void onHitEntity(EntityHitResult hitResult) {
      super.onHitEntity(hitResult);
      if (!this.level().isClientSide) {
         Entity hitEntity = hitResult.getEntity();
         Entity owner = this.getOwner();
         boolean successfulHit;
         if (owner instanceof LivingEntity livingOwner) {
            successfulHit = hitEntity.hurt(this.damageSources().mobProjectile(this, livingOwner), this.entityHitDamage);
            if (successfulHit) {
               if (hitEntity.isAlive()) {
                  EnchantmentHelper.doPostAttackEffects((ServerLevel)this.level(), hitEntity, this.damageSources().mobProjectile(this, livingOwner));
               } else if (owner instanceof The_Harbinger_Entity) {
                  livingOwner.heal((float)Harbinger.LifeSteal);
               } else {
                  livingOwner.heal(5.0F);
               }
            }
         } else {
            successfulHit = hitEntity.hurt(this.damageSources().magic(), this.entityHitDamage);
         }

         if (successfulHit) {
            this.applyAoeDamage(hitEntity.getX(), hitEntity.getY(), hitEntity.getZ(), this.aoeEntityDamage, this.getRadius());
         }
      }
   }

   protected void onHit(HitResult hitResult) {
      super.onHit(hitResult);
      if (!this.level().isClientSide) {
         this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2.0F, false, ExplosionInteraction.NONE);
         this.applyAoeDamage(this.getX(), this.getY(), this.getZ(), this.aoeEntityDamage, this.getRadius());
         this.discard();
      }
   }

   private void applyAoeDamage(double x, double y, double z, float damage, float radius) {
      for (LivingEntity entity : this.level()
         .getEntitiesOfClass(
            LivingEntity.class,
            new AABB(x - (double)radius, y - (double)radius, z - (double)radius, x + (double)radius, y + (double)radius, z + (double)radius)
         )) {
         if (this.distanceToSqr(entity) <= (double)(radius * radius)) {
            entity.hurt(this.damageSources().magic(), damage);
         }
      }
   }

   public void setEntityHitDamage(float entityHitDamage) {
      this.entityHitDamage = entityHitDamage;
   }

   public void setAoeEntityDamage(float aoeEntityDamage) {
      this.aoeEntityDamage = aoeEntityDamage;
   }

   public float getEntityHitDamage() {
      return this.entityHitDamage;
   }

   public float getAoeEntityDamage() {
      return this.aoeEntityDamage;
   }
}
