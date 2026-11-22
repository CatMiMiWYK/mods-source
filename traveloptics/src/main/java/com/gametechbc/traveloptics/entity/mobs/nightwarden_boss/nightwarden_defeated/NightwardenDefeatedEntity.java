package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_defeated;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.api.boss_screen.IBossTriggerFromScreenEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle.DefeatedEntityRespawnCooldown;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle.DefeatedEntitySpawnTrigger;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.network.OpenBossScreenPacket;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;

public class NightwardenDefeatedEntity extends AbstractSpellCastingMob implements IBossTriggerFromScreenEntity {
   private static final EntityDataAccessor<Boolean> TRIGGERED = SynchedEntityData.defineId(NightwardenDefeatedEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> COOLDOWN_TICKS = SynchedEntityData.defineId(
      NightwardenDefeatedEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Integer> DIFFICULTY = SynchedEntityData.defineId(NightwardenDefeatedEntity.class, EntityDataSerializers.INT);
   private int currentAnimTime;
   private static final int ANIM_DURATION = 105;
   private int maxCooldown = 0;
   private final RawAnimation idle = RawAnimation.begin().thenLoop("defeated_base_pose");
   private final RawAnimation rise = RawAnimation.begin().thenPlay("begin_again");

   public NightwardenDefeatedEntity(EntityType<NightwardenDefeatedEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("MaxCooldown", this.maxCooldown);
      tag.putInt("CooldownTicks", this.getCooldown());
      tag.putInt("Difficulty", this.getDifficulty());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.maxCooldown = tag.getInt("MaxCooldown");
      if (tag.contains("CooldownTicks")) {
         this.setCooldown(tag.getInt("CooldownTicks"));
      }

      if (tag.contains("Difficulty")) {
         this.setDifficulty(tag.getInt("Difficulty"));
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TRIGGERED, false);
      builder.define(COOLDOWN_TICKS, 0);
      builder.define(DIFFICULTY, 0);
   }

   public boolean triggered() {
      return (Boolean)this.entityData.get(TRIGGERED);
   }

   private void trigger() {
      if (!this.triggered()) {
         if (!this.level().isClientSide) {
            CameraShakeManager.addCameraShake(new CameraShakeData(this.level(), 120, this.position(), 32.0F));
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 15.0F, 0.1F, 15, 20);
         }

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

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         this.discard();
         return true;
      } else {
         return false;
      }
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (!this.triggered()) {
         if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            TravelopticsMessages.sendToPlayer(new OpenBossScreenPacket("nightwarden_boss", this.getId()), serverPlayer);
            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.SUCCESS;
         }
      } else {
         return super.mobInteract(player, hand);
      }
   }

   @Override
   public void onBattleTrigger(ServerPlayer player, int difficulty) {
      if (!this.triggered()) {
         if (this.getCooldown() > 0) {
            player.displayClientMessage(Component.translatable("entity.traveloptics.message.defeated_cooldown_on"), true);
         } else {
            boolean hasExcrucis = false;

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
               if (player.getInventory().getItem(i).is((Item)TravelopticsItems.EXCRUCIS.get())) {
                  hasExcrucis = true;
                  player.getInventory().getItem(i).shrink(1);
                  break;
               }
            }

            if (!hasExcrucis) {
               player.displayClientMessage(Component.translatable("entity.traveloptics.message.defeated_no_item"), true);
            } else {
               this.setDifficulty(difficulty);
               this.trigger();
            }
         }
      }
   }

   public void tick() {
      super.tick();
      this.tickCooldown();
      if (this.triggered()) {
         this.currentAnimTime++;
         if (this.currentAnimTime == 1) {
            this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_DEFEATED_DEATH_STARE.get(), 1.5F, 1.0F);
         }

         if (this.currentAnimTime == 100) {
            this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_BIG_SLAM_CLONES.get(), 1.5F, 1.2F);
            if (!this.level().isClientSide) {
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 15.0F, 0.1F, 15, 20);
            }
         }

         if (!this.level().isClientSide && this.currentAnimTime > 105) {
            NightwardenBossEntity boss = new NightwardenBossEntity(
               TravelopticsEntities.NIGHTWARDEN_BOSS.get(), this.level()
            );
            boss.moveTo(this.position().add(0.0, 1.0, 0.0));
            boss.setYRot(this.getYRot());
            boss.setStoredYRot(this.getYRot());
            boss.setDifficulty(this.getDifficulty());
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
            this.discard();
         }
      }

      if (this.level().isClientSide) {
         if (!this.triggered()) {
            int particleCount = 5;
            boolean cooldown = this.isOnCooldown();

            for (int i = 0; i < particleCount; i++) {
               double offsetX = (this.random.nextDouble() - 0.5) * (double)this.getBbWidth();
               double offsetY = this.random.nextDouble() * (double)this.getBbHeight();
               double offsetZ = (this.random.nextDouble() - 0.5) * (double)this.getBbWidth();
               double velocityX = (this.random.nextDouble() - 0.5) * 0.04;
               double velocityZ = (this.random.nextDouble() - 0.5) * 0.04;
               double velocityY = 0.1 + this.random.nextDouble() * 0.1;
               ParticleOptions particle = (ParticleOptions)(cooldown
                  ? ParticleTypes.SMOKE
                  : (this.random.nextFloat() < 0.94F ? ParticleTypes.SMOKE : TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE));
               this.level()
                  .addParticle(particle, this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ, velocityX, velocityY, velocityZ);
            }

            DefeatedEntityRespawnCooldown.drawCooldownRuneCircle(this, this.isOnCooldown(), this.getCooldown(), this.getMaxCooldown());
         } else {
            float animProgress = (float)this.currentAnimTime / 105.0F;
            animProgress = Mth.clamp(animProgress, 0.0F, 1.0F);
            DefeatedEntitySpawnTrigger.handleBeginAgainAnimatedParticles(this, animProgress, (float)this.currentAnimTime);
         }
      }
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

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "idle", 0, this::animationPredicate)});
   }

   private PlayState animationPredicate(AnimationState<?> event) {
      if (this.triggered()) {
         event.getController().setAnimation(this.rise);
      } else {
         event.getController().setAnimation(this.idle);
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
