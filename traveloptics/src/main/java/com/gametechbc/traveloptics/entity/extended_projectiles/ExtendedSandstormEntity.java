package com.gametechbc.traveloptics.entity.extended_projectiles;

import com.github.L_Ender.cataclysm.entity.effect.Sandstorm_Entity;
import com.github.L_Ender.cataclysm.init.ModEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ExtendedSandstormEntity extends Sandstorm_Entity {
   private float customDamage = 8.0F;

   public ExtendedSandstormEntity(EntityType<?> entityTypeIn, Level worldIn) {
      super(entityTypeIn, worldIn);
   }

   public ExtendedSandstormEntity(Level worldIn, double x, double y, double z, int lifespan, float offset, LivingEntity casterIn) {
      super(worldIn, x, y, z, lifespan, offset, casterIn);
   }

   public void setCustomDamage(float damage) {
      this.customDamage = damage;
   }

   public float getCustomDamage() {
      return this.customDamage;
   }

   public void tick() {
      Entity owner = this.getCaster();

      for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2, 0.0, 0.2))) {
         if ((!(entity instanceof Player) || !((Player)entity).getAbilities().invulnerable)
            && entity != owner
            && entity.isAlive()
            && !entity.isInvulnerable()
            && this.tickCount % 3 == 0) {
            boolean flag;
            if (owner == null) {
               flag = entity.hurt(this.damageSources().magic(), this.customDamage);
            } else {
               if (owner.isAlliedTo(entity)) {
                  continue;
               }

               flag = entity.hurt(this.damageSources().indirectMagic(this, owner), this.customDamage);
            }

            if (flag) {
               MobEffectInstance effectInstance = new MobEffectInstance(ModEffect.EFFECTCURSE_OF_DESERT, 200, 0);
               entity.addEffect(effectInstance);
            }
         }
      }

      super.tick();
   }

   public void customUpdateMotion() {
      Entity owner = this.getCaster();
      if (owner != null) {
         Vec3 center = owner.position().add(0.0, 0.0, 0.0);
         float radius = 6.0F;
         float speed = (float)this.tickCount * 0.05F;
         float offset = this.getOffset();
         Vec3 orbit = new Vec3(
            center.x + Math.cos((double)(speed + offset)) * (double)radius,
            center.y,
            center.z + Math.sin((double)(speed + offset)) * (double)radius
         );
         this.moveTo(orbit);
      }
   }
}
