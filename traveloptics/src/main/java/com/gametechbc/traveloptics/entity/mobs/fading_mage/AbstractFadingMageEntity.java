package com.gametechbc.traveloptics.entity.mobs.fading_mage;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle.FadingMageDespawnSequence;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle.FadingMageIdle;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.google.common.collect.Sets;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.NeutralWizard;
import io.redspace.ironsspellbooks.entity.mobs.goals.FocusOnTradingPlayerGoal;
import io.redspace.ironsspellbooks.entity.mobs.wizards.IMerchantWizard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;

public abstract class AbstractFadingMageEntity extends NeutralWizard implements IMerchantWizard, AntiMagicSusceptible {
   private static final EntityDataAccessor<Boolean> DESPAWN_TRIGGERED = SynchedEntityData.defineId(
      AbstractFadingMageEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Float> FADE_OPACITY = SynchedEntityData.defineId(AbstractFadingMageEntity.class, EntityDataSerializers.FLOAT);
   private int despawnTimer = -1;
   protected int dialogueIndex = 0;
   private int dialogueCooldown = 0;
   private static final int DESPAWN_DURATION = 100;
   @Nullable
   private Player tradingPlayer;
   @Nullable
   protected MerchantOffers offers;
   private long lastRestockGameTime;
   protected int numberOfRestocksToday;
   private long lastRestockCheckDayTime;
   private final RawAnimation idle = RawAnimation.begin().thenLoop("fading_mage_idle");
   private final RawAnimation counterspelled = RawAnimation.begin().thenPlay("fading_mage_counterspelled");

   public AbstractFadingMageEntity(EntityType<AbstractFadingMageEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   protected abstract List<Component> getLoreDialogue();

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DESPAWN_TRIGGERED, false);
      builder.define(FADE_OPACITY, 1.0F);
   }

   public boolean isDespawnTriggered() {
      return (Boolean)this.entityData.get(DESPAWN_TRIGGERED);
   }

   public float getFadeOpacity() {
      return (Float)this.entityData.get(FADE_OPACITY);
   }

   private void setFadeOpacity(float opacity) {
      this.entityData.set(FADE_OPACITY, Math.max(0.0F, Math.min(1.0F, opacity)));
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FocusOnTradingPlayerGoal(this));
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         this.discard();
         return true;
      } else {
         return false;
      }
   }

   public void tick() {
      super.tick();
      if (this.dialogueCooldown > 0) {
         this.dialogueCooldown--;
      }

      if (!this.level().isClientSide && this.isDespawnTriggered()) {
         if (this.despawnTimer < 0) {
            this.despawnTimer = 100;
         } else if (this.despawnTimer > 0) {
            this.despawnTimer--;
            this.updateFadeOpacity();
            if (this.despawnTimer == 0) {
               this.discard();
            }
         }
      }

      if (this.level().isClientSide) {
         if (!this.isDespawnTriggered()) {
            FadingMageIdle.spawnFadingParticles(this, 0.12, 0.15, -0.12, 180.0, 1, 3);
         } else {
            FadingMageDespawnSequence.spawnDespawnTornado(this, this.despawnTimer, 100);
         }
      }
   }

   private void updateFadeOpacity() {
      if (this.despawnTimer >= 0) {
         float progress = 1.0F - (float)this.despawnTimer / 100.0F;
         float newOpacity;
         if (progress <= 0.8F) {
            float phase1Progress = progress / 0.8F;
            newOpacity = 1.0F - phase1Progress * 0.5F;
         } else {
            float phase2Progress = (progress - 0.8F) / 0.2F;
            newOpacity = 0.5F - phase2Progress * 0.5F;
         }

         this.setFadeOpacity(newOpacity);
      }
   }

   public void onAntiMagic(MagicData magicData) {
      if (!this.isDespawnTriggered()) {
         this.entityData.set(DESPAWN_TRIGGERED, true);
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

   public Optional<SoundEvent> getAngerSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_FAILED.get());
   }

   protected Collection<MerchantOffer> pickRandomOffers(List<ItemListing> pool, int min, int max) {
      Set<Integer> set = Sets.newHashSet();
      int tradeCount = this.random.nextIntBetweenInclusive(min, max);

      for (int i = 0; i < 10 && set.size() < tradeCount; i++) {
         set.add(this.random.nextInt(pool.size()));
      }

      Collection<MerchantOffer> offers = new ArrayList<>();

      for (Integer index : set) {
         offers.add(pool.get(index).getOffer(this, this.random));
      }

      return offers;
   }

   protected Collection<MerchantOffer> createGuaranteedOffers(List<ItemListing> pool) {
      Collection<MerchantOffer> offers = new ArrayList<>();

      for (ItemListing listing : pool) {
         offers.add(listing.getOffer(this, this.random));
      }

      return offers;
   }

   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND) {
         List<Component> dialogue = this.getLoreDialogue();
         if (!this.level().isClientSide && this.dialogueIndex < dialogue.size()) {
            if (this.dialogueCooldown <= 0) {
               if (player instanceof ServerPlayer serverPlayer) {
                  TravelopticsMessages.sendDialogue(serverPlayer, "traveloptics:fading_mage", dialogue.get(this.dialogueIndex), 160);
               }

               SoundEvent sound = this.random.nextBoolean()
                  ? (SoundEvent)TravelopticsSounds.SPIRIT_POINTS_THRESHOLD_ONE.get()
                  : (SoundEvent)TravelopticsSounds.SPIRIT_POINTS_THRESHOLD_TWO.get();
               float pitch = 0.8F + this.random.nextFloat() * 0.2F;
               this.playSound(sound, 1.0F, pitch);
               this.dialogueIndex++;
               this.dialogueCooldown = 10;
               if (this.dialogueIndex >= dialogue.size()) {
                  this.dialogueCooldown = 15;
               }
            }

            return InteractionResult.SUCCESS;
         }

         if (!this.level().isClientSide && this.dialogueCooldown <= 0) {
            boolean preventTrade = this.getOffers().isEmpty();
            if (!preventTrade) {
               if (this.shouldRestock()) {
                  this.restock();
               }

               this.startTrading(player);
               return InteractionResult.SUCCESS;
            }
         }
      }

      return super.mobInteract(player, hand);
   }

   private void startTrading(Player pPlayer) {
      this.setTradingPlayer(pPlayer);
      this.openTradingScreen(pPlayer, this.getDisplayName(), 0);
   }

   public int getRestocksToday() {
      return this.numberOfRestocksToday;
   }

   public void setRestocksToday(int restocks) {
      this.numberOfRestocksToday = restocks;
   }

   public long getLastRestockGameTime() {
      return this.lastRestockGameTime;
   }

   public void setLastRestockGameTime(long time) {
      this.lastRestockGameTime = time;
   }

   public long getLastRestockCheckDayTime() {
      return this.lastRestockCheckDayTime;
   }

   public void setLastRestockCheckDayTime(long time) {
      this.lastRestockCheckDayTime = time;
   }

   public void setTradingPlayer(@Nullable Player pTradingPlayer) {
      this.tradingPlayer = pTradingPlayer;
   }

   public Player getTradingPlayer() {
      return this.tradingPlayer;
   }

   public void overrideOffers(MerchantOffers pOffers) {
   }

   protected boolean isImmobile() {
      return super.isImmobile() || this.isTrading();
   }

   public void notifyTrade(MerchantOffer pOffer) {
      pOffer.increaseUses();
      this.ambientSoundTime = -this.getAmbientSoundInterval();
   }

   public void notifyTradeUpdated(ItemStack pStack) {
      if (!this.level().isClientSide && this.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
         this.ambientSoundTime = -this.getAmbientSoundInterval();
         this.playSound(this.getTradeUpdatedSound(!pStack.isEmpty()), this.getSoundVolume(), this.getVoicePitch());
      }
   }

   protected SoundEvent getTradeUpdatedSound(boolean pIsYesSound) {
      return pIsYesSound ? (SoundEvent)ACSoundRegistry.DEEP_ONE_MAGE_ADMIRE.get() : (SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_FAILED.get();
   }

   public SoundEvent getNotifyTradeSound() {
      return (SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_FAILED.get();
   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      this.serializeMerchant(pCompound, this.offers, this.lastRestockGameTime, this.numberOfRestocksToday);
      pCompound.putInt("FadingMageLoreDialogueIndex", this.dialogueIndex);
      pCompound.putBoolean("DespawnTriggered", this.isDespawnTriggered());
      pCompound.putInt("DespawnTimer", this.despawnTimer);
      pCompound.putFloat("FadeOpacity", this.getFadeOpacity());
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.deserializeMerchant(pCompound, c -> this.offers = c);
      if (pCompound.contains("FadingMageLoreDialogueIndex")) {
         this.dialogueIndex = pCompound.getInt("FadingMageLoreDialogueIndex");
      }

      if (pCompound.contains("DespawnTriggered")) {
         this.entityData.set(DESPAWN_TRIGGERED, pCompound.getBoolean("DespawnTriggered"));
      }

      if (pCompound.contains("DespawnTimer")) {
         this.despawnTimer = pCompound.getInt("DespawnTimer");
      }

      if (pCompound.contains("FadeOpacity")) {
         this.setFadeOpacity(pCompound.getFloat("FadeOpacity"));
      }
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "idle", 0, this::animationPredicate)});
   }

   private PlayState animationPredicate(AnimationState<?> event) {
      if (this.isDespawnTriggered()) {
         event.getController().setAnimation(this.counterspelled);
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
