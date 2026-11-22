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

public class TOScreenFlashEntity extends Entity {
   private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(TOScreenFlashEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> INTENSITY = SynchedEntityData.defineId(TOScreenFlashEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> FADE_IN_DURATION = SynchedEntityData.defineId(TOScreenFlashEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> PEAK_DURATION = SynchedEntityData.defineId(TOScreenFlashEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FADE_OUT_DURATION = SynchedEntityData.defineId(TOScreenFlashEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(TOScreenFlashEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> LESSEN_DISTANCE_FALLOFF = SynchedEntityData.defineId(
      TOScreenFlashEntity.class, EntityDataSerializers.BOOLEAN
   );

   public TOScreenFlashEntity(EntityType<?> type, Level world) {
      super(type, world);
   }

   public TOScreenFlashEntity(
      Level world,
      Vec3 position,
      float radius,
      float intensity,
      int fadeInDuration,
      int peakDuration,
      int fadeOutDuration,
      int color,
      boolean lessenDistanceFalloff
   ) {
      super((EntityType)TravelopticsEntities.SCREEN_FLASH.get(), world);
      this.setRadius(radius);
      this.setIntensity(intensity);
      this.setFadeInDuration(fadeInDuration);
      this.setPeakDuration(peakDuration);
      this.setFadeOutDuration(fadeOutDuration);
      this.setColor(color);
      this.setLessenDistanceFalloff(lessenDistanceFalloff);
      this.setPos(position.x, position.y, position.z);
   }

   @OnlyIn(Dist.CLIENT)
   public float getFlashAlpha(Player player, float delta) {
      float ticksElapsed = (float)this.tickCount + delta;
      int fadeInDur = this.getFadeInDuration();
      int peakDur = this.getPeakDuration();
      int fadeOutDur = this.getFadeOutDuration();
      Vec3 playerPos = player.getEyePosition(delta);
      double distance = this.position().distanceTo(playerPos);
      if (distance > (double)this.getRadius()) {
         return 0.0F;
      } else {
         float baseIntensity = this.getIntensity();
         if (this.isLessenDistanceFalloff()) {
            float distanceFalloff = (float)Math.max(0.0, 1.0 - distance / (double)this.getRadius());
            baseIntensity *= distanceFalloff;
         }

         if (ticksElapsed < (float)fadeInDur) {
            if (fadeInDur == 0) {
               return baseIntensity;
            } else {
               float fadeInProgress = ticksElapsed / (float)fadeInDur;
               return baseIntensity * fadeInProgress;
            }
         } else if (ticksElapsed < (float)(fadeInDur + peakDur)) {
            return baseIntensity;
         } else if (ticksElapsed < (float)(fadeInDur + peakDur + fadeOutDur)) {
            if (fadeOutDur == 0) {
               return 0.0F;
            } else {
               float fadeOutStart = (float)(fadeInDur + peakDur);
               float timeInFadeOut = ticksElapsed - fadeOutStart;
               float fadeOutProgress = timeInFadeOut / (float)fadeOutDur;
               return baseIntensity * (1.0F - fadeOutProgress);
            }
         } else {
            return 0.0F;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public int getFlashColor() {
      return this.getColor();
   }

   public void tick() {
      super.tick();
      int totalDuration = this.getFadeInDuration() + this.getPeakDuration() + this.getFadeOutDuration();
      if (this.tickCount > totalDuration) {
         this.discard();
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(RADIUS, 10.0F);
      builder.define(INTENSITY, 0.8F);
      builder.define(FADE_IN_DURATION, 3);
      builder.define(PEAK_DURATION, 2);
      builder.define(FADE_OUT_DURATION, 10);
      builder.define(COLOR, 16777215);
      builder.define(LESSEN_DISTANCE_FALLOFF, false);
   }

   public float getRadius() {
      return (Float)this.entityData.get(RADIUS);
   }

   public void setRadius(float radius) {
      this.entityData.set(RADIUS, radius);
   }

   public float getIntensity() {
      return (Float)this.entityData.get(INTENSITY);
   }

   public void setIntensity(float intensity) {
      this.entityData.set(INTENSITY, intensity);
   }

   public int getFadeInDuration() {
      return (Integer)this.entityData.get(FADE_IN_DURATION);
   }

   public void setFadeInDuration(int duration) {
      this.entityData.set(FADE_IN_DURATION, duration);
   }

   public int getPeakDuration() {
      return (Integer)this.entityData.get(PEAK_DURATION);
   }

   public void setPeakDuration(int duration) {
      this.entityData.set(PEAK_DURATION, duration);
   }

   public int getFadeOutDuration() {
      return (Integer)this.entityData.get(FADE_OUT_DURATION);
   }

   public void setFadeOutDuration(int duration) {
      this.entityData.set(FADE_OUT_DURATION, duration);
   }

   public int getColor() {
      return (Integer)this.entityData.get(COLOR);
   }

   public void setColor(int color) {
      this.entityData.set(COLOR, color);
   }

   public boolean isLessenDistanceFalloff() {
      return (Boolean)this.entityData.get(LESSEN_DISTANCE_FALLOFF);
   }

   public void setLessenDistanceFalloff(boolean lessen) {
      this.entityData.set(LESSEN_DISTANCE_FALLOFF, lessen);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.setRadius(compound.getFloat("radius"));
      this.setIntensity(compound.getFloat("intensity"));
      this.setFadeInDuration(compound.getInt("fade_in_duration"));
      this.setPeakDuration(compound.getInt("peak_duration"));
      this.setFadeOutDuration(compound.getInt("fade_out_duration"));
      this.setColor(compound.getInt("color"));
      this.setLessenDistanceFalloff(compound.getBoolean("lessen_distance_falloff"));
      this.tickCount = compound.getInt("ticks_existed");
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putFloat("radius", this.getRadius());
      compound.putFloat("intensity", this.getIntensity());
      compound.putInt("fade_in_duration", this.getFadeInDuration());
      compound.putInt("peak_duration", this.getPeakDuration());
      compound.putInt("fade_out_duration", this.getFadeOutDuration());
      compound.putInt("color", this.getColor());
      compound.putBoolean("lessen_distance_falloff", this.isLessenDistanceFalloff());
      compound.putInt("ticks_existed", this.tickCount);
   }

   public static void createScreenFlash(
      Level world,
      Vec3 position,
      float radius,
      float intensity,
      int fadeInDuration,
      int peakDuration,
      int fadeOutDuration,
      int color,
      boolean lessenDistanceFalloff
   ) {
      if (!world.isClientSide) {
         TOScreenFlashEntity flash = new TOScreenFlashEntity(
            world, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, color, lessenDistanceFalloff
         );
         world.addFreshEntity(flash);
      }
   }

   public static void createWhiteFlash(
      Level world, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean lessenDistanceFalloff
   ) {
      createScreenFlash(world, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, 16777215, lessenDistanceFalloff);
   }

   public static void createFlashbang(Level world, Vec3 position, float radius, boolean lessenDistanceFalloff) {
      createScreenFlash(world, position, radius, 0.9F, 1, 3, 20, 16777215, lessenDistanceFalloff);
   }
}
