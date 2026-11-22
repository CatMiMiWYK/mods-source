package com.gametechbc.traveloptics.entity.extended_projectiles;

import net.minecraft.server.level.ServerLevel;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.entity.projectile.Phantom_Arrow_Entity;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class ExtendedPhantomArrowEntity extends Phantom_Arrow_Entity {
   private int customLife = 0;
   private Holder<DamageType> customDamageType;
   private float customDamage = -1.0F;

   public ExtendedPhantomArrowEntity(EntityType<ExtendedPhantomArrowEntity> type, Level worldIn) {
      super(type, worldIn);
   }

   public ExtendedPhantomArrowEntity(Level worldIn, LivingEntity shooter) {
      super((EntityType)TravelopticsEntities.EXTENDED_PHANTOM_ARROW.get(), shooter.getX(), shooter.getEyeY() - 0.1F, shooter.getZ(), worldIn);
      this.setOwner(shooter);
      this.pickup = Pickup.DISALLOWED;
   }

   public ExtendedPhantomArrowEntity(Level worldIn, LivingEntity shooter, LivingEntity finalTarget) {
      super((EntityType)TravelopticsEntities.EXTENDED_PHANTOM_ARROW.get(), shooter.getX(), shooter.getEyeY() - 0.1F, shooter.getZ(), worldIn);
      this.setOwner(shooter);
      this.pickup = Pickup.DISALLOWED;
   }

   public void setCustomDamageType(Holder<DamageType> damageType) {
      this.customDamageType = damageType;
   }

   public void setCustomDamage(float damage) {
      this.customDamage = damage;
   }

   public float getCustomDamage() {
      return this.customDamage;
   }

   protected void onHitEntity(EntityHitResult result) {
      Entity hitEntity = result.getEntity();
      Entity owner = this.getOwner();
      Holder<DamageType> damageTypeHolder = (Holder<DamageType>)(this.customDamageType != null
         ? this.customDamageType
         : this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(TravelopticsDamageTypes.NULLFLARE_FIRE));
      DamageSource damageSource = new DamageSource(damageTypeHolder);
      float damageAmount = this.customDamage >= 0.0F ? this.customDamage : (float)this.getBaseDamage();
      boolean isEnderman = hitEntity.getType() == EntityType.ENDERMAN;
      if (this.isOnFire() && !isEnderman) {
         hitEntity.igniteForSeconds(5);
      }

      if (hitEntity.hurt(damageSource, damageAmount)) {
         if (isEnderman) {
            return;
         }

         if (hitEntity instanceof LivingEntity livingEntity) {
            if (owner instanceof LivingEntity) {
               EnchantmentHelper.doPostAttackEffects((ServerLevel)this.level(), livingEntity, damageSource);
            }
         }
      } else {
         this.setDeltaMovement(this.getDeltaMovement().scale(-0.1));
         this.setYRot(this.getYRot() + 180.0F);
         this.yRotO += 180.0F;
         if (!this.level().isClientSide && this.getDeltaMovement().lengthSqr() < 1.0E-7) {
            this.discard();
         }
      }

      this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
   }

   protected ItemStack getPickupItem() {
      return ItemStack.EMPTY;
   }

   protected void tickDespawn() {
      this.customLife++;
      if (this.customLife >= 200) {
         this.discard();
      }
   }
}
