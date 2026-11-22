package com.gametechbc.traveloptics.entity.visual.attack_indicator;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;

public class AttackIndicatorRadiusEntity extends Entity {
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(
      AttackIndicatorRadiusEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Boolean> DATA_FOLLOW_OWNER = SynchedEntityData.defineId(
      AttackIndicatorRadiusEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> DATA_REVERSE = SynchedEntityData.defineId(
      AttackIndicatorRadiusEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Float> DATA_OUTER_ALPHA = SynchedEntityData.defineId(
      AttackIndicatorRadiusEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_INNER_ALPHA = SynchedEntityData.defineId(
      AttackIndicatorRadiusEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Boolean> DATA_FADE_IN = SynchedEntityData.defineId(
      AttackIndicatorRadiusEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> DATA_FADE_OUT = SynchedEntityData.defineId(
      AttackIndicatorRadiusEntity.class, EntityDataSerializers.BOOLEAN
   );
   @Nullable
   private UUID ownerUUID;
   @Nullable
   private Entity cachedOwner;

   public AttackIndicatorRadiusEntity(EntityType<AttackIndicatorRadiusEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.blocksBuilding = false;
      this.noCulling = true;
   }

   public static AttackIndicatorRadiusEntity createIndicator(
      Level level, double x, double y, double z, @Nullable Entity owner, float radius, int duration, int color
   ) {
      AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity(
         TravelopticsEntities.ATTACK_INDICATOR_RADIUS.get(), level
      );
      indicator.setPos(x, y, z);
      indicator.setRadius(radius);
      indicator.setDuration(duration);
      indicator.setColor(color);
      if (owner != null) {
         indicator.setOwner(owner);
      }

      level.addFreshEntity(indicator);
      return indicator;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_RADIUS, 3.0F);
      builder.define(DATA_COLOR, 16711680);
      builder.define(DATA_DURATION, 100);
      builder.define(DATA_FOLLOW_OWNER, false);
      builder.define(DATA_REVERSE, false);
      builder.define(DATA_OUTER_ALPHA, 0.2F);
      builder.define(DATA_INNER_ALPHA, 0.35F);
      builder.define(DATA_FADE_IN, false);
      builder.define(DATA_FADE_OUT, false);
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putInt("Age", this.tickCount);
      compound.putInt("Duration", this.getDuration());
      compound.putFloat("Radius", this.getRadius());
      compound.putInt("Color", this.getColor());
      compound.putBoolean("FollowOwner", this.shouldFollowOwner());
      compound.putBoolean("Reverse", this.isReverse());
      compound.putFloat("OuterAlpha", this.getOuterAlpha());
      compound.putFloat("InnerAlpha", this.getInnerAlpha());
      if (this.ownerUUID != null) {
         compound.putUUID("Owner", this.ownerUUID);
      }

      compound.putBoolean("FadeIn", this.shouldFadeIn());
      compound.putBoolean("FadeOut", this.shouldFadeOut());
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

      if (compound.contains("FollowOwner")) {
         this.setFollowOwner(compound.getBoolean("FollowOwner"));
      }

      if (compound.contains("Reverse")) {
         this.setReverse(compound.getBoolean("Reverse"));
      }

      if (compound.contains("OuterAlpha")) {
         this.setOuterAlpha(compound.getFloat("OuterAlpha"));
      }

      if (compound.contains("InnerAlpha")) {
         this.setInnerAlpha(compound.getFloat("InnerAlpha"));
      }

      if (compound.hasUUID("Owner")) {
         this.ownerUUID = compound.getUUID("Owner");
      }

      if (compound.contains("FadeIn")) {
         this.setFadeIn(compound.getBoolean("FadeIn"));
      }

      if (compound.contains("FadeOut")) {
         this.setFadeOut(compound.getBoolean("FadeOut"));
      }
   }

   public void tick() {
      super.tick();
      if (this.tickCount >= this.getDuration()) {
         this.discard();
      } else {
         if (this.shouldFollowOwner()) {
            Entity owner = this.getOwner();
            if (owner != null && owner.isAlive()) {
               this.setPos(owner.getX(), owner.getY(), owner.getZ());
            }
         }

         this.setDeltaMovement(0.0, 0.0, 0.0);
      }
   }

   public void setRadius(float radius) {
      this.getEntityData().set(DATA_RADIUS, Math.max(0.0F, radius));
   }

   public float getRadius() {
      return (Float)this.getEntityData().get(DATA_RADIUS);
   }

   public void setColor(int hexColor) {
      this.getEntityData().set(DATA_COLOR, hexColor);
   }

   public int getColor() {
      return (Integer)this.getEntityData().get(DATA_COLOR);
   }

   public float[] getRGBColor() {
      int color = this.getColor();
      float r = (float)(color >> 16 & 0xFF) / 255.0F;
      float g = (float)(color >> 8 & 0xFF) / 255.0F;
      float b = (float)(color & 0xFF) / 255.0F;
      return new float[]{r, g, b};
   }

   public void setDuration(int duration) {
      this.getEntityData().set(DATA_DURATION, Math.max(1, duration));
   }

   public int getDuration() {
      return (Integer)this.getEntityData().get(DATA_DURATION);
   }

   public void setOuterAlpha(float alpha) {
      this.getEntityData().set(DATA_OUTER_ALPHA, Mth.clamp(alpha, 0.0F, 1.0F));
   }

   public float getOuterAlpha() {
      return (Float)this.getEntityData().get(DATA_OUTER_ALPHA);
   }

   public void setInnerAlpha(float alpha) {
      this.getEntityData().set(DATA_INNER_ALPHA, Mth.clamp(alpha, 0.0F, 1.0F));
   }

   public float getInnerAlpha() {
      return (Float)this.getEntityData().get(DATA_INNER_ALPHA);
   }

   public void setFollowOwner(boolean follow) {
      this.getEntityData().set(DATA_FOLLOW_OWNER, follow);
   }

   public boolean shouldFollowOwner() {
      return (Boolean)this.getEntityData().get(DATA_FOLLOW_OWNER);
   }

   public void setReverse(boolean reverse) {
      this.getEntityData().set(DATA_REVERSE, reverse);
   }

   public boolean isReverse() {
      return (Boolean)this.getEntityData().get(DATA_REVERSE);
   }

   public void setOwner(@Nullable Entity owner) {
      if (owner != null) {
         this.ownerUUID = owner.getUUID();
         this.cachedOwner = owner;
      }
   }

   @Nullable
   public Entity getOwner() {
      if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
         return this.cachedOwner;
      } else if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
         this.cachedOwner = serverLevel.getEntity(this.ownerUUID);
         return this.cachedOwner;
      } else {
         return null;
      }
   }

   @Nullable
   public UUID getOwnerUUID() {
      return this.ownerUUID;
   }

   public void setFadeIn(boolean fadeIn) {
      this.getEntityData().set(DATA_FADE_IN, fadeIn);
   }

   public boolean shouldFadeIn() {
      return (Boolean)this.getEntityData().get(DATA_FADE_IN);
   }

   public void setFadeOut(boolean fadeOut) {
      this.getEntityData().set(DATA_FADE_OUT, fadeOut);
   }

   public boolean shouldFadeOut() {
      return (Boolean)this.getEntityData().get(DATA_FADE_OUT);
   }

   public float getFadeMultiplier(float partialTicks) {
      float progress = ((float)this.tickCount + partialTicks) / (float)this.getDuration();
      float multiplier = 1.0F;
      if (this.shouldFadeIn() && progress < 0.1F) {
         multiplier *= progress / 0.1F;
      }

      if (this.shouldFadeOut() && progress > 0.95F) {
         multiplier *= (1.0F - progress) / 0.05F;
      }

      return Mth.clamp(multiplier, 0.0F, 1.0F);
   }

   public void setAlpha(float outerAlpha, float innerAlpha) {
      this.setOuterAlpha(outerAlpha);
      this.setInnerAlpha(innerAlpha);
   }

   public void setFading(boolean fadeIn, boolean fadeOut) {
      this.setFadeIn(fadeIn);
      this.setFadeOut(fadeOut);
   }

   public void refreshDimensions() {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      super.refreshDimensions();
      this.setPos(x, y, z);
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
