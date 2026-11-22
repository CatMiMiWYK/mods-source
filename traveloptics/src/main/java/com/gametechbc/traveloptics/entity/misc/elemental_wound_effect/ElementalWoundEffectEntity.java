package com.gametechbc.traveloptics.entity.misc.elemental_wound_effect;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class ElementalWoundEffectEntity extends Entity {
   private static final int MAX_DURATION = 5;
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ElementalWoundEffectEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData.defineId(
      ElementalWoundEffectEntity.class, EntityDataSerializers.OPTIONAL_UUID
   );
   private static final EntityDataAccessor<Optional<UUID>> CASTER_UUID = SynchedEntityData.defineId(
      ElementalWoundEffectEntity.class, EntityDataSerializers.OPTIONAL_UUID
   );
   private static final EntityDataAccessor<Integer> ELEMENT_TYPE = SynchedEntityData.defineId(
      ElementalWoundEffectEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Boolean> APPLY_EFFECT = SynchedEntityData.defineId(
      ElementalWoundEffectEntity.class, EntityDataSerializers.BOOLEAN
   );
   private Entity cachedTarget;
   private Entity cachedCaster;
   private float damagePerTick;
   private DamageSource damageSource;
   public static final int ELEMENT_NATURE = 0;
   public static final int ELEMENT_FIRE = 1;
   public static final int ELEMENT_AQUA = 2;

   public ElementalWoundEffectEntity(EntityType<ElementalWoundEffectEntity> entityType, Level level) {
      super(entityType, level);
      this.noCulling = true;
      this.noPhysics = true;
   }

   public ElementalWoundEffectEntity(Level level, Entity target, Entity caster, float totalDamage, int elementType, boolean applyEffect) {
      this(TravelopticsEntities.ELEMENTAL_WOUND_EFFECT.get(), level);
      this.setTarget(target);
      this.setCaster(caster);
      this.setDamage(totalDamage);
      this.setElementType(elementType);
      this.setApplyEffect(applyEffect);
      this.damagePerTick = totalDamage / 5.0F;
      this.updatePosition();
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DAMAGE, 0.0F);
      builder.define(TARGET_UUID, Optional.empty());
      builder.define(CASTER_UUID, Optional.empty());
      builder.define(ELEMENT_TYPE, 0);
      builder.define(APPLY_EFFECT, true);
   }

   public void tick() {
      super.tick();
      Entity target = this.getTarget();
      if (target != null && target.isAlive()) {
         this.updatePosition();
         if (this.level().isClientSide) {
            this.spawnElementalParticles(target);
         }

         if (!this.level().isClientSide) {
            if (this.tickCount >= 5) {
               if (target instanceof LivingEntity livingTarget && this.isApplyEffect()) {
                  this.applyElementalEffect(livingTarget);
               }

               this.discard();
               return;
            }

            if (target instanceof LivingEntity livingTarget) {
               Entity caster = this.getCaster();
               if (this.damageSource == null) {
                  this.damageSource = this.buildDamageSource(livingTarget, caster);
               }

               DamageSources.ignoreNextKnockback(livingTarget);
               livingTarget.hurt(this.damageSource, this.damagePerTick);
               livingTarget.invulnerableTime = 0;
            }
         }
      } else {
         this.discard();
      }
   }

   private DamageSource buildDamageSource(LivingEntity target, @Nullable Entity caster) {
      int element = this.getElementType();
      Holder<DamageType> holder;
      if (element == 1) {
         holder = DamageSources.getHolderFromResource(target, ISSDamageTypes.FIRE_MAGIC);
      } else if (element == 0) {
         holder = DamageSources.getHolderFromResource(target, ISSDamageTypes.NATURE_MAGIC);
      } else {
         holder = DamageSources.getHolderFromResource(target, TravelopticsDamageTypes.AQUA_MAGIC);
      }

      return caster != null ? new DamageSource(holder, this, caster) : new DamageSource(holder);
   }

   private void applyElementalEffect(LivingEntity target) {
      switch (this.getElementType()) {
         case 0:
            target.addEffect(new MobEffectInstance(TravelopticsEffects.LESSER_IRRADIATED, 40, 1, false, true, true));
            break;
         case 1:
            target.addEffect(new MobEffectInstance(MobEffectRegistry.REND, 40, 4, false, true, true));
            break;
         case 2:
            target.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 70, 2, false, true, true));
      }
   }

   private void updatePosition() {
      Entity target = this.getTarget();
      if (target != null) {
         this.setPos(target.getX(), target.getY() + (double)target.getBbHeight() / 2.0, target.getZ());
      }
   }

   @Nullable
   public Entity getTarget() {
      if (this.cachedTarget != null && !this.cachedTarget.isRemoved()) {
         return this.cachedTarget;
      } else {
         Optional<UUID> targetUUID = (Optional<UUID>)this.entityData.get(TARGET_UUID);
         if (targetUUID.isPresent()) {
            if (this.level() instanceof ServerLevel serverLevel) {
               Entity entity = serverLevel.getEntity(targetUUID.get());
               if (entity != null) {
                  this.cachedTarget = entity;
                  return entity;
               }
            } else {
               for (Entity entity : this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(32.0))) {
                  if (entity.getUUID().equals(targetUUID.get())) {
                     this.cachedTarget = entity;
                     return entity;
                  }
               }
            }
         }

         this.cachedTarget = null;
         return null;
      }
   }

   public void setTarget(Entity target) {
      if (target != null) {
         this.entityData.set(TARGET_UUID, Optional.of(target.getUUID()));
         this.cachedTarget = target;
      } else {
         this.entityData.set(TARGET_UUID, Optional.empty());
         this.cachedTarget = null;
      }
   }

   @Nullable
   public Entity getCaster() {
      if (this.cachedCaster != null && this.cachedCaster.isAlive()) {
         return this.cachedCaster;
      } else {
         Optional<UUID> casterUUID = (Optional<UUID>)this.entityData.get(CASTER_UUID);
         if (casterUUID.isPresent() && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(casterUUID.get());
            if (entity != null && entity.isAlive()) {
               this.cachedCaster = entity;
               return this.cachedCaster;
            }
         }

         return null;
      }
   }

   public void setCaster(Entity caster) {
      if (caster != null) {
         this.entityData.set(CASTER_UUID, Optional.of(caster.getUUID()));
         this.cachedCaster = caster;
      } else {
         this.entityData.set(CASTER_UUID, Optional.empty());
         this.cachedCaster = null;
      }
   }

   private void spawnElementalParticles(Entity target) {
      AABB bb = target.getBoundingBox();
      double bbW = bb.getXsize();
      double bbH = bb.getYsize();
      double cx = target.getX();
      double cy = target.getY();
      double cz = target.getZ();
      switch (this.getElementType()) {
         case 0:
            for (int i = 0; i < 3; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               double motionX = (this.random.nextDouble() - 0.5) * 0.04;
               double motionY = 0.05 + this.random.nextDouble() * 0.07;
               double motionZ = (this.random.nextDouble() - 0.5) * 0.04;
               this.level().addParticle((ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(), x, y, z, motionX, motionY, motionZ);
            }
            break;
         case 1:
            for (int i = 0; i < 3; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               double motionX = (this.random.nextDouble() - 0.5) * 0.05;
               double motionY = 0.08 + this.random.nextDouble() * 0.1;
               double motionZ = (this.random.nextDouble() - 0.5) * 0.05;
               this.level().addParticle(ParticleHelper.FIERY_SMOKE, x, y, z, motionX, motionY, motionZ);
            }
            break;
         case 2:
            for (int i = 0; i < 3; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               int rand = this.random.nextInt(20) - 10;
               int r = Math.max(0, Math.min(255, 117 + rand));
               int g = Math.max(0, Math.min(255, 212 + rand));
               int b = Math.max(0, Math.min(255, 255 + rand));
               this.level().addParticle(new CustomPoofParticleOptions(r, g, b, 0.08F), x, y, z, 0.0, -0.01, 0.0);
            }

            for (int i = 0; i < 6; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH * 0.5;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               double motionY = 0.08 + this.random.nextDouble() * 0.1;
               this.level().addParticle((ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), x, y, z, 0.0, motionY, 0.0);
            }
      }
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public int getElementType() {
      return (Integer)this.entityData.get(ELEMENT_TYPE);
   }

   public void setElementType(int elementType) {
      this.entityData.set(ELEMENT_TYPE, elementType);
   }

   public boolean isApplyEffect() {
      return (Boolean)this.entityData.get(APPLY_EFFECT);
   }

   public void setApplyEffect(boolean applyEffect) {
      this.entityData.set(APPLY_EFFECT, applyEffect);
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 4096.0;
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putFloat("Damage", this.getDamage());
      compound.putInt("ElementType", this.getElementType());
      Optional<UUID> targetUUID = (Optional<UUID>)this.entityData.get(TARGET_UUID);
      if (targetUUID.isPresent()) {
         compound.putUUID("TargetUUID", targetUUID.get());
      }

      Optional<UUID> casterUUID = (Optional<UUID>)this.entityData.get(CASTER_UUID);
      if (casterUUID.isPresent()) {
         compound.putUUID("CasterUUID", casterUUID.get());
      }

      compound.putBoolean("ApplyEffect", this.isApplyEffect());
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.setDamage(compound.getFloat("Damage"));
      this.setElementType(compound.getInt("ElementType"));
      if (compound.hasUUID("TargetUUID")) {
         this.entityData.set(TARGET_UUID, Optional.of(compound.getUUID("TargetUUID")));
      }

      if (compound.hasUUID("CasterUUID")) {
         this.entityData.set(CASTER_UUID, Optional.of(compound.getUUID("CasterUUID")));
      }

      this.damagePerTick = this.getDamage() / 5.0F;
      if (compound.contains("ApplyEffect")) {
         this.setApplyEffect(compound.getBoolean("ApplyEffect"));
      }
   }

   public static void applyWoundedEffect(Entity target, Entity caster, float totalDamage, int elementType, boolean applyEffect) {
      if (target != null && !target.level().isClientSide) {
         removeWoundedEffect(target);
         ElementalWoundEffectEntity effect = new ElementalWoundEffectEntity(target.level(), target, caster, totalDamage, elementType, applyEffect);
         target.level().addFreshEntity(effect);
      }
   }

   public static void removeWoundedEffect(Entity target) {
      if (target != null) {
         AABB searchArea = new AABB(
            target.getX() - 0.5,
            target.getY() - 0.5,
            target.getZ() - 0.5,
            target.getX() + 0.5,
            target.getY() + (double)target.getBbHeight() + 0.5,
            target.getZ() + 0.5
         );

         for (ElementalWoundEffectEntity effect : target.level().getEntitiesOfClass(ElementalWoundEffectEntity.class, searchArea)) {
            Entity effectTarget = effect.getTarget();
            if (effectTarget != null && effectTarget.equals(target)) {
               effect.discard();
            }
         }
      }
   }

   public static boolean hasWoundedEffect(Entity target) {
      if (target == null) {
         return false;
      } else {
         AABB searchArea = new AABB(
            target.getX() - 0.5,
            target.getY() - 0.5,
            target.getZ() - 0.5,
            target.getX() + 0.5,
            target.getY() + (double)target.getBbHeight() + 0.5,
            target.getZ() + 0.5
         );

         for (ElementalWoundEffectEntity effect : target.level().getEntitiesOfClass(ElementalWoundEffectEntity.class, searchArea)) {
            Entity effectTarget = effect.getTarget();
            if (effectTarget != null && effectTarget.equals(target)) {
               return true;
            }
         }

         return false;
      }
   }
}
