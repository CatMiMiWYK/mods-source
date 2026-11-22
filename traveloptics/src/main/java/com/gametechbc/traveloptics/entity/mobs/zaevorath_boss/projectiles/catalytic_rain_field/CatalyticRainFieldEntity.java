package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_rain_field;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CatalyticRainFieldEntity extends Entity implements IZaevorathDiscardable {
   private static final EntityDataAccessor<Float> FIELD_RADIUS = SynchedEntityData.defineId(CatalyticRainFieldEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(CatalyticRainFieldEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticRainFieldEntity.class, EntityDataSerializers.INT);
   private float damage;
   private float hpDamage;
   private float explosionRadius;
   private LivingEntity owner;
   private UUID ownerUuid;
   private static final int WARMUP_TICKS = 20;
   private static final float BOLT_ABOVE_HEIGHT = 15.0F;
   private static final int BOLTS_PER_TICK = 1;
   private boolean hasSpawnedIndicator = false;
   private boolean hasSpawnedTargetingArea = false;

   public CatalyticRainFieldEntity(EntityType<CatalyticRainFieldEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public CatalyticRainFieldEntity(
      Level level,
      LivingEntity owner,
      double x,
      double y,
      double z,
      float fieldRadius,
      int duration,
      int element,
      float damage,
      float hpDamage,
      float explosionRadius
   ) {
      this(TravelopticsEntities.CATALYTIC_RAIN_FIELD.get(), level);
      this.setPos(x, y, z);
      this.setOwner(owner);
      this.setFieldRadius(fieldRadius);
      this.setDuration(duration);
      this.setElement(element);
      this.damage = damage;
      this.hpDamage = hpDamage;
      this.explosionRadius = explosionRadius;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(FIELD_RADIUS, 8.0F);
      builder.define(DURATION, 100);
      builder.define(ELEMENT, 0);
   }

   public void tick() {
      super.tick();
      this.resolveOwner();
      if (!this.level().isClientSide) {
         if (this.tickCount == 1 && !this.hasSpawnedIndicator) {
            this.spawnWarmupIndicator();
            this.hasSpawnedIndicator = true;
         }

         if (this.tickCount == 20 && !this.hasSpawnedTargetingArea) {
            this.spawnTargetingArea();
            this.hasSpawnedTargetingArea = true;
         }

         if (this.tickCount >= 20 && (this.tickCount - 20) % 4 == 0) {
            for (int i = 0; i < 1; i++) {
               this.spawnBolt();
            }
         }

         if (this.tickCount >= 20 + this.getDuration()) {
            this.discard();
         }
      }
   }

   private void spawnWarmupIndicator() {
      AttackIndicatorRadiusEntity indicator = AttackIndicatorRadiusEntity.createIndicator(
         this.level(), this.getX(), this.getY(), this.getZ(), null, this.getFieldRadius(), 20, this.getIndicatorColor()
      );
      indicator.setFading(true, true);
      indicator.setFollowOwner(false);
   }

   private void spawnTargetingArea() {
      int rainDuration = this.getDuration();
      TargetedAreaEntity targetingArea = TargetedAreaEntity.createTargetAreaEntity(
         this.level(), this.position(), this.getFieldRadius(), this.getIndicatorColor()
      );
      targetingArea.setDuration(rainDuration);
      targetingArea.setOwner(this);
      targetingArea.setShouldFade(true);
   }

   private void spawnBolt() {
      float fieldRadius = this.getFieldRadius();
      float maxSpawnRadius = fieldRadius - this.explosionRadius;
      if (maxSpawnRadius < 0.0F) {
         maxSpawnRadius = 0.0F;
      }

      double angle = this.random.nextDouble() * 2.0 * Math.PI;
      double dist = Math.sqrt(this.random.nextDouble()) * (double)maxSpawnRadius;
      double spawnX = this.getX() + Math.cos(angle) * dist;
      double spawnZ = this.getZ() + Math.sin(angle) * dist;
      double spawnY = this.getY() + 15.0;
      CatalyticBoltEntity bolt = new CatalyticBoltEntity(this.level(), this.getOwner() != null ? this.getOwner() : null);
      bolt.setPos(spawnX, spawnY, spawnZ);
      bolt.setElement(this.getElement());
      bolt.setExplosionRadius(this.explosionRadius);
      bolt.setHpDamage(this.hpDamage);
      bolt.setDamage(this.damage);
      Vec3 direction = new Vec3(0.0, -1.0, 0.0);
      bolt.shoot(direction.x, direction.y, direction.z, bolt.getSpeed(), 0.0F);
      if (this.getOwner() != null) {
         bolt.setOwner(this.getOwner());
      }

      this.level().addFreshEntity(bolt);
   }

   private int getIndicatorColor() {
      return switch (this.getElement()) {
         case 1 -> 16746496;
         case 2 -> 7722229;
         default -> 9305861;
      };
   }

   private void resolveOwner() {
      if (this.owner == null
         && this.ownerUuid != null
         && this.level() instanceof ServerLevel serverLevel
         && serverLevel.getEntity(this.ownerUuid) instanceof LivingEntity living) {
         this.owner = living;
      }
   }

   public void setOwner(@Nullable LivingEntity owner) {
      this.owner = owner;
      this.ownerUuid = owner == null ? null : owner.getUUID();
   }

   @Nullable
   public LivingEntity getOwner() {
      this.resolveOwner();
      return this.owner;
   }

   public float getFieldRadius() {
      return (Float)this.entityData.get(FIELD_RADIUS);
   }

   public void setFieldRadius(float v) {
      this.entityData.set(FIELD_RADIUS, v);
   }

   public int getDuration() {
      return (Integer)this.entityData.get(DURATION);
   }

   public void setDuration(int v) {
      this.entityData.set(DURATION, v);
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int v) {
      this.entityData.set(ELEMENT, v);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("FieldRadius", this.getFieldRadius());
      tag.putInt("Duration", this.getDuration());
      tag.putInt("Element", this.getElement());
      tag.putFloat("Damage", this.damage);
      tag.putFloat("HpDamage", this.hpDamage);
      tag.putFloat("ExplosionRadius", this.explosionRadius);
      tag.putBoolean("HasSpawnedIndicator", this.hasSpawnedIndicator);
      tag.putBoolean("HasSpawnedTargetingArea", this.hasSpawnedTargetingArea);
      if (this.ownerUuid != null) {
         tag.putUUID("Owner", this.ownerUuid);
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setFieldRadius(tag.getFloat("FieldRadius"));
      this.setDuration(tag.getInt("Duration"));
      this.setElement(tag.getInt("Element"));
      this.damage = tag.getFloat("Damage");
      this.hpDamage = tag.getFloat("HpDamage");
      this.explosionRadius = tag.getFloat("ExplosionRadius");
      this.hasSpawnedIndicator = tag.getBoolean("HasSpawnedIndicator");
      this.hasSpawnedTargetingArea = tag.getBoolean("HasSpawnedTargetingArea");
      if (tag.hasUUID("Owner")) {
         this.ownerUuid = tag.getUUID("Owner");
      }
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean ignoreExplosion() {
      return true;
   }
}
