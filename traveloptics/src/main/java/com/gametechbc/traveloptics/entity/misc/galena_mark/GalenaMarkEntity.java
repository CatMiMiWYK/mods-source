package com.gametechbc.traveloptics.entity.misc.galena_mark;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class GalenaMarkEntity extends Entity {
   private static final int MAX_DURATION = 30;
   private static final double SCAN_RADIUS = 6.0;
   private static final double PUSH_FORCE = 1.5;
   private static final double PULL_FORCE = 1.5;
   private static final EntityDataAccessor<Boolean> IS_AZURE = SynchedEntityData.defineId(GalenaMarkEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(GalenaMarkEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> Y_OFFSET = SynchedEntityData.defineId(GalenaMarkEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData.defineId(GalenaMarkEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   private static final EntityDataAccessor<Optional<UUID>> CASTER_UUID = SynchedEntityData.defineId(GalenaMarkEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   private Entity cachedTarget;
   private Entity cachedCaster;
   private float damagePerTick;

   public GalenaMarkEntity(EntityType<GalenaMarkEntity> entityType, Level level) {
      super(entityType, level);
      this.noCulling = true;
      this.noPhysics = true;
   }

   public GalenaMarkEntity(Level level, Entity target, Entity caster, boolean isAzure, float totalDamage, float yOffset) {
      this(TravelopticsEntities.GALENA_MARK.get(), level);
      this.setTarget(target);
      this.setCaster(caster);
      this.setAzure(isAzure);
      this.setDamage(totalDamage);
      this.setYOffset(yOffset);
      this.damagePerTick = totalDamage / 30.0F;
      this.updatePosition();
      this.noCulling = true;
      this.noPhysics = true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(IS_AZURE, false);
      builder.define(DAMAGE, 0.0F);
      builder.define(Y_OFFSET, 0.0F);
      builder.define(TARGET_UUID, Optional.empty());
      builder.define(CASTER_UUID, Optional.empty());
   }

   public void tick() {
      super.tick();
      Entity target = this.getTarget();
      if (target != null && target.isAlive()) {
         this.updatePosition();
         if (!this.level().isClientSide) {
            if (this.tickCount >= 30) {
               this.triggerMagneticBlast();
               this.playSound((SoundEvent)SoundRegistry.ECHOING_STRIKE.get(), 1.0F, 0.75F);
               this.discard();
               return;
            }

            if (target instanceof LivingEntity livingTarget) {
               Entity caster = this.getCaster();
               DamageSource damageSource = caster != null ? this.level().damageSources().mobAttack((LivingEntity)caster) : this.level().damageSources().magic();
               livingTarget.hurt(damageSource, this.damagePerTick);
               livingTarget.invulnerableTime = 0;
               DamageSources.ignoreNextKnockback(livingTarget);
            }
         }
      } else {
         this.discard();
      }
   }

   private void triggerMagneticBlast() {
      if (!this.level().isClientSide) {
         Entity target = this.getTarget();
         if (target != null) {
            boolean thisIsAzure = this.isAzure();
            Vec3 thisPos = target.position();
            AABB targetBB = target.getBoundingBox();
            Vec3 centerPos = targetBB.getCenter();
            Vector3f particleColor = thisIsAzure ? TOGeneralUtils.hexToVector3f(24815) : TOGeneralUtils.hexToVector3f(16711722);
            MagicManager.spawnParticles(
               this.level(),
               new BlastwaveParticleOptions(particleColor, 6.0F),
               centerPos.x,
               centerPos.y,
               centerPos.z,
               1,
               0.0,
               0.0,
               0.0,
               0.0,
               true
            );
            AABB searchArea = new AABB(
               thisPos.x - 6.0, thisPos.y - 6.0, thisPos.z - 6.0, thisPos.x + 6.0, thisPos.y + 6.0, thisPos.z + 6.0
            );

            for (GalenaMarkEntity otherMark : this.level().getEntitiesOfClass(GalenaMarkEntity.class, searchArea)) {
               if (!otherMark.equals(this)) {
                  Entity otherTarget = otherMark.getTarget();
                  if (otherTarget != null && otherTarget.isAlive()) {
                     boolean otherIsAzure = otherMark.isAzure();
                     Vec3 otherPos = otherTarget.position();
                     Vec3 direction = otherPos.subtract(thisPos).normalize();
                     if (thisIsAzure == otherIsAzure) {
                        Vec3 pullVelocity = direction.scale(1.5);
                        otherTarget.setDeltaMovement(otherTarget.getDeltaMovement().add(pullVelocity));
                     } else {
                        Vec3 pushVelocity = direction.scale(-1.5);
                        otherTarget.setDeltaMovement(otherTarget.getDeltaMovement().add(pushVelocity));
                     }

                     otherTarget.hurtMarked = true;
                  }
               }
            }
         }
      }
   }

   private void updatePosition() {
      Entity target = this.getTarget();
      if (target != null) {
         double x = target.getX();
         double y = target.getY() + (double)target.getBbHeight() + (double)this.getYOffset();
         double z = target.getZ();
         this.setPos(x, y, z);
      }
   }

   @Nullable
   private Entity getTarget() {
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
            Entity foundEntity = serverLevel.getEntity(casterUUID.get());
            if (foundEntity != null && foundEntity.isAlive()) {
               this.cachedCaster = foundEntity;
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

   public boolean isAzure() {
      return (Boolean)this.entityData.get(IS_AZURE);
   }

   public void setAzure(boolean isAzure) {
      this.entityData.set(IS_AZURE, isAzure);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public float getYOffset() {
      return (Float)this.entityData.get(Y_OFFSET);
   }

   public void setYOffset(float offset) {
      this.entityData.set(Y_OFFSET, offset);
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 4096.0;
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

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.setAzure(compound.getBoolean("IsAzure"));
      this.setDamage(compound.getFloat("Damage"));
      this.setYOffset(compound.getFloat("YOffset"));
      if (compound.hasUUID("TargetUUID")) {
         this.entityData.set(TARGET_UUID, Optional.of(compound.getUUID("TargetUUID")));
      }

      if (compound.hasUUID("CasterUUID")) {
         this.entityData.set(CASTER_UUID, Optional.of(compound.getUUID("CasterUUID")));
      }

      this.damagePerTick = this.getDamage() / 30.0F;
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putBoolean("IsAzure", this.isAzure());
      compound.putFloat("Damage", this.getDamage());
      compound.putFloat("YOffset", this.getYOffset());
      Optional<UUID> targetUUID = (Optional<UUID>)this.entityData.get(TARGET_UUID);
      if (targetUUID.isPresent()) {
         compound.putUUID("TargetUUID", targetUUID.get());
      }

      Optional<UUID> casterUUID = (Optional<UUID>)this.entityData.get(CASTER_UUID);
      if (casterUUID.isPresent()) {
         compound.putUUID("CasterUUID", casterUUID.get());
      }
   }

   public static void applyMarkToEntity(Entity target, Entity caster, boolean isAzure, float damage, float yOffset) {
      if (target != null && !target.level().isClientSide) {
         removeMarkFromEntity(target);
         GalenaMarkEntity markEntity = new GalenaMarkEntity(target.level(), target, caster, isAzure, damage, yOffset);
         target.level().addFreshEntity(markEntity);
      }
   }

   public static void removeMarkFromEntity(Entity target) {
      if (target != null) {
         AABB searchArea = new AABB(
            target.getX() - 0.1,
            target.getY() - 0.1,
            target.getZ() - 0.1,
            target.getX() + 0.1,
            target.getY() + (double)target.getBbHeight() + 2.0,
            target.getZ() + 0.1
         );

         for (GalenaMarkEntity mark : target.level().getEntitiesOfClass(GalenaMarkEntity.class, searchArea)) {
            Entity markTarget = mark.getTarget();
            if (markTarget != null && markTarget.equals(target)) {
               mark.discard();
            }
         }
      }
   }

   public static boolean hasMarkOnEntity(Entity target) {
      if (target == null) {
         return false;
      } else {
         AABB searchArea = new AABB(
            target.getX() - 0.1,
            target.getY() - 0.1,
            target.getZ() - 0.1,
            target.getX() + 0.1,
            target.getY() + (double)target.getBbHeight() + 2.0,
            target.getZ() + 0.1
         );

         for (GalenaMarkEntity mark : target.level().getEntitiesOfClass(GalenaMarkEntity.class, searchArea)) {
            Entity markTarget = mark.getTarget();
            if (markTarget != null && markTarget.equals(target)) {
               return true;
            }
         }

         return false;
      }
   }

   public static List<Entity> scanForMarkedEntities(Level level, double x, double y, double z, double radius, boolean isAzure) {
      List<Entity> markedEntities = new ArrayList<>();
      AABB searchArea = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);

      for (GalenaMarkEntity mark : level.getEntitiesOfClass(GalenaMarkEntity.class, searchArea)) {
         if (mark.isAzure() == isAzure) {
            Entity target = mark.getTarget();
            if (target != null && !markedEntities.contains(target)) {
               markedEntities.add(target);
            }
         }
      }

      return markedEntities;
   }
}
