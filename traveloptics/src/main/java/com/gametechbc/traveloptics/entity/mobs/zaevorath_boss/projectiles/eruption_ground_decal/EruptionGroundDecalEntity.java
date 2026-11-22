package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class EruptionGroundDecalEntity extends Entity implements IZaevorathDiscardable {
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(EruptionGroundDecalEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(EruptionGroundDecalEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> WINDUP_TIME = SynchedEntityData.defineId(EruptionGroundDecalEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> PLAY_SOUNDS = SynchedEntityData.defineId(EruptionGroundDecalEntity.class, EntityDataSerializers.BOOLEAN);
   private LivingEntity owner;
   private UUID ownerUuid;
   private boolean hasDamaged = false;

   public EruptionGroundDecalEntity(EntityType<EruptionGroundDecalEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
   }

   public EruptionGroundDecalEntity(Level level, double x, double y, double z, @Nullable LivingEntity owner, float damage, int windupTime) {
      this(TravelopticsEntities.ERUPTION_GROUND_DECAL.get(), level);
      this.setPos(x, y, z);
      this.setOwner(owner);
      this.setDamage(damage);
      this.setWindupTime(windupTime);
      this.setPlaySounds(true);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DAMAGE, 10.0F);
      builder.define(WINDUP_TIME, 40);
      builder.define(PLAY_SOUNDS, true);
      builder.define(HPDAMAGE, 0.0F);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public float getHpDamage() {
      return (Float)this.entityData.get(HPDAMAGE);
   }

   public void setHpDamage(float hpDamage) {
      this.entityData.set(HPDAMAGE, hpDamage);
   }

   public int getWindupTime() {
      return (Integer)this.entityData.get(WINDUP_TIME);
   }

   public void setWindupTime(int ticks) {
      this.entityData.set(WINDUP_TIME, ticks);
   }

   public boolean shouldPlaySounds() {
      return (Boolean)this.entityData.get(PLAY_SOUNDS);
   }

   public void setPlaySounds(boolean playSounds) {
      this.entityData.set(PLAY_SOUNDS, playSounds);
   }

   public void setOwner(@Nullable LivingEntity owner) {
      this.owner = owner;
      this.ownerUuid = owner == null ? null : owner.getUUID();
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.owner == null && this.ownerUuid != null && this.level() instanceof ServerLevel) {
         Entity entity = ((ServerLevel)this.level()).getEntity(this.ownerUuid);
         if (entity instanceof LivingEntity) {
            this.owner = (LivingEntity)entity;
         }
      }

      return this.owner;
   }

   public void tick() {
      super.tick();
      if (this.tickCount == this.getWindupTime()) {
         if (this.level().isClientSide) {
            this.spawnEruptionParticles();
         }

         if (this.shouldPlaySounds()) {
            this.playSound(SoundEvents.FIRECHARGE_USE, 2.5F, 0.8F + this.random.nextFloat() * 0.4F);
         }
      }

      if (!this.level().isClientSide) {
         if (this.tickCount >= this.getWindupTime() && !this.hasDamaged) {
            this.executeDamage();
            this.hasDamaged = true;
         }

         if (this.hasDamaged && this.tickCount >= this.getWindupTime() + 8) {
            this.discard();
         }
      }
   }

   protected void executeDamage() {
      LivingEntity ownerEntity = this.getOwner();

      for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())) {
         if (target.isAlive()
            && !target.isInvulnerable()
            && target != ownerEntity
            && (ownerEntity == null || !ownerEntity.isAlliedTo(target) && !target.isAlliedTo(ownerEntity))) {
            DamageSource source = ownerEntity != null ? TravelopticsDamageTypes.causeZaevorathMagicDamage(this, ownerEntity) : this.damageSources().magic();
            float hpDamage = target.getMaxHealth() * this.getHpDamage();
            target.hurt(source, this.getDamage() + hpDamage);
         }
      }
   }

   private void spawnEruptionParticles() {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      float eruptionRadius = this.getBbWidth() * 0.75F * 0.5F;
      int smokeDensity = 40 + (int)(10.0F * eruptionRadius);
      int emberDensity = 20 + (int)(6.0F * eruptionRadius);
      int lavaDensity = 15;

      for (int i = 0; i < smokeDensity; i++) {
         double ox = (this.random.nextDouble() * 2.0 - 1.0) * (double)eruptionRadius;
         double oy = this.random.nextDouble() * (double)eruptionRadius * 0.3;
         double oz = (this.random.nextDouble() * 2.0 - 1.0) * (double)eruptionRadius;
         double mx = ox * 0.1;
         double my = 0.3 + this.random.nextDouble() * 0.6;
         double mz = oz * 0.1;
         this.level().addParticle(ParticleHelper.FIERY_SMOKE, x + ox, y + oy, z + oz, mx, my, mz);
      }

      for (int i = 0; i < emberDensity; i++) {
         double ox = (this.random.nextDouble() * 2.0 - 1.0) * (double)eruptionRadius * 0.6;
         double oy = this.random.nextDouble() * (double)eruptionRadius * 0.2;
         double oz = (this.random.nextDouble() * 2.0 - 1.0) * (double)eruptionRadius * 0.6;
         double mx = ox * 0.15;
         double my = 0.5 + this.random.nextDouble() * 0.8;
         double mz = oz * 0.15;
         this.level().addParticle(ParticleHelper.EMBERS, x + ox, y + oy, z + oz, mx, my, mz);
      }

      for (int i = 0; i < lavaDensity; i++) {
         double ox = (this.random.nextDouble() * 2.0 - 1.0) * (double)eruptionRadius;
         double oz = (this.random.nextDouble() * 2.0 - 1.0) * (double)eruptionRadius;
         double my = 0.4 + this.random.nextDouble() * 0.8;
         this.level().addParticle(ParticleTypes.LAVA, x + ox, y + 0.05, z + oz, 0.0, my, 0.0);
      }
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean ignoreExplosion() {
      return true;
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("Damage", this.getDamage());
      tag.putInt("WindupTime", this.getWindupTime());
      tag.putBoolean("HasDamaged", this.hasDamaged);
      tag.putBoolean("PlaySounds", this.shouldPlaySounds());
      if (this.ownerUuid != null) {
         tag.putUUID("Owner", this.ownerUuid);
      }

      tag.putFloat("HpDamage", this.getHpDamage());
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setDamage(tag.getFloat("Damage"));
      this.setWindupTime(tag.getInt("WindupTime"));
      this.hasDamaged = tag.getBoolean("HasDamaged");
      this.setPlaySounds(tag.getBoolean("PlaySounds"));
      if (tag.hasUUID("Owner")) {
         this.ownerUuid = tag.getUUID("Owner");
      }

      this.setHpDamage(tag.getFloat("HpDamage"));
   }
}
