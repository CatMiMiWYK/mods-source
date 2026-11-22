package com.gametechbc.traveloptics.entity.extended_projectiles;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.github.L_Ender.cataclysm.entity.projectile.Ignis_Fireball_Entity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.EntityHitResult;

public class ExtendedIgnisFireballEntity extends Ignis_Fireball_Entity {
   private float customDamage;

   public ExtendedIgnisFireballEntity(EntityType<ExtendedIgnisFireballEntity> type, Level level) {
      super(type, level);
   }

   public ExtendedIgnisFireballEntity(Level level, LivingEntity entity, double x, double y, double z) {
      super(level, entity, x, y, z);
      this.customDamage = 1.0F;
   }

   public ExtendedIgnisFireballEntity(Level worldIn, LivingEntity entity) {
      this(TravelopticsEntities.EXTENDED_IGNIS_FIREBALL.get(), worldIn);
      this.setOwner(entity);
      this.customDamage = 1.0F;
   }

   public void setCustomDamage(float damage) {
      this.customDamage = damage;
   }

   public float getCustomDamage() {
      return this.customDamage;
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      Entity shooter = this.getOwner();
      if (!this.level().isClientSide && this.getFired() && !(result.getEntity() instanceof Ignis_Fireball_Entity)) {
         Entity entity = result.getEntity();
         if (shooter instanceof LivingEntity owner) {
            float damage = this.isSoul() ? this.customDamage + 2.0F : this.customDamage;
            boolean flag;
            if (entity instanceof LivingEntity target) {
               flag = entity.hurt(this.damageSources().mobProjectile(this, owner), damage + target.getMaxHealth() * 0.07F);
            } else {
               flag = entity.hurt(this.damageSources().mobProjectile(this, owner), damage);
            }

            if (flag) {
               EnchantmentHelper.doPostAttackEffects((ServerLevel)this.level(), entity, this.damageSources().mobProjectile(this, owner));
               owner.heal(5.0F);
            }
         } else {
            boolean flagx = entity.hurt(this.damageSources().magic(), this.customDamage);
         }

         this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.0F, true, ExplosionInteraction.NONE);
         this.discard();
      }
   }

   public void tick() {
      super.tick();
   }
}
