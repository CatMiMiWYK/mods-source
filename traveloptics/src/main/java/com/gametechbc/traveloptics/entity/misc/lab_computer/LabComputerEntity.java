package com.gametechbc.traveloptics.entity.misc.lab_computer;

import com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack.SystemHackLevels;
import com.gametechbc.traveloptics.api.system_hack.ISystemHackProgressEntity;
import com.gametechbc.traveloptics.api.system_hack.SystemHackLevel;
import com.gametechbc.traveloptics.init.TravelopticsCriteriaTriggers;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.network.OpenLabComputerPacket;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LabComputerEntity extends PathfinderMob implements GeoEntity, ISystemHackProgressEntity {
   private static final int INTERACT_COOLDOWN_TICKS = 20;
   private static final String REWARD_TABLE_TAG = "HackRewardTables";
   private static final String PROGRESS_TAG = "SystemHackProgress";
   private static final EntityDataAccessor<Integer> INTERACT_COOLDOWN = SynchedEntityData.defineId(LabComputerEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> VERIFIED = SynchedEntityData.defineId(LabComputerEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
   private final Map<String, ResourceLocation> hackRewardOverrides = new HashMap<>();
   private final Map<UUID, Integer> hackProgress = new HashMap<>();

   public LabComputerEntity(EntityType<LabComputerEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.noPhysics = false;
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1024.0).add(Attributes.KNOCKBACK_RESISTANCE, 100.0).add(Attributes.MOVEMENT_SPEED, 0.0);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(INTERACT_COOLDOWN, 0);
      builder.define(VERIFIED, false);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("InteractCooldown", this.getInteractCooldown());
      tag.putBoolean("Verified", this.isVerified());
      ListTag progressList = new ListTag();
      this.hackProgress.forEach((playerId, completed) -> {
         CompoundTag entry = new CompoundTag();
         entry.putUUID("Player", playerId);
         entry.putInt("Level", completed);
         progressList.add(entry);
      });
      tag.put("SystemHackProgress", progressList);
      if (!this.hackRewardOverrides.isEmpty()) {
         CompoundTag rewards = new CompoundTag();
         this.hackRewardOverrides.forEach((levelId, table) -> rewards.putString(levelId, table.toString()));
         tag.put("HackRewardTables", rewards);
      }
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("InteractCooldown")) {
         this.setInteractCooldown(tag.getInt("InteractCooldown"));
      }

      if (tag.contains("Verified")) {
         this.setVerified(tag.getBoolean("Verified"));
      }

      this.hackProgress.clear();
      if (tag.contains("SystemHackProgress", 9)) {
         ListTag progressList = tag.getList("SystemHackProgress", 10);

         for (int i = 0; i < progressList.size(); i++) {
            CompoundTag entry = progressList.getCompound(i);
            if (entry.hasUUID("Player")) {
               this.hackProgress.put(entry.getUUID("Player"), clampLevel(entry.getInt("Level")));
            }
         }
      }

      this.hackRewardOverrides.clear();
      if (tag.contains("HackRewardTables")) {
         CompoundTag rewards = tag.getCompound("HackRewardTables");

         for (String levelId : rewards.getAllKeys()) {
            ResourceLocation table = ResourceLocation.tryParse(rewards.getString(levelId));
            if (table != null) {
               this.hackRewardOverrides.put(levelId, table);
            }
         }
      }
   }

   public int getInteractCooldown() {
      return (Integer)this.entityData.get(INTERACT_COOLDOWN);
   }

   public void setInteractCooldown(int ticks) {
      this.entityData.set(INTERACT_COOLDOWN, ticks);
   }

   public boolean isOnInteractCooldown() {
      return this.getInteractCooldown() > 0;
   }

   private void tickInteractCooldown() {
      if (this.getInteractCooldown() > 0) {
         this.setInteractCooldown(this.getInteractCooldown() - 1);
      }
   }

   public boolean isVerified() {
      return (Boolean)this.entityData.get(VERIFIED);
   }

   public void setVerified(boolean verified) {
      this.entityData.set(VERIFIED, verified);
   }

   @Override
   public int getCompletedHackLevels(UUID playerId) {
      return this.hackProgress.getOrDefault(playerId, 0);
   }

   @Override
   public void setCompletedHackLevels(UUID playerId, int completed) {
      this.hackProgress.put(playerId, clampLevel(completed));
   }

   @Override
   public ResourceLocation getHackRewardTable(SystemHackLevel level) {
      ResourceLocation override = this.hackRewardOverrides.get(level.id());
      return override != null ? override : level.rewardTable();
   }

   private static int clampLevel(int completed) {
      return Math.max(0, Math.min(completed, SystemHackLevels.count()));
   }

   public void setHackRewardTable(String levelId, ResourceLocation table) {
      if (table == null) {
         this.hackRewardOverrides.remove(levelId);
      } else {
         this.hackRewardOverrides.put(levelId, table);
      }
   }

   public void clearHackRewardTables() {
      this.hackRewardOverrides.clear();
   }

   public void resetHackProgress(UUID playerId) {
      this.hackProgress.remove(playerId);
   }

   public void resetAllHackProgress() {
      this.hackProgress.clear();
   }

   public boolean hasCompletedAllHackLevels(UUID playerId) {
      return this.getCompletedHackLevels(playerId) >= SystemHackLevels.count();
   }

   public void tick() {
      super.tick();
      this.tickInteractCooldown();
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.level().isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (this.isOnInteractCooldown()) {
         return InteractionResult.PASS;
      } else {
         if (player instanceof ServerPlayer serverPlayer) {
            this.setInteractCooldown(20);
            TravelopticsMessages.sendToPlayer(
               new OpenLabComputerPacket(this.getId(), this.getCompletedHackLevels(serverPlayer.getUUID()), this.isVerified()), serverPlayer
            );
            TravelopticsCriteriaTriggers.EVENT.get().trigger(serverPlayer, "access_lab_computer");
         }

         return InteractionResult.SUCCESS;
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public boolean isPickable() {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   public boolean isPersistenceRequired() {
      return true;
   }

   public boolean isInvulnerable() {
      return true;
   }

   public void travel(Vec3 travelVector) {
   }

   public void knockback(double strength, double x, double z) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.animCache;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "idle", 0, this::animationPredicate)});
   }

   private PlayState animationPredicate(AnimationState<LabComputerEntity> event) {
      event.getController().setAnimation(RawAnimation.begin().thenLoop("idle"));
      return PlayState.CONTINUE;
   }
}
