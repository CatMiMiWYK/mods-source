package com.gametechbc.traveloptics.entity.visual;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TOScreenShakeEntity extends Entity {
   private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(TOScreenShakeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> MAGNITUDE = SynchedEntityData.defineId(TOScreenShakeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(TOScreenShakeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FADE_DURATION = SynchedEntityData.defineId(TOScreenShakeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FADE_IN_DURATION = SynchedEntityData.defineId(TOScreenShakeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> FADE_OUT_IN_DISTANCE = SynchedEntityData.defineId(
      TOScreenShakeEntity.class, EntityDataSerializers.BOOLEAN
   );

   public TOScreenShakeEntity(EntityType<?> type, Level world) {
      super(type, world);
   }

   public TOScreenShakeEntity(
      Level world, Vec3 position, float radius, float magnitude, int duration, int fadeInDuration, int fadeOutDuration, boolean fadeOutInDistance
   ) {
      super((EntityType)TravelopticsEntities.SCREEN_SHAKE.get(), world);
      this.setRadius(radius);
      this.setMagnitude(magnitude);
      this.setDuration(duration);
      this.setFadeInDuration(fadeInDuration);
      this.setFadeDuration(fadeOutDuration);
      this.setFadeOutInDistance(fadeOutInDistance);
      this.setPos(position.x, position.y, position.z);
   }

   @OnlyIn(Dist.CLIENT)
   public float getShakeAmount(Player player, float delta) {
      float ticksDelta = (float)this.tickCount + delta;
      float fadeInDur = (float)this.getFadeInDuration();
      float duration = (float)this.getDuration();
      float fadeDur = (float)this.getFadeDuration();
      float magnitude = this.getMagnitude();
      float baseAmount;
      if (ticksDelta < fadeInDur) {
         float progress = ticksDelta / fadeInDur;
         baseAmount = progress * progress * magnitude;
      } else if (ticksDelta < fadeInDur + duration) {
         baseAmount = magnitude;
      } else if (ticksDelta < fadeInDur + duration + fadeDur) {
         float timeFrac = 1.0F - (ticksDelta - fadeInDur - duration) / (fadeDur + 1.0F);
         baseAmount = timeFrac * timeFrac * magnitude;
      } else {
         baseAmount = 0.0F;
      }

      Vec3 playerPos = player.getEyePosition(delta);
      double distance = this.position().distanceTo(playerPos);
      float minStrengthFactor = 0.1F;
      float falloffStart = 0.7F * this.getRadius();
      float distanceFactor;
      if (this.getFadeOutInDistance()) {
         if (distance <= (double)falloffStart) {
            distanceFactor = 1.0F;
         } else if (distance >= (double)this.getRadius()) {
            distanceFactor = minStrengthFactor;
         } else {
            distanceFactor = minStrengthFactor + (float)((double)this.getRadius() - distance) / (this.getRadius() - falloffStart) * (1.0F - minStrengthFactor);
         }
      } else {
         distanceFactor = distance <= (double)this.getRadius() ? 1.0F : 0.0F;
      }

      return distance <= (double)this.getRadius() ? baseAmount * distanceFactor : 0.0F;
   }

   public void tick() {
      super.tick();
      int totalDuration = this.getFadeInDuration() + this.getDuration() + this.getFadeDuration();
      if (this.tickCount > totalDuration) {
         this.discard();
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(RADIUS, 10.0F);
      builder.define(MAGNITUDE, 1.0F);
      builder.define(DURATION, 0);
      builder.define(FADE_DURATION, 5);
      builder.define(FADE_IN_DURATION, 0);
      builder.define(FADE_OUT_IN_DISTANCE, false);
   }

   public float getRadius() {
      return (Float)this.entityData.get(RADIUS);
   }

   public void setRadius(float radius) {
      this.entityData.set(RADIUS, radius);
   }

   public float getMagnitude() {
      return (Float)this.entityData.get(MAGNITUDE);
   }

   public void setMagnitude(float magnitude) {
      this.entityData.set(MAGNITUDE, magnitude);
   }

   public int getDuration() {
      return (Integer)this.entityData.get(DURATION);
   }

   public void setDuration(int duration) {
      this.entityData.set(DURATION, duration);
   }

   public int getFadeDuration() {
      return (Integer)this.entityData.get(FADE_DURATION);
   }

   public void setFadeDuration(int fadeDuration) {
      this.entityData.set(FADE_DURATION, fadeDuration);
   }

   public int getFadeInDuration() {
      return (Integer)this.entityData.get(FADE_IN_DURATION);
   }

   public void setFadeInDuration(int fadeInDuration) {
      this.entityData.set(FADE_IN_DURATION, fadeInDuration);
   }

   public boolean getFadeOutInDistance() {
      return (Boolean)this.entityData.get(FADE_OUT_IN_DISTANCE);
   }

   public void setFadeOutInDistance(boolean fadeOutInDistance) {
      this.entityData.set(FADE_OUT_IN_DISTANCE, fadeOutInDistance);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.setRadius(compound.getFloat("radius"));
      this.setMagnitude(compound.getFloat("magnitude"));
      this.setDuration(compound.getInt("duration"));
      this.setFadeDuration(compound.getInt("fade_duration"));
      this.setFadeInDuration(compound.getInt("fade_in_duration"));
      this.setFadeOutInDistance(compound.getBoolean("fade_out_in_distance"));
      this.tickCount = compound.getInt("ticks_existed");
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putFloat("radius", this.getRadius());
      compound.putFloat("magnitude", this.getMagnitude());
      compound.putInt("duration", this.getDuration());
      compound.putInt("fade_duration", this.getFadeDuration());
      compound.putInt("fade_in_duration", this.getFadeInDuration());
      compound.putBoolean("fade_out_in_distance", this.getFadeOutInDistance());
      compound.putInt("ticks_existed", this.tickCount);
   }

   public static void createScreenShake(
      Level world, Vec3 position, float radius, float magnitude, int duration, int fadeInDuration, int fadeOutDuration, boolean fadeOutInDistance
   ) {
      if (!world.isClientSide) {
         TOScreenShakeEntity screenShake = new TOScreenShakeEntity(
            world, position, radius, magnitude, duration, fadeInDuration, fadeOutDuration, fadeOutInDistance
         );
         world.addFreshEntity(screenShake);
      }
   }
}
