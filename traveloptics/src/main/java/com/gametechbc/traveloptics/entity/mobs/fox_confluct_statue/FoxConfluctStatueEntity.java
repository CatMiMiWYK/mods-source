package com.gametechbc.traveloptics.entity.mobs.fox_confluct_statue;

import com.gametechbc.traveloptics.entity.mobs.confluct.ConfluctAcidEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarAquaParticleOptions;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarFireParticleOptions;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarNatureParticleOptions;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsColors;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class FoxConfluctStatueEntity extends Mob implements GeoEntity {
   private static final EntityDataAccessor<Boolean> ACTIVE = SynchedEntityData.defineId(FoxConfluctStatueEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> CURRENT_DIFFICULTY = SynchedEntityData.defineId(
      FoxConfluctStatueEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Boolean> HAS_DONE_FIRST_SPAWN = SynchedEntityData.defineId(
      FoxConfluctStatueEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(FoxConfluctStatueEntity.class, EntityDataSerializers.INT);
   private static final double PLAYER_SCAN_RADIUS = 24.0;
   private static final double CONTAINMENT_RADIUS = 24.0;
   private static final double TELEPORT_RADIUS = 26.0;
   private static final int GLOW_DURATION = 40;
   private static final int GRACE_PERIOD_TICKS = 200;
   private static final int WARN_INTERVAL_TICKS = 20;
   private static final int BOSS_MSG_DURATION = 140;
   private static final double BOSS_MSG_RANGE = 32.0;
   private static final int AREA_MARKER_DURATION = 80;
   private static final int CLEARED_MSG_COLOR = TravelopticsColors.rgbToARGB(2575891, 0.5F);
   private static final int BOSS_MSG_COLOR = TravelopticsColors.rgbToARGB(7544867, 0.5F);
   private static final int SUMMON_DURATION = 100;
   private static final int STAR_TICK = 84;
   private static final int SPAWN_TICK = 100;
   private static final double SPAWN_MIN_R = 3.0;
   private static final double SPAWN_MAX_R = 7.199999999999999;
   private static final float MOB_WIDTH_HALF = 1.0F;
   private static final float MOB_HEIGHT = 3.0F;
   private int summonTick = 0;
   private Vec3 pendingSpawnPos = null;
   private int pendingDifficulty = 0;
   private UUID pendingTriggerPlayerUUID = null;
   private final List<UUID> trackedConflucts = new ArrayList<>();
   private UUID triggerPlayerUUID = null;
   private int outOfRangeTicks = -1;
   private boolean triggerOutOfRange = false;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final RawAnimation sitAnim = RawAnimation.begin().thenLoop("pose_sit");

   public FoxConfluctStatueEntity(EntityType<FoxConfluctStatueEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   public static Builder prepareAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.0);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACTIVE, false);
      builder.define(CURRENT_DIFFICULTY, 0);
      builder.define(HAS_DONE_FIRST_SPAWN, false);
      builder.define(ELEMENT, 0);
   }

   public boolean isActive() {
      return (Boolean)this.entityData.get(ACTIVE);
   }

   public int getCurrentDifficulty() {
      return (Integer)this.entityData.get(CURRENT_DIFFICULTY);
   }

   public boolean hasDoneFirstSpawn() {
      return (Boolean)this.entityData.get(HAS_DONE_FIRST_SPAWN);
   }

   private void setActive(boolean value) {
      this.entityData.set(ACTIVE, value);
   }

   private void setCurrentDifficulty(int value) {
      this.entityData.set(CURRENT_DIFFICULTY, value);
   }

   private void setHasDoneFirstSpawn(boolean value) {
      this.entityData.set(HAS_DONE_FIRST_SPAWN, value);
   }

   public boolean isSummoning() {
      return this.pendingSpawnPos != null;
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
   }

   protected void registerGoals() {
   }

   private static String formatMultiplier(int difficulty) {
      return difficulty <= 1 ? "1.0x" : String.format("%.1fx", 1.0 + (double)(difficulty - 1) * 0.5);
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.level().isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (!player.canBreatheUnderwater()) {
         if (!this.hasDoneFirstSpawn()) {
            player.displayClientMessage(Component.translatable("entity.traveloptics.fox_confluct_statue.message.not_awakened").withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS;
         } else if (this.isActive()) {
            this.applyGlowToTracked();
            player.displayClientMessage(Component.translatable("entity.traveloptics.fox_confluct_statue.message.still_active").withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS;
         } else {
            int previewDiff = this.getCurrentDifficulty() + 1;
            player.sendSystemMessage(
               Component.translatable(
                     "entity.traveloptics.fox_confluct_statue.message.next_difficulty_preview", new Object[]{previewDiff, formatMultiplier(previewDiff)}
                  )
                  .withStyle(ChatFormatting.RED)
            );
            return InteractionResult.SUCCESS;
         }
      } else if (!this.hasDoneFirstSpawn()) {
         player.displayClientMessage(Component.translatable("entity.traveloptics.fox_confluct_statue.message.not_awakened").withStyle(ChatFormatting.RED), true);
         return InteractionResult.SUCCESS;
      } else if (this.isActive()) {
         player.displayClientMessage(Component.translatable("entity.traveloptics.fox_confluct_statue.message.still_active").withStyle(ChatFormatting.RED), true);
         return InteractionResult.SUCCESS;
      } else {
         this.spawnConfluct(player);
         return InteractionResult.SUCCESS;
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.isAlive()) {
         if (this.isSummoning()) {
            this.summonTick++;
            this.handleSummonSequence(this.summonTick);
         }

         if (this.isActive() && this.triggerPlayerUUID != null) {
            this.tickPlayerLeash();
         }

         if (this.tickCount % 60 == 0 && this.isActive()) {
            this.spawnAreaMarker();
         }

         if (this.tickCount % 20 == 0) {
            this.pruneDeadConflucts();
            this.enforceContainment();
            if (this.isActive() && !this.isSummoning() && this.trackedConflucts.isEmpty()) {
               this.onConfluctDefeated();
            }

            if (!this.hasDoneFirstSpawn() && !this.isActive() && !this.isSummoning()) {
               List<Player> nearby = this.level()
                  .getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), px -> !px.isCreative() && !px.isSpectator() && this.hasLineOfSight(px));
               if (!nearby.isEmpty()) {
                  Player closest = nearby.get(0);
                  double best = closest.distanceToSqr(this);

                  for (Player p : nearby) {
                     double d = p.distanceToSqr(this);
                     if (d < best) {
                        best = d;
                        closest = p;
                     }
                  }

                  this.spawnConfluct(closest);
                  this.setHasDoneFirstSpawn(true);
               }
            }
         }
      }
   }

   private void tickPlayerLeash() {
      if (this.level() instanceof ServerLevel serverLevel) {
         Player trigger = serverLevel.getPlayerByUUID(this.triggerPlayerUUID);
         boolean outOfRange = trigger == null || !trigger.isAlive() || trigger.distanceToSqr(this) > 576.0;
         this.triggerOutOfRange = outOfRange;
         if (!outOfRange) {
            if (this.outOfRangeTicks > 0) {
               this.outOfRangeTicks = -1;
            }
         } else {
            if (this.outOfRangeTicks < 0) {
               this.outOfRangeTicks = 0;
            }

            this.outOfRangeTicks++;
            if (this.outOfRangeTicks % 20 == 0 && this.outOfRangeTicks < 200 && trigger != null) {
               int secondsLeft = (200 - this.outOfRangeTicks) / 20;
               trigger.displayClientMessage(
                  Component.translatable("entity.traveloptics.fox_confluct_statue.message.return_warning", new Object[]{secondsLeft})
                     .withStyle(ChatFormatting.RED),
                  true
               );
            }

            if (this.outOfRangeTicks >= 200) {
               this.despawnConfluctsAndRollback();
            }
         }
      }
   }

   private void despawnConfluctsAndRollback() {
      if (this.level() instanceof ServerLevel serverLevel) {
         for (UUID id : this.trackedConflucts) {
            Entity e = serverLevel.getEntity(id);
            if (e != null && e.isAlive()) {
               e.discard();
            }
         }

         this.trackedConflucts.clear();
         this.setCurrentDifficulty(Math.max(0, this.getCurrentDifficulty() - 1));
         this.setActive(false);
         this.outOfRangeTicks = -1;
         if (this.triggerPlayerUUID != null && serverLevel.getPlayerByUUID(this.triggerPlayerUUID) instanceof ServerPlayer sp) {
            TravelopticsMessages.sendBossMessage(
               sp, Component.translatable("entity.traveloptics.fox_confluct_statue.message.retreated"), BOSS_MSG_COLOR, 140, false
            );
         }

         this.triggerPlayerUUID = null;
         this.level().playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, this.getSoundSource(), 1.5F, 0.6F);
      }
   }

   private void onConfluctDefeated() {
      this.setActive(false);
      this.outOfRangeTicks = -1;
      int nextDiff = this.getCurrentDifficulty() + 1;
      TravelopticsMessages.sendBossMessageToRange(
         this,
         Component.translatable("entity.traveloptics.fox_confluct_statue.message.defeated", new Object[]{this.getCurrentDifficulty()}),
         CLEARED_MSG_COLOR,
         140,
         32.0,
         false
      );
      this.broadcastChatMessage(
         Component.translatable("entity.traveloptics.fox_confluct_statue.message.defeated_hint", new Object[]{nextDiff, formatMultiplier(nextDiff)})
            .withStyle(ChatFormatting.GREEN)
      );
      this.triggerPlayerUUID = null;
      this.level().playSound(null, this.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, this.getSoundSource(), 1.5F, 1.15F);
   }

   private void spawnConfluct(Player triggerPlayer) {
      if (this.level() instanceof ServerLevel serverLevel) {
         Vec3 spawnPos = this.pickSpawnPos(serverLevel);
         if (spawnPos == null) {
            Component msg = Component.translatable("entity.traveloptics.fox_confluct_statue.message.no_spawn_space", new Object[]{14, 3})
               .withStyle(ChatFormatting.RED);
            triggerPlayer.sendSystemMessage(msg);
            this.broadcastChatMessage(msg);
         } else {
            int nextDifficulty = this.getCurrentDifficulty() + 1;
            this.setCurrentDifficulty(nextDifficulty);
            this.setActive(true);
            this.triggerPlayerUUID = triggerPlayer.getUUID();
            this.outOfRangeTicks = -1;
            this.pendingSpawnPos = spawnPos;
            this.pendingDifficulty = nextDifficulty;
            this.pendingTriggerPlayerUUID = triggerPlayer.getUUID();
            this.summonTick = 0;
            TravelopticsMessages.sendBossMessageToRange(
               this,
               Component.translatable("entity.traveloptics.fox_confluct_statue.message.spawned", new Object[]{nextDifficulty, formatMultiplier(nextDifficulty)}),
               BOSS_MSG_COLOR,
               140,
               32.0,
               false
            );
            this.level().playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN, this.getSoundSource(), 2.0F, 0.8F);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 24.0F, 0.01F, 10, 90, 10, false);
         }
      }
   }

   private Vec3 pickSpawnPos(ServerLevel serverLevel) {
      int attempts = 24;

      for (int i = 0; i < attempts; i++) {
         double angle = (double)i / (double)attempts * Math.PI * 2.0 + this.random.nextDouble() * 0.4;
         double r = 3.0 + this.random.nextDouble() * 4.199999999999999;
         double cx = this.getX() + Math.cos(angle) * r;
         double cz = this.getZ() + Math.sin(angle) * r;

         for (int yOff = 0; yOff <= 1; yOff++) {
            double cy = this.getY() + (double)yOff;
            if (serverLevel.noCollision(new AABB(cx - 1.0, cy, cz - 1.0, cx + 1.0, cy + 3.0, cz + 1.0))) {
               return new Vec3(cx, cy, cz);
            }
         }
      }

      return null;
   }

   private void handleSummonSequence(int t) {
      if (this.level() instanceof ServerLevel serverLevel) {
         if (this.pendingSpawnPos != null) {
            Vec3 center = this.pendingSpawnPos.add(0.0, 1.0, 0.0);
            int element = this.getElement();
            float pr;
            float pg;
            float pb;
            switch (element) {
               case 1:
                  pr = 1.0F;
                  pg = 0.3F;
                  pb = 0.05F;
                  break;
               case 2:
                  pr = 0.1F;
                  pg = 0.5F;
                  pb = 1.0F;
                  break;
               default:
                  pr = 1.0F;
                  pg = 0.7F;
                  pb = 0.2F;
            }

            if (t >= 1 && t < 100) {
               double radius = 5.0 + 2.0 * Math.sin((double)t / 100.0 * Math.PI);
               int count = 2 + (t > 60 ? 2 : 0);

               for (int i = 0; i < count; i++) {
                  double theta = this.random.nextDouble() * 2.0 * Math.PI;
                  double phi = Math.acos(2.0 * this.random.nextDouble() - 1.0);
                  double ox = radius * Math.sin(phi) * Math.cos(theta);
                  double oy = radius * Math.sin(phi) * Math.sin(theta);
                  double oz = radius * Math.cos(phi);
                  serverLevel.sendParticles(
                     new ChargingTrailParticleOptions(pr, pg, pb, 10, true, false, 1.0F),
                     center.x + ox,
                     center.y + oy,
                     center.z + oz,
                     0,
                     center.x,
                     center.y,
                     center.z,
                     1.0
                  );
               }
            }

            if (t == 84) {
               ParticleOptions starParticle = (ParticleOptions)(switch (element) {
                  case 1 -> new AnimatedStarFireParticleOptions(6.0F, 7);
                  case 2 -> new AnimatedStarAquaParticleOptions(6.0F, 7);
                  default -> new AnimatedStarNatureParticleOptions(6.0F, 7);
               });
               MagicManager.spawnParticles(this.level(), starParticle, center.x, center.y, center.z, 1, 0.0, 0.0, 0.0, 0.0, true);
               this.level().playSound(null, this.blockPosition(), SoundEvents.END_PORTAL_SPAWN, this.getSoundSource(), 1.5F, 1.4F);
               TOScreenShakeEntity.createScreenShake(this.level(), this.pendingSpawnPos, 24.0F, 0.025F, 10, 0, 5, false);
            }

            if (t == 100) {
               Vec3 pos = this.pendingSpawnPos;
               ConfluctAcidEntity confluct = (ConfluctAcidEntity)((EntityType)TravelopticsEntities.CONFLUCT_ACID.get()).create(serverLevel);
               if (confluct != null) {
                  confluct.moveTo(pos.x, pos.y, pos.z, this.random.nextFloat() * 360.0F, 0.0F);
                  confluct.setDifficulty(this.pendingDifficulty);
                  confluct.setElement(element);
                  confluct.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(confluct.getOnPos()), MobSpawnType.TRIGGERED, null);
                  confluct.setPersistenceRequired();
                  if (this.pendingTriggerPlayerUUID != null) {
                     Player target = serverLevel.getPlayerByUUID(this.pendingTriggerPlayerUUID);
                     if (target != null) {
                        confluct.setTarget(target);
                     }
                  }

                  confluct.getPersistentData().putUUID("StatueOwnerId", this.getUUID());
                  serverLevel.addFreshEntity(confluct);
                  this.trackedConflucts.add(confluct.getUUID());
               }

               this.pendingSpawnPos = null;
               this.pendingDifficulty = 0;
               this.pendingTriggerPlayerUUID = null;
               this.summonTick = 0;
               this.level().playSound(null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, this.getSoundSource(), 1.8F, 0.85F);
            }
         }
      }
   }

   private void pruneDeadConflucts() {
      if (this.level() instanceof ServerLevel serverLevel) {
         this.trackedConflucts.removeIf(id -> {
            Entity e = serverLevel.getEntity(id);
            return e == null || !e.isAlive();
         });
      }
   }

   private void enforceContainment() {
      if (this.level() instanceof ServerLevel serverLevel) {
         double var12 = 676.0;

         for (UUID id : this.trackedConflucts) {
            Entity e = serverLevel.getEntity(id);
            if (e instanceof Mob) {
               Mob mob = (Mob)e;
               if (mob.isAlive() && mob.distanceToSqr(this.getX(), this.getY(), this.getZ()) > var12) {
                  double angle = this.random.nextDouble() * Math.PI * 2.0;
                  double r = 2.0 + this.random.nextDouble() * 9.600000000000001;
                  mob.teleportTo(this.getX() + Math.cos(angle) * r, this.getY(), this.getZ() + Math.sin(angle) * r);
                  mob.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.5F, 1.25F);
               }
            }
         }
      }
   }

   private void applyGlowToTracked() {
      if (this.level() instanceof ServerLevel serverLevel) {
         for (UUID id : this.trackedConflucts) {
            Entity e = serverLevel.getEntity(id);
            if (e instanceof LivingEntity) {
               LivingEntity living = (LivingEntity)e;
               if (living.isAlive()) {
                  living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
               }
            }
         }
      }
   }

   private void broadcastChatMessage(Component message) {
      for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0))) {
         p.sendSystemMessage(message);
      }
   }

   private void spawnAreaMarker() {
      if (this.level() instanceof ServerLevel serverLevel) {
         int color = this.triggerOutOfRange ? 11141120 : 'ꨀ';
         TargetedAreaEntity marker = TargetedAreaEntity.createTargetAreaEntity(serverLevel, this.position(), 24.0F, color);
         marker.setDuration(80);
         marker.setOwner(this);
         marker.setShouldFade(true);
         serverLevel.addFreshEntity(marker);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         this.discard();
         return true;
      } else {
         return false;
      }
   }

   public boolean isInvulnerable() {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isPickable() {
      return true;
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

   public boolean isPushedByFluid() {
      return false;
   }

   public PushReaction getPistonPushReaction() {
      return PushReaction.BLOCK;
   }

   public void push(Entity entity) {
   }

   public void push(double x, double y, double z) {
   }

   public void knockback(double strength, double x, double z) {
   }

   public void setDeltaMovement(Vec3 motion) {
   }

   public void setDeltaMovement(double x, double y, double z) {
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("StatueActive", this.isActive());
      tag.putInt("StatueCurrentDifficulty", this.getCurrentDifficulty());
      tag.putBoolean("StatueHasDoneFirstSpawn", this.hasDoneFirstSpawn());
      tag.putInt("StatueOutOfRangeTicks", this.outOfRangeTicks);
      if (this.triggerPlayerUUID != null) {
         tag.putUUID("StatueTriggerPlayer", this.triggerPlayerUUID);
      }

      ListTag minionList = new ListTag();

      for (UUID id : this.trackedConflucts) {
         CompoundTag entry = new CompoundTag();
         entry.putUUID("ConfluctId", id);
         minionList.add(entry);
      }

      tag.put("StatueTrackedConflucts", minionList);
      tag.putInt("StatueSummonTick", this.summonTick);
      if (this.pendingSpawnPos != null) {
         tag.putDouble("PendingSpawnX", this.pendingSpawnPos.x);
         tag.putDouble("PendingSpawnY", this.pendingSpawnPos.y);
         tag.putDouble("PendingSpawnZ", this.pendingSpawnPos.z);
         tag.putInt("PendingDifficulty", this.pendingDifficulty);
         if (this.pendingTriggerPlayerUUID != null) {
            tag.putUUID("PendingTriggerPlayer", this.pendingTriggerPlayerUUID);
         }
      }

      tag.putInt("StatueElement", this.getElement());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("StatueActive")) {
         this.setActive(tag.getBoolean("StatueActive"));
      }

      if (tag.contains("StatueCurrentDifficulty")) {
         this.setCurrentDifficulty(tag.getInt("StatueCurrentDifficulty"));
      }

      if (tag.contains("StatueHasDoneFirstSpawn")) {
         this.setHasDoneFirstSpawn(tag.getBoolean("StatueHasDoneFirstSpawn"));
      }

      this.outOfRangeTicks = tag.contains("StatueOutOfRangeTicks") ? tag.getInt("StatueOutOfRangeTicks") : -1;
      this.triggerPlayerUUID = tag.hasUUID("StatueTriggerPlayer") ? tag.getUUID("StatueTriggerPlayer") : null;
      this.trackedConflucts.clear();
      if (tag.contains("StatueTrackedConflucts", 9)) {
         ListTag list = tag.getList("StatueTrackedConflucts", 10);

         for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (entry.hasUUID("ConfluctId")) {
               this.trackedConflucts.add(entry.getUUID("ConfluctId"));
            }
         }
      }

      this.summonTick = tag.getInt("StatueSummonTick");
      if (tag.contains("PendingSpawnX")) {
         this.pendingSpawnPos = new Vec3(tag.getDouble("PendingSpawnX"), tag.getDouble("PendingSpawnY"), tag.getDouble("PendingSpawnZ"));
         this.pendingDifficulty = tag.getInt("PendingDifficulty");
         this.pendingTriggerPlayerUUID = tag.hasUUID("PendingTriggerPlayer") ? tag.getUUID("PendingTriggerPlayer") : null;
      } else {
         this.pendingSpawnPos = null;
      }

      if (tag.contains("StatueElement")) {
         this.setElement(tag.getInt("StatueElement"));
      }
   }

   public void registerControllers(ControllerRegistrar registrar) {
      registrar.add(new AnimationController[]{new AnimationController(this, "statue_controller", 3, this::animPredicate)});
   }

   private PlayState animPredicate(AnimationState<FoxConfluctStatueEntity> state) {
      state.getController().setAnimation(this.sitAnim);
      return PlayState.CONTINUE;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
