package com.gametechbc.traveloptics.entity.mobs.snow_fox;

import com.gametechbc.traveloptics.api.boss_screen.IBossTriggerFromScreenEntity;
import com.gametechbc.traveloptics.api.capability.PlayerStoryProgressionProvider;
import com.gametechbc.traveloptics.config.CommonConfig;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.end_portal_visual.EndPortalVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsCriteriaTriggers;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.network.OpenBossScreenPacket;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarNatureParticleOptions;
import com.gametechbc.traveloptics.particle.sleep_z.SleepZParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsColors;
import com.gametechbc.traveloptics.util.TravelopticsImpactFramePresets;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;

public class SnowFoxEntity extends AbstractSpellCastingMob implements IBossTriggerFromScreenEntity {
   private static final EntityDataAccessor<Boolean> TRIGGERED = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> COOLDOWN_TICKS = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DIFFICULTY = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> PLAYER_NEARBY = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PLAYING_PET = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PLAYING_PET_B = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PLAYING_PET_C = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_SLEEPING = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HAS_BEEN_PETTED = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_RESPAWN = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> STORED_YROT = SynchedEntityData.defineId(SnowFoxEntity.class, EntityDataSerializers.FLOAT);
   private int currentAnimTime;
   private static final int ANIM_DURATION = 180;
   private int maxCooldown = 0;
   private static final int PET_DURATION = 75;
   private static final int PET_B_DURATION = 35;
   private static final int PET_C_DURATION = 22;
   private int currentPetAnimTime;
   private int sleepZCount = 0;
   private int sleepZGapTick = 0;
   private final RawAnimation sleepIdle = RawAnimation.begin().thenLoop("sleep_idle");
   private final RawAnimation sitIdle = RawAnimation.begin().thenLoop("sit_idle");
   private final RawAnimation triggerAnim = RawAnimation.begin().thenPlay("zaevorath_spawn");
   private final RawAnimation petAnim = RawAnimation.begin().thenPlay("pet");
   private final RawAnimation petBanim = RawAnimation.begin().thenPlay("pet_B");
   private final RawAnimation petCanim = RawAnimation.begin().thenPlay("pet_C");

   public SnowFoxEntity(EntityType<SnowFoxEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Triggered", this.triggered());
      tag.putInt("MaxCooldown", this.maxCooldown);
      tag.putInt("CooldownTicks", this.getCooldown());
      tag.putInt("Difficulty", this.getDifficulty());
      tag.putBoolean("IsSleeping", this.isSleeping());
      tag.putBoolean("HasBeenPetted", this.hasBeenPetted());
      tag.putBoolean("IsRespawn", this.isRespawn());
      tag.putFloat("StoredYRot", this.getStoredYRot());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Triggered")) {
         this.setTriggered(tag.getBoolean("Triggered"));
      }

      this.maxCooldown = tag.getInt("MaxCooldown");
      if (tag.contains("CooldownTicks")) {
         this.setCooldown(tag.getInt("CooldownTicks"));
      }

      if (tag.contains("Difficulty")) {
         this.setDifficulty(tag.getInt("Difficulty"));
      }

      if (tag.contains("IsSleeping")) {
         this.setSleeping(tag.getBoolean("IsSleeping"));
      }

      if (tag.contains("HasBeenPetted")) {
         this.setHasBeenPetted(tag.getBoolean("HasBeenPetted"));
      }

      if (tag.contains("IsRespawn")) {
         this.setRespawn(tag.getBoolean("IsRespawn"));
      }

      if (tag.contains("StoredYRot")) {
         this.setStoredYRot(tag.getFloat("StoredYRot"));
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TRIGGERED, false);
      builder.define(COOLDOWN_TICKS, 0);
      builder.define(DIFFICULTY, 0);
      builder.define(PLAYER_NEARBY, false);
      builder.define(PLAYING_PET, false);
      builder.define(PLAYING_PET_B, false);
      builder.define(PLAYING_PET_C, false);
      builder.define(IS_SLEEPING, false);
      builder.define(HAS_BEEN_PETTED, false);
      builder.define(IS_RESPAWN, false);
      builder.define(STORED_YROT, 0.0F);
   }

   public boolean triggered() {
      return (Boolean)this.entityData.get(TRIGGERED);
   }

   public void setTriggered(boolean value) {
      this.entityData.set(TRIGGERED, value);
   }

   protected void trigger() {
      if (!this.triggered()) {
         this.entityData.set(TRIGGERED, true);
      }
   }

   public int getCooldown() {
      return (Integer)this.entityData.get(COOLDOWN_TICKS);
   }

   public void setCooldown(int ticks) {
      this.entityData.set(COOLDOWN_TICKS, ticks);
      if (ticks > this.maxCooldown) {
         this.maxCooldown = ticks;
      }
   }

   public boolean isOnCooldown() {
      return this.getCooldown() > 0;
   }

   public int getMaxCooldown() {
      return this.maxCooldown > 0 ? this.maxCooldown : 20;
   }

   private void tickCooldown() {
      if (this.getCooldown() > 0) {
         this.setCooldown(this.getCooldown() - 1);
      }
   }

   public int getDifficulty() {
      return (Integer)this.entityData.get(DIFFICULTY);
   }

   public void setDifficulty(int difficulty) {
      this.entityData.set(DIFFICULTY, difficulty);
   }

   public boolean isHardMode() {
      return this.getDifficulty() == 1;
   }

   public boolean isOverdoseMode() {
      return this.getDifficulty() == 2;
   }

   public boolean isPlayerNearby() {
      return (Boolean)this.entityData.get(PLAYER_NEARBY);
   }

   private void setPlayerNearby(boolean value) {
      this.entityData.set(PLAYER_NEARBY, value);
   }

   public boolean isPlayingPet() {
      return (Boolean)this.entityData.get(PLAYING_PET);
   }

   public boolean isPlayingPetB() {
      return (Boolean)this.entityData.get(PLAYING_PET_B);
   }

   private void setPlayingPet(boolean value) {
      this.entityData.set(PLAYING_PET, value);
   }

   private void setPlayingPetB(boolean value) {
      this.entityData.set(PLAYING_PET_B, value);
   }

   public boolean isPlayingPetC() {
      return (Boolean)this.entityData.get(PLAYING_PET_C);
   }

   private void setPlayingPetC(boolean value) {
      this.entityData.set(PLAYING_PET_C, value);
   }

   public boolean isPetting() {
      return this.isPlayingPet() || this.isPlayingPetB() || this.isPlayingPetC();
   }

   public boolean isSleeping() {
      return (Boolean)this.entityData.get(IS_SLEEPING);
   }

   private void setSleeping(boolean value) {
      this.entityData.set(IS_SLEEPING, value);
   }

   public boolean hasBeenPetted() {
      return (Boolean)this.entityData.get(HAS_BEEN_PETTED);
   }

   public void setHasBeenPetted(boolean value) {
      this.entityData.set(HAS_BEEN_PETTED, value);
   }

   public boolean isRespawn() {
      return (Boolean)this.entityData.get(IS_RESPAWN);
   }

   public void setRespawn(boolean value) {
      this.entityData.set(IS_RESPAWN, value);
   }

   public float getStoredYRot() {
      return (Float)this.entityData.get(STORED_YROT);
   }

   public void setStoredYRot(float yRot) {
      this.entityData.set(STORED_YROT, yRot);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         this.discard();
         return true;
      } else {
         return false;
      }
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.level().isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (this.isPetting()) {
         player.displayClientMessage(Component.literal("Petting..."), true);
         return InteractionResult.SUCCESS;
      } else if (!this.triggered()) {
         if (player.canBreatheUnderwater()) {
            int roll = this.random.nextInt(3);
            if (roll == 0) {
               this.setPlayingPet(true);
            } else if (roll == 1) {
               this.setPlayingPetB(true);
            } else {
               this.setPlayingPetC(true);
            }

            this.setHasBeenPetted(true);
            if (player instanceof ServerPlayer serverPlayer) {
               TravelopticsCriteriaTriggers.EVENT.get().trigger(serverPlayer, "pet_snow_fox");
            }

            return InteractionResult.SUCCESS;
         } else {
            if (player instanceof ServerPlayer serverPlayer) {
               String bossScreenId = this.isRespawn() ? "zaevorath_boss" : "snow_fox";
               TravelopticsMessages.sendToPlayer(new OpenBossScreenPacket(bossScreenId, this.getId()), serverPlayer);
            }

            return InteractionResult.SUCCESS;
         }
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public void tick() {
      super.tick();
      this.tickCooldown();
      if (this.level().isClientSide) {
         if (this.isSleeping()) {
            if (this.sleepZGapTick > 0) {
               this.sleepZGapTick--;
            } else if (this.tickCount % 8 == 0) {
               this.spawnSleepZParticles();
               this.sleepZCount++;
               if (this.sleepZCount >= 3) {
                  this.sleepZCount = 0;
                  this.sleepZGapTick = 40;
               }
            }
         } else {
            this.sleepZCount = 0;
            this.sleepZGapTick = 0;
         }

         ZaevorathRespawnCooldown.drawCooldownMoonCircle(this, this.isOnCooldown(), this.getCooldown(), this.getMaxCooldown());
      }

      if (!this.level().isClientSide) {
         if (this.triggered()) {
            this.currentAnimTime++;
            this.handleKeyframedSpawnSequence(this.currentAnimTime);
            if (this.currentAnimTime > 180) {
               Vec3 pos = this.position();
               MagicManager.spawnParticles(this.level(), ParticleHelper.BLOOD, pos.x, pos.y + 0.5, pos.z, 80, 2.0, 0.5, 2.0, 0.35, false);
               MagicManager.spawnParticles(
                  this.level(), TravelopticsParticleHelper.BLOOD_FOG, pos.x, pos.y + 0.1, pos.z, 20, 2.5, 0.0, 3.5, 0.1, false
               );
               MagicManager.spawnParticles(this.level(), ParticleHelper.BLOOD, pos.x, pos.y + 0.5, pos.z, 80, 0.3, 0.3, 0.3, 0.35, false);
               this.discard();
            }
         } else if (this.isPetting()) {
            this.currentPetAnimTime++;
            if (this.isPlayingPet()) {
               this.handleKeyframedPetSequence(this.currentPetAnimTime);
               if (this.currentPetAnimTime > 75) {
                  this.setPlayingPet(false);
                  this.currentPetAnimTime = 0;
               }
            } else if (this.isPlayingPetB()) {
               this.handleKeyframedPetBSequence(this.currentPetAnimTime);
               if (this.currentPetAnimTime > 35) {
                  this.setPlayingPetB(false);
                  this.currentPetAnimTime = 0;
               }
            } else if (this.isPlayingPetC()) {
               this.handleKeyframedPetCSequence(this.currentPetAnimTime);
               if (this.currentPetAnimTime > 22) {
                  this.setPlayingPetC(false);
                  this.currentPetAnimTime = 0;
               }
            }
         } else if (this.tickCount % 2 == 0) {
            boolean nearby = !this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(6.0)).isEmpty();
            if (nearby != this.isPlayerNearby()) {
               this.setPlayerNearby(nearby);
            }

            boolean shouldSleep = this.isOnCooldown() || !nearby;
            if (shouldSleep != this.isSleeping()) {
               this.setSleeping(shouldSleep);
            }
         }
      }
   }

   @Override
   public void onBattleTrigger(ServerPlayer player, int difficulty) {
      boolean canSpawn = true;
      Component rejectMessage = null;
      if (!player.isCreative()) {
         if (this.isOnCooldown()) {
            canSpawn = false;
            int secondsLeft = this.getCooldown() / 20;
            rejectMessage = Component.translatable("entity.traveloptics.message.snow_fox.cooldown_on", new Object[]{secondsLeft});
         }

         if (canSpawn && !this.hasBeenPetted()) {
            canSpawn = false;
            rejectMessage = Component.translatable("entity.traveloptics.message.snow_fox.requires_pet");
         }

         if (canSpawn && (Boolean)CommonConfig.bossSpawnRequiresStoryProgression.get()) {
            ResourceLocation nightwardenKey = EntityType.getKey((EntityType)TravelopticsEntities.NIGHTWARDEN_BOSS.get());
            boolean hasProgress = PlayerStoryProgressionProvider.of(player)
               .map(data -> data.hasKilledEntity(nightwardenKey))
               .orElse(false);
            if (!hasProgress) {
               AABB searchBox = player.getBoundingBox().inflate(15.0);
               List<ServerPlayer> nearbyPlayers = player.level().getEntitiesOfClass(ServerPlayer.class, searchBox);
               hasProgress = nearbyPlayers.stream()
                  .anyMatch(
                     nearby -> PlayerStoryProgressionProvider.of(nearby)
                           .map(data -> data.hasKilledEntity(nightwardenKey))
                           .orElse(false)
                  );
            }

            if (!hasProgress) {
               canSpawn = false;
               rejectMessage = Component.translatable("entity.traveloptics.message.snow_fox.requires_nightwarden");
            }
         }

         if (canSpawn) {
            int berryCount = 0;

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
               if (player.getInventory().getItem(i).is(Items.SWEET_BERRIES)) {
                  berryCount += player.getInventory().getItem(i).getCount();
               }
            }

            if (berryCount < 20) {
               canSpawn = false;
               rejectMessage = Component.translatable("entity.traveloptics.message.snow_fox.requires_berries");
            } else {
               this.consumeSweetBerries(player, 20);
            }
         }
      }

      if (canSpawn) {
         this.setDifficulty(difficulty);
         this.trigger();
      } else {
         TravelopticsMessages.sendBossMessage(player, rejectMessage, TravelopticsColors.rgbToARGB(7544867, 0.55F), 120, false);
      }
   }

   private void consumeSweetBerries(ServerPlayer player, int amount) {
      int remaining = amount;

      for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (stack.is(Items.SWEET_BERRIES)) {
            int toRemove = Math.min(remaining, stack.getCount());
            stack.shrink(toRemove);
            remaining -= toRemove;
         }
      }
   }

   private void handleKeyframedSpawnSequence(int t) {
      if (t == 1) {
         this.level()
            .playSound(null, this.blockPosition().above(15), (SoundEvent)TravelopticsSounds.ZAEVORATH_SHORT_GROWL_TENSE.get(), this.getSoundSource(), 3.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 32.0F, 0.02F, 15, 0, 60, false);
         TravelopticsMessages.sendChromaticAberrationToRange(this, this.position(), 32.0F, 1.0F, 100, 80, 20, false);
      }

      if (t == 15) {
         this.playSound(SoundEvents.FOX_AMBIENT, 4.0F, 1.0F);
      }

      if (t == 40) {
         this.playSound(SoundEvents.FOX_AMBIENT, 4.0F, 1.0F);
      }

      if (t == 65) {
         this.playSound(SoundEvents.FOX_AMBIENT, 4.0F, 1.0F);
      }

      if (t == 120) {
         this.playSound(SoundEvents.FOX_SNIFF, 4.0F, 1.0F);
      }

      if (t == 130 && !this.level().isClientSide) {
         EndPortalVisualEntity portal = new EndPortalVisualEntity(
            TravelopticsEntities.END_PORTAL_VISUAL.get(), this.level()
         );
         portal.moveTo(this.getX(), this.getY() + 23.0, this.getZ());
         portal.setRadius(24.0F);
         portal.setDuration(120);
         portal.setColor(9342401);
         portal.setOwner(this);
         this.level().addFreshEntity(portal);
         this.level().playSound(null, this.blockPosition().above(15), SoundEvents.END_PORTAL_SPAWN, this.getSoundSource(), 3.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(this.level(), this.position().add(0.0, 10.0, 0.0), 64.0F, 0.025F, 15, 0, 10, false);
         TravelopticsMessages.sendLetterboxToRange(this, 20, 150, 20, 0.12F, 64.0);
      }

      if (t == 150) {
         this.playSound(SoundEvents.FOX_AGGRO, 4.0F, 1.0F);
         this.level().playSound(null, this.blockPosition().above(15), (SoundEvent)TravelopticsSounds.ZAEVORATH_VERY_SHORT_GROWL.get(), this.getSoundSource(), 4.0F, 1.0F);
      }

      if (t == 170 && !this.level().isClientSide) {
         ZaevorathBossEntity boss = new ZaevorathBossEntity(
            TravelopticsEntities.ZAEVORATH_BOSS.get(), this.level()
         );
         boss.moveTo(this.position());
         boss.setYRot(this.getYRot());
         boss.setStoredYRot(this.getStoredYRot());
         boss.finalizeSpawn((ServerLevel)this.level(), this.level().getCurrentDifficultyAt(boss.getOnPos()), MobSpawnType.TRIGGERED, null);
         int playerCount = Math.max(this.level().getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(32.0)).size(), 1);
         boss.getAttributes()
            .getInstance(Attributes.MAX_HEALTH)
            .addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "gank_health_bonus"), (double)(playerCount - 1) * 0.5, Operation.ADD_MULTIPLIED_BASE));
         boss.setHealth(boss.getMaxHealth());
         boss.getAttributes()
            .getInstance(Attributes.ATTACK_DAMAGE)
            .addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "gank_damage_bonus"), (double)(playerCount - 1) * 0.25, Operation.ADD_MULTIPLIED_BASE));
         boss.getAttributes()
            .getInstance(AttributeRegistry.SPELL_RESIST)
            .addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "gank_spell_resist_bonus"), (double)(playerCount - 1) * 0.1, Operation.ADD_MULTIPLIED_BASE));
         boss.setPersistenceRequired();
         this.level().addFreshEntity(boss);
         boss.triggerSpawnAnimation();
         boss.setTimedLunarColor(40, 20);
      }

      if (t == 175 && !this.level().isClientSide) {
         TravelopticsMessages.sendImpactFrameToRange(
            this, 64.0F, TravelopticsImpactFramePresets.sequence(TravelopticsImpactFramePresets.NATURE_SHADOWS, TravelopticsImpactFramePresets.NATURE_TONES)
         );
         MagicManager.spawnParticles(
            this.level(),
            new AnimatedStarNatureParticleOptions(12.5F, 7),
            this.getX(),
            this.getY() + 10.0,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
      }

      if (t == 180) {
         if (this.random.nextFloat() < 0.6F) {
            this.playSound(SoundEvents.FOX_SCREECH, 6.0F, 1.0F);
         } else {
            this.playSound((SoundEvent)TravelopticsSounds.WILHELM_SCREAM.get(), 3.0F, 1.0F);
         }
      }
   }

   private void handleKeyframedPetSequence(int t) {
      if (t == 10) {
         this.playSound(SoundEvents.FOX_AMBIENT, 1.5F, 1.0F);
      }

      if (t == 30) {
         this.playSound(SoundEvents.FOX_AGGRO, 1.5F, 1.0F);
      }

      if (t == 55) {
         this.playSound(SoundEvents.FOX_AMBIENT, 1.5F, 1.0F);
      }
   }

   private void handleKeyframedPetBSequence(int t) {
      if (t == 5) {
         this.playSound(SoundEvents.FOX_AGGRO, 1.5F, 1.0F);
      }

      if (t == 20) {
         this.playSound(SoundEvents.FOX_SNIFF, 1.5F, 1.0F);
      }
   }

   private void handleKeyframedPetCSequence(int t) {
      if (t == 5) {
         this.playSound(SoundEvents.FOX_SNIFF, 1.5F, 1.0F);
      }

      if (t == 15) {
         this.playSound(SoundEvents.FOX_AMBIENT, 1.5F, 1.0F);
      }
   }

   private void spawnSleepZParticles() {
      Vec3 look = this.getLookAngle();
      Vec3 flatForward = new Vec3(look.x, 0.0, look.z).normalize().scale(0.35);
      double bbW = (double)this.getBbWidth() * 0.5;
      double spawnX = this.getX() + flatForward.x + (this.random.nextDouble() - 0.5) * bbW;
      double spawnY = this.getY() + (double)this.getBbHeight() * 0.25 + this.random.nextDouble() * (double)this.getBbHeight() * 0.25;
      double spawnZ = this.getZ() + flatForward.z + (this.random.nextDouble() - 0.5) * bbW;
      this.level().addParticle(new SleepZParticleOptions(13426175, 0.06F, 0.035F, 50), spawnX, spawnY, spawnZ, 0.0, 0.0, 0.0);
   }

   public boolean isPickable() {
      return true;
   }

   public boolean isPushable() {
      return false;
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

   public boolean canBeCollidedWith() {
      return true;
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   public boolean isPersistenceRequired() {
      return true;
   }

   public int getAmbientSoundInterval() {
      return !this.isPlayerNearby() ? 40 + this.random.nextInt(60) : 60 + this.random.nextInt(100);
   }

   protected SoundEvent getAmbientSound() {
      if (this.triggered() || this.isPetting()) {
         return null;
      } else {
         return this.isSleeping() ? SoundEvents.FOX_SLEEP : SoundEvents.FOX_AMBIENT;
      }
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "idle", 3, this::animationPredicate)});
   }

   private PlayState animationPredicate(AnimationState<SnowFoxEntity> event) {
      if (this.triggered()) {
         event.getController().setAnimation(this.triggerAnim);
      } else if (this.isPlayingPet()) {
         event.getController().setAnimation(this.petAnim);
      } else if (this.isPlayingPetB()) {
         event.getController().setAnimation(this.petBanim);
      } else if (this.isPlayingPetC()) {
         event.getController().setAnimation(this.petCanim);
      } else if (this.isSleeping()) {
         event.getController().setAnimation(this.sleepIdle);
      } else {
         event.getController().setAnimation(this.sitIdle);
      }

      return PlayState.CONTINUE;
   }

   public boolean shouldBeExtraAnimated() {
      return false;
   }

   public boolean shouldAlwaysAnimateHead() {
      return false;
   }
}
