package com.gametechbc.traveloptics.entity.visual.end_portal_visual;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;

public class EndPortalVisualEntity extends Entity {
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(EndPortalVisualEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(EndPortalVisualEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(EndPortalVisualEntity.class, EntityDataSerializers.INT);
   private static final int OPEN_DURATION = 10;
   private static final int CLOSE_DURATION = 10;
   @Nullable
   private UUID ownerUUID;
   @Nullable
   private Entity cachedOwner;

   public EndPortalVisualEntity(EntityType<EndPortalVisualEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.blocksBuilding = false;
      this.noCulling = true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_RADIUS, 8.0F);
      builder.define(DATA_DURATION, 200);
      builder.define(DATA_COLOR, 52479);
   }

   public void tick() {
      super.tick();
      if (this.tickCount >= this.getDuration()) {
         this.discard();
      } else {
         this.setDeltaMovement(0.0, 0.0, 0.0);
      }
   }

   public float getScaleMultiplier(float partialTicks) {
      float age = (float)this.tickCount + partialTicks;
      float duration = (float)this.getDuration();
      if (age < 10.0F) {
         float progress = age / 10.0F;
         return progress * progress;
      } else if (age > duration - 10.0F) {
         float remainingTime = duration - age;
         float progress = remainingTime / 10.0F;
         return progress * progress;
      } else {
         return 1.0F;
      }
   }

   public float getAlphaMultiplier(float partialTicks) {
      float age = (float)this.tickCount + partialTicks;
      float duration = (float)this.getDuration();
      if (age < 10.0F) {
         return Mth.clamp(age / 10.0F, 0.0F, 1.0F);
      } else if (age > duration - 10.0F) {
         float remainingTime = duration - age;
         return Mth.clamp(remainingTime / 10.0F, 0.0F, 1.0F);
      } else {
         return 1.0F;
      }
   }

   public void setRadius(float radius) {
      this.getEntityData().set(DATA_RADIUS, Math.max(0.0F, radius));
   }

   public float getRadius() {
      return (Float)this.getEntityData().get(DATA_RADIUS);
   }

   public void setDuration(int duration) {
      this.getEntityData().set(DATA_DURATION, Math.max(1, duration));
   }

   public int getDuration() {
      return (Integer)this.getEntityData().get(DATA_DURATION);
   }

   public void setColor(int intHex) {
      this.getEntityData().set(DATA_COLOR, intHex);
   }

   public int getColor() {
      return (Integer)this.getEntityData().get(DATA_COLOR);
   }

   public float getColorR() {
      return (float)(this.getColor() >> 16 & 0xFF) / 255.0F;
   }

   public float getColorG() {
      return (float)(this.getColor() >> 8 & 0xFF) / 255.0F;
   }

   public float getColorB() {
      return (float)(this.getColor() & 0xFF) / 255.0F;
   }

   public void setOwner(@Nullable Entity owner) {
      if (owner != null) {
         this.ownerUUID = owner.getUUID();
         this.cachedOwner = owner;
      }
   }

   @Nullable
   public Entity getOwner() {
      return this.cachedOwner;
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putInt("Age", this.tickCount);
      compound.putInt("Duration", this.getDuration());
      compound.putFloat("Radius", this.getRadius());
      compound.putInt("Color", this.getColor());
      if (this.ownerUUID != null) {
         compound.putUUID("Owner", this.ownerUUID);
      }
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.tickCount = compound.getInt("Age");
      if (compound.contains("Duration")) {
         this.setDuration(compound.getInt("Duration"));
      }

      if (compound.contains("Radius")) {
         this.setRadius(compound.getFloat("Radius"));
      }

      if (compound.contains("Color")) {
         this.setColor(compound.getInt("Color"));
      }

      if (compound.hasUUID("Owner")) {
         this.ownerUUID = compound.getUUID("Owner");
      }
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPushedByFluid(FluidType type) {
      return false;
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean ignoreExplosion() {
      return true;
   }

   public boolean isPickable() {
      return false;
   }
}
