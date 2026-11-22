package com.gametechbc.traveloptics.entity.extended_projectiles;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.entity.projectile.Water_Spear_Entity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class ExtendedWaterSpearEntity extends Water_Spear_Entity {
   public ExtendedWaterSpearEntity(EntityType<ExtendedWaterSpearEntity> type, Level level) {
      super(type, level);
      this.accelerationPower = 0.1;
   }

   public ExtendedWaterSpearEntity(EntityType<? extends Water_Spear_Entity> type, double getX, double gety, double getz, Vec3 vec3, Level level) {
      this((EntityType<ExtendedWaterSpearEntity>)(EntityType<?>)type, level);
      this.setPosRaw(getX, gety, getz);
      this.setOldPosAndRot();
      this.setState(1);
      this.reapplyPosition();
      this.assignDirectionalMovement(vec3, this.accelerationPower);
   }

   public ExtendedWaterSpearEntity(LivingEntity owner, Vec3 vec3, Level level, float damage) {
      this(
         TravelopticsEntities.EXTENDED_WATER_SPEAR.get(),
         owner.getX(),
         owner.getY(),
         owner.getZ(),
         vec3,
         level
      );
      this.setOwner(owner);
      this.setDamage(damage);
   }

   public ExtendedWaterSpearEntity(
      EntityType<? extends Water_Spear_Entity> type, LivingEntity owner, double getX, double gety, double getz, Vec3 vec3, float damage, Level level
   ) {
      this((EntityType<ExtendedWaterSpearEntity>)(EntityType<?>)type, level);
      this.moveTo(getX, gety, getz, this.getYRot(), this.getXRot());
      this.setOwner(owner);
      this.setDamage(damage);
      this.reapplyPosition();
      this.assignDirectionalMovement(vec3, this.accelerationPower);
   }

   protected void onHitEntity(EntityHitResult hitResult) {
      if (!this.level().isClientSide) {
         Entity entity = hitResult.getEntity();
         boolean flag = false;
         if (this.getOwner() instanceof LivingEntity livingentity) {
            if (!entity.isAlliedTo(livingentity) && !livingentity.equals(entity) && !livingentity.isAlliedTo(entity)) {
               DamageSource spellDamageSource = ((AbstractSpell)TravelopticsSpells.THE_HOWLING_TEMPEST.get()).getDamageSource(this, livingentity);
               DamageSources.applyDamage(entity, this.getDamage(), spellDamageSource);
               flag = true;
            }
         } else {
            DamageSource magicDamageSource = this.damageSources().magic();
            DamageSources.applyDamage(entity, 5.0F, magicDamageSource);
            flag = true;
         }

         if (flag && entity instanceof LivingEntity livingEntity) {
            MobEffectInstance existingWetEffect = livingEntity.getEffect(TravelopticsEffects.WET);
            if (existingWetEffect != null) {
               if (this.random.nextBoolean()) {
                  int newDuration = existingWetEffect.getDuration() + 40;
                  livingEntity.addEffect(
                     new MobEffectInstance(TravelopticsEffects.WET, newDuration, existingWetEffect.getAmplifier(), false, false, true)
                  );
               } else {
                  int newAmplifier = Math.min(existingWetEffect.getAmplifier() + 1, 10);
                  livingEntity.addEffect(
                     new MobEffectInstance(TravelopticsEffects.WET, existingWetEffect.getDuration(), newAmplifier, false, false, true)
                  );
               }
            } else {
               livingEntity.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 40, 0, false, false, true));
            }
         }
      }
   }
}
