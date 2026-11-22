package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss;

import com.gametechbc.traveloptics.api.entity.IDamageCappedEntity;
import com.gametechbc.traveloptics.api.entity.TravelopticsBossInfo;
import com.gametechbc.traveloptics.api.entity.ai.ComboWizardAttackGoal;
import com.gametechbc.traveloptics.api.entity.ai.HurtByNearestTargetGoal;
import com.gametechbc.traveloptics.api.utils.TOEntityUtils;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.config.EntityConfig;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle.NightwardenPhaseThreeSwapAnimatedParticle;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese.NightwardenAntiCCHandler;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese.NightwardenAntiCheeseTeleportHandler;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese.NightwardenAntiCheeseVoidTeleportHandler;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese.NightwardenReturnHomeHandler;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese.NightwardenSummonCheeseHandler;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.NightwardenMusicManager;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.NightwardenTargetVelocityTracker;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_defeated.NightwardenDefeatedEntity;
import com.gametechbc.traveloptics.entity.mobs.void_tome.VoidTomeEntity;
import com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star.DyingStarEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsColors;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.network.IClientEventEntity;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.entity.mobs.IAnimatedAttacker;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.goals.PatrolNearLocationGoal;
import io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.NotIdioticNavigation;
import io.redspace.ironsspellbooks.network.EntityEventPacket;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.AnimationController.State;
import software.bernie.geckolib.animation.PlayState;

public class NightwardenBossEntity
   extends AbstractSpellCastingMob
   implements Enemy,
   IAnimatedAttacker,
   IClientEventEntity,
   AntiMagicSusceptible,
   IDamageCappedEntity {
   private boolean collectedLoot = false;
   private final List<ItemStack> deathItems = new ArrayList<>();
   public static final byte STOP_MUSIC = 0;
   public static final byte START_MUSIC = 1;
   private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(NightwardenBossEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<CompoundTag> DAMAGE_ADAPTATION = SynchedEntityData.defineId(
      NightwardenBossEntity.class, EntityDataSerializers.COMPOUND_TAG
   );
   private static final EntityDataAccessor<BlockPos> HOME_POS = SynchedEntityData.defineId(NightwardenBossEntity.class, EntityDataSerializers.BLOCK_POS);
   private static final EntityDataAccessor<Float> RESURGENCE = SynchedEntityData.defineId(NightwardenBossEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> SHOULD_SHOW_WINGS = SynchedEntityData.defineId(
      NightwardenBossEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> SHOULD_SHOW_WEAPON = SynchedEntityData.defineId(
      NightwardenBossEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> HAS_PENDING_RESURGENCE = SynchedEntityData.defineId(
      NightwardenBossEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> SHOULD_SPAWN_RING_PARTICLE = SynchedEntityData.defineId(
      NightwardenBossEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Integer> DIFFICULTY = SynchedEntityData.defineId(NightwardenBossEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> STORED_YROT = SynchedEntityData.defineId(NightwardenBossEntity.class, EntityDataSerializers.FLOAT);
   private final TravelopticsBossInfo bossEvent = new TravelopticsBossInfo(this.getDisplayName(), BossBarColor.PURPLE, true, 0);
   private final TravelopticsBossInfo bossEvent1 = new TravelopticsBossInfo(Component.translatable("entity.cataclysm.rage_meter"), BossBarColor.PURPLE, false, 1);
   private final NightwardenReturnHomeHandler returnHomeHandler = new NightwardenReturnHomeHandler();
   private int transitionElapsed = 0;
   private int transitionTime = 140;
   private static final int TRANSITION_ONE_DURATION = 257;
   private static final int TRANSITION_TWO_DURATION = 410;
   public boolean isMeleeing;
   private int wingVisibilityTimer = 0;
   private int weaponVisibilityTimer = 0;
   private int ringParticleTimer = 0;
   private int stuckCounter = 0;
   private static final int STUCK_TICKS_THRESHOLD = 60;
   private int destroyBlockDelay = 0;
   private int bookshelfSpawnCooldown = 0;
   private int resurgenceCooldown = 0;
   private static final int resurgenceIFrameDuration = 10;
   private boolean hasShownCounterspellHint = false;
   private int counterspellHintTicks = 0;
   private boolean lockRotation = false;
   private static final float ADAPTED_DAMAGE_REDUCTION = 0.2F;
   private static final float IMMUNE_DAMAGE_REDUCTION = 0.1F;
   private static final float PHASE_TWO_INVALID_REDUCTION = 0.1F;
   private static final AttributeModifier HARD_HEALTH_MODIFIER = new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_a1b2c3d4e5f67890abcdef1234567890"), 0.75, Operation.ADD_MULTIPLIED_TOTAL
   );
   private static final AttributeModifier HARD_DAMAGE_MODIFIER = new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_b2c3d4e5f6a78901bcdef12345678901"), 0.5, Operation.ADD_MULTIPLIED_TOTAL
   );
   private static final AttributeModifier HARD_SPELL_POWER_MODIFIER = new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_c3d4e5f6a7b89012cdef123456789012"), 0.5, Operation.ADD_MULTIPLIED_TOTAL
   );
   private static final AttributeModifier APOTH_HEALTH_MODIFIER = new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_d4e5f6a7b8c90123def4234567890123"), 25.0, Operation.ADD_MULTIPLIED_TOTAL
   );
   private static final AttributeModifier APOTH_DAMAGE_MODIFIER = new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_e5f6a7b8c9d01234ef56345678901234"), 2.0, Operation.ADD_MULTIPLIED_TOTAL
   );
   private static final AttributeModifier APOTH_SPELL_POWER_MODIFIER = new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_f6a7b8c9d0e12345f678456789012345"), 3.0, Operation.ADD_MULTIPLIED_TOTAL
   );
   private final RawAnimation phase_transition_1_animation = RawAnimation.begin().thenPlay("nightwarden_phase_swap_melee_1");
   private final RawAnimation phase_transition_2_animation = RawAnimation.begin().thenPlay("nightwarden_phase_swap_magic");
   private final RawAnimation deathAnimation = RawAnimation.begin().thenPlay("nightwarden_death");
   private final AnimationController<NightwardenBossEntity> meleeController = new AnimationController(this, "nightwarden_melee", 0, this::meleePredicate);
   private static final Set<String> NO_HEAD_ANIMATION_IDS = Set.of(
      "nightwarden_teleport_spin",
      "nightwarden_scythe_throw",
      "nightwarden_scythe_right_swing",
      "nightwarden_scythe_left_swing",
      "nightwarden_scythe_ten_combo",
      "nightwarden_scythe_jump_combo",
      "nightwarden_scythe_big_slam",
      "nightwarden_scythe_ult",
      "nightwarden_scythe_spin_forward",
      "nightwarden_scythe_clone_slashes",
      "nightwarden_scythe_ground_slam_clone",
      "nightwarden_scythe_spinning_clone",
      "nightwarden_scythe_spin_forward_phase_three"
   );
   RawAnimation animationToPlay = null;
   private String lastAnimationId = null;

   public NightwardenBossEntity(Level pLevel) {
      this(TravelopticsEntities.NIGHTWARDEN_BOSS.get(), pLevel);
      this.setPersistenceRequired();
      this.noCulling = true;
   }

   public NightwardenBossEntity(EntityType<NightwardenBossEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setPersistenceRequired();
      this.xpReward = 450;
      this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue((double)2.0F);
      this.noCulling = true;
      this.lookControl = this.createLookControl();
      this.moveControl = this.createMoveControl();
   }

   public float getDamageCap() {
      return ((Double)EntityConfig.nightwardenMaxDamageCeiling.get()).floatValue();
   }

   @Override
   public float getDamageCap(DamageSource source) {
      return this.getDamageCap();
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(PHASE, NightwardenBossEntity.Phase.FIRST.value);
      builder.define(DAMAGE_ADAPTATION, new CompoundTag());
      builder.define(HOME_POS, BlockPos.ZERO);
      builder.define(RESURGENCE, 0.0F);
      builder.define(SHOULD_SHOW_WINGS, false);
      builder.define(SHOULD_SHOW_WEAPON, false);
      builder.define(HAS_PENDING_RESURGENCE, false);
      builder.define(SHOULD_SPAWN_RING_PARTICLE, false);
      builder.define(DIFFICULTY, 0);
      builder.define(STORED_YROT, 0.0F);
   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("phase", (Integer)this.entityData.get(PHASE));
      pCompound.putInt("transitionTime", this.transitionTime);
      pCompound.put("DamageAdaptation", (Tag)this.entityData.get(DAMAGE_ADAPTATION));
      pCompound.putFloat("ResurgenceCounter", this.getResurgenceCounter());
      pCompound.putBoolean("HasPendingResurgence", (Boolean)this.entityData.get(HAS_PENDING_RESURGENCE));
      BlockPos home = this.getHomePos();
      pCompound.putInt("HomePosX", home.getX());
      pCompound.putInt("HomePosY", home.getY());
      pCompound.putInt("HomePosZ", home.getZ());
      pCompound.putInt("BookshelfSpawnCooldown", this.bookshelfSpawnCooldown);
      pCompound.putBoolean("HasShownCounterspellHint", this.hasShownCounterspellHint);
      pCompound.putInt("Difficulty", this.getDifficulty());
      pCompound.putFloat("StoredYRot", this.getStoredYRot());
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      if (this.hasCustomName()) {
         this.bossEvent.setName(this.getDisplayName());
      }

      int savedPhase = pCompound.getInt("phase");
      this.setPhase(NightwardenBossEntity.Phase.values()[savedPhase]);
      if (this.isPhaseOneTransitioning() || this.isPhaseTwoTransitioning()) {
         this.transitionTime = pCompound.getInt("transitionTime");
      }

      if (this.isPhase(NightwardenBossEntity.Phase.SECOND)) {
         this.setPhaseTwoGoals();
      } else if (this.isPhase(NightwardenBossEntity.Phase.THIRD)) {
         this.setPhaseThreeGoals();
      }

      if (pCompound.contains("DamageAdaptation")) {
         this.entityData.set(DAMAGE_ADAPTATION, pCompound.getCompound("DamageAdaptation"));
      }

      if (pCompound.contains("ResurgenceCounter", 5)) {
         this.setResurgenceCounter(pCompound.getFloat("ResurgenceCounter"));
      }

      if (pCompound.contains("HasPendingResurgence")) {
         this.entityData.set(HAS_PENDING_RESURGENCE, pCompound.getBoolean("HasPendingResurgence"));
      }

      int x = pCompound.getInt("HomePosX");
      int y = pCompound.getInt("HomePosY");
      int z = pCompound.getInt("HomePosZ");
      this.setHomePos(new BlockPos(x, y, z));
      this.bookshelfSpawnCooldown = pCompound.getInt("BookshelfSpawnCooldown");
      if (pCompound.contains("HasShownCounterspellHint")) {
         this.hasShownCounterspellHint = pCompound.getBoolean("HasShownCounterspellHint");
      }

      if (pCompound.contains("Difficulty")) {
         this.setDifficulty(pCompound.getInt("Difficulty"));
      }

      if (pCompound.contains("StoredYRot")) {
         this.setStoredYRot(pCompound.getFloat("StoredYRot"));
      }
   }

   public boolean isPhaseOneTransitioning() {
      return this.isPhase(NightwardenBossEntity.Phase.TRANSITION_1);
   }

   public boolean isPhaseTwoTransitioning() {
      return this.isPhase(NightwardenBossEntity.Phase.TRANSITION_2);
   }

   public boolean isPhaseTransitioning() {
      return this.isPhaseOneTransitioning() || this.isPhaseTwoTransitioning() || this.isPhase(NightwardenBossEntity.Phase.DEATH);
   }

   private void setPhase(int phase) {
      this.entityData.set(PHASE, phase);
   }

   private void setPhase(NightwardenBossEntity.Phase phase) {
      this.entityData.set(PHASE, phase.value);
   }

   public boolean isPhase(NightwardenBossEntity.Phase phase) {
      return (Integer)this.entityData.get(PHASE) == phase.value;
   }

   public NightwardenBossEntity.Phase getCurrentPhase() {
      int phaseValue = (Integer)this.entityData.get(PHASE);

      for (NightwardenBossEntity.Phase phase : NightwardenBossEntity.Phase.values()) {
         if (phase.value == phaseValue) {
            return phase;
         }
      }

      return NightwardenBossEntity.Phase.FIRST;
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.MAX_HEALTH, 600.0)
         .add(Attributes.ATTACK_DAMAGE, 18.0)
         .add(Attributes.FOLLOW_RANGE, 70.0)
         .add(Attributes.MOVEMENT_SPEED, 0.2)
         .add(Attributes.ARMOR, 10.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.2)
         .add(AttributeRegistry.SPELL_POWER, 1.5)
         .add(AttributeRegistry.SPELL_RESIST, 1.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   public void handleClientEvent(byte eventId) {
      switch (eventId) {
         case 0:
            NightwardenMusicManager.stop(this);
            break;
         case 1:
            NightwardenMusicManager.createOrResumeInstance(this);
      }
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
      this.setHomePos(this.blockPosition());
      if (this.isHardMode() || this.isOverdoseMode()) {
         this.applyDifficultyModifiers();
      }

      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   public void setHomePos(BlockPos homePos) {
      this.entityData.set(HOME_POS, homePos);
   }

   public BlockPos getHomePos() {
      return (BlockPos)this.entityData.get(HOME_POS);
   }

   private float getAdaptiveCap() {
      return this.getMaxHealth() / 10.0F;
   }

   public float getResurgenceCounter() {
      return (Float)this.entityData.get(RESURGENCE);
   }

   private float getMaxResurgenceCounter() {
      return Math.max(50.0F, this.getMaxHealth() * 0.3F);
   }

   public void setResurgenceCounter(float value) {
      this.entityData.set(RESURGENCE, value);
   }

   public void addResurgence(float amount, boolean applyCooldown, boolean showDebug) {
      float max = this.getMaxResurgenceCounter();
      float current = this.getResurgenceCounter();
      if (current < max) {
         float updated = Math.min(current + amount, max);
         this.setResurgenceCounter(updated);
         if (updated >= max) {
            this.entityData.set(HAS_PENDING_RESURGENCE, true);
         }

         if (applyCooldown) {
            this.resurgenceCooldown = 10;
         }

         if (showDebug) {
            System.out
               .printf(
                  "[Resurgence Debug] Added: %.2f | New: %.2f / %.2f | ApplyCooldown: %b | Cooldown: %d%n",
                  amount,
                  updated,
                  max,
                  applyCooldown,
                  this.resurgenceCooldown
               );
         }
      }
   }

   public float getResurgenceScaledAttack() {
      float base = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
      float progress = Mth.clamp(this.getResurgenceCounter() / this.getMaxResurgenceCounter(), 0.0F, 1.0F);
      float bonusMultiplier = 1.0F + 0.3F * progress;
      return base * bonusMultiplier;
   }

   public float getResurgenceScaledLifesteal(float baseLifesteal) {
      float progress = Mth.clamp(this.getResurgenceCounter() / this.getMaxResurgenceCounter(), 0.0F, 1.0F);
      float bonusMultiplier = 1.0F + 0.3F * progress;
      return baseLifesteal * bonusMultiplier;
   }

   public boolean hasPendingResurgence() {
      return (Boolean)this.entityData.get(HAS_PENDING_RESURGENCE);
   }

   public void setShouldShowWings(boolean shouldShow, int durationTicks) {
      this.entityData.set(SHOULD_SHOW_WINGS, shouldShow);
      if (shouldShow) {
         this.wingVisibilityTimer = durationTicks;
      }
   }

   public boolean isShowingWings() {
      return (Boolean)this.entityData.get(SHOULD_SHOW_WINGS);
   }

   public void setShouldShowWeapon(boolean shouldShow, int durationTicks) {
      this.entityData.set(SHOULD_SHOW_WEAPON, shouldShow);
      if (shouldShow) {
         this.weaponVisibilityTimer = durationTicks;
      }
   }

   public boolean isShowingWeapon() {
      return (Boolean)this.entityData.get(SHOULD_SHOW_WEAPON);
   }

   public boolean shouldSpawnRingParticle() {
      return (Boolean)this.entityData.get(SHOULD_SPAWN_RING_PARTICLE);
   }

   public void setShouldSpawnRingParticle(boolean shouldSpawn, int durationTicks) {
      this.entityData.set(SHOULD_SPAWN_RING_PARTICLE, shouldSpawn);
      if (shouldSpawn) {
         this.ringParticleTimer = durationTicks;
      }
   }

   public void setLockRotation(boolean dashing) {
      this.lockRotation = dashing;
   }

   public boolean isRotationLocked() {
      return this.lockRotation;
   }

   public float getStoredYRot() {
      return (Float)this.entityData.get(STORED_YROT);
   }

   public void setStoredYRot(float yRot) {
      this.entityData.set(STORED_YROT, yRot);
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

   private ComboWizardAttackGoal getMagicCombatGoal() {
      return new ComboWizardAttackGoal(this, 1.25, 40, 40)
         .addCombo(
            1,
            List.of(
               (AbstractSpell)SpellRegistry.MAGIC_MISSILE_SPELL.get(),
               (AbstractSpell)SpellRegistry.MAGIC_MISSILE_SPELL.get(),
               (AbstractSpell)SpellRegistry.MAGIC_ARROW_SPELL.get()
            )
         )
         .addCombo(2, List.of((AbstractSpell)SpellRegistry.MAGIC_ARROW_SPELL.get(), (AbstractSpell)TravelopticsSpells.VORTEX_PUNCH_SPELL.get()))
         .setComboCooldown(80, 80)
         .setSpellQuality(1.0F, 1.2F)
         .setSingleUseSpell((AbstractSpell)TravelopticsSpells.ORBITAL_VOID_SPELL.get(), 200, 400, 3, 4);
   }

   private NightwardenAttackGoal getMeleeCombatGoal() {
      return (NightwardenAttackGoal)new NightwardenAttackGoal(this, 1.0, 50, 75, 35.0F)
         .setComboChance(1.0F)
         .setMeleeBias(1.0F, 1.0F)
         .setMeleeAttackInverval(20, 30)
         .setAllowFleeing(false)
         .setSpellQuality(0.3F, 0.5F)
         .setSpells(List.of(), List.of(), List.of(), List.of());
   }

   protected void registerGoals() {
      this.setPhaseOneGoals();
      this.targetSelector.addGoal(1, new HurtByNearestTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, AbstractIllager.class, true));
   }

   private void setPhaseOneGoals() {
      this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
      this.goalSelector.removeAllGoals(x -> true);
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(3, this.getMagicCombatGoal());
      this.goalSelector.addGoal(5, new PatrolNearLocationGoal(this, 32.0F, 0.9F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
   }

   private void setPhaseTwoGoals() {
      this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
      this.goalSelector.removeAllGoals(x -> true);
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(3, this.getMeleeCombatGoal());
      this.goalSelector.addGoal(5, new PatrolNearLocationGoal(this, 32.0F, 0.9F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
   }

   private void setPhaseThreeGoals() {
      this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
      this.goalSelector.removeAllGoals(x -> true);
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(3, this.getMeleeCombatGoal());
      this.goalSelector.addGoal(5, new PatrolNearLocationGoal(this, 32.0F, 0.9F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.hasUsedSingleAttack = false;
   }

   public void setCustomName(@Nullable Component pName) {
      super.setCustomName(pName);
      this.bossEvent.setName(this.getDisplayName());
   }

   protected void triggerBreak(boolean doGoalStuff) {
      this.playSound((SoundEvent)TravelopticsSounds.BOSS_BREAK.get(), 3.0F, 1.0F);
      TravelopticsMessages.sendBossBreakToRange(this, 0.5F, 64.0);
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(),
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), 5.0F),
            this.getX(),
            this.getY() + 1.8F,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            false
         );
      }

      if (doGoalStuff) {
         this.castComplete();
         this.cancelCast();
         this.getMagicCombatGoal().stop();
      }
   }

   private void applyDifficultyModifiers() {
      if (this.isHardMode()) {
         AttributeInstance healthAttribute = this.getAttribute(Attributes.MAX_HEALTH);
         if (healthAttribute != null && !healthAttribute.hasModifier(HARD_HEALTH_MODIFIER.id())) {
            healthAttribute.addPermanentModifier(HARD_HEALTH_MODIFIER);
            this.setHealth(this.getMaxHealth());
         }

         AttributeInstance damageAttribute = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (damageAttribute != null && !damageAttribute.hasModifier(HARD_DAMAGE_MODIFIER.id())) {
            damageAttribute.addPermanentModifier(HARD_DAMAGE_MODIFIER);
         }

         AttributeInstance spellPowerAttribute = this.getAttribute(AttributeRegistry.SPELL_POWER);
         if (spellPowerAttribute != null && !spellPowerAttribute.hasModifier(HARD_SPELL_POWER_MODIFIER.id())) {
            spellPowerAttribute.addPermanentModifier(HARD_SPELL_POWER_MODIFIER);
         }
      } else if (this.isOverdoseMode()) {
         AttributeInstance healthAttributex = this.getAttribute(Attributes.MAX_HEALTH);
         if (healthAttributex != null && !healthAttributex.hasModifier(APOTH_HEALTH_MODIFIER.id())) {
            healthAttributex.addPermanentModifier(APOTH_HEALTH_MODIFIER);
            this.setHealth(this.getMaxHealth());
         }

         AttributeInstance damageAttributex = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (damageAttributex != null && !damageAttributex.hasModifier(APOTH_DAMAGE_MODIFIER.id())) {
            damageAttributex.addPermanentModifier(APOTH_DAMAGE_MODIFIER);
         }

         AttributeInstance spellPowerAttribute = this.getAttribute(AttributeRegistry.SPELL_POWER);
         if (spellPowerAttribute != null && !spellPowerAttribute.hasModifier(APOTH_SPELL_POWER_MODIFIER.id())) {
            spellPowerAttribute.addPermanentModifier(APOTH_SPELL_POWER_MODIFIER);
         }
      }
   }

   public void tick() {
      super.tick();
      this.passiveTick();
      float phaseOneThreshold = this.getMaxHealth() * 0.8F;
      float phaseTwoThreshold = this.getMaxHealth() * 0.4F;
      if (!this.level().isClientSide) {
         if (this.isPhase(NightwardenBossEntity.Phase.FIRST)) {
            if (this.getHealth() <= phaseOneThreshold) {
               if (!this.isDeadOrDying()) {
                  this.setHealth(phaseOneThreshold);
               }

               this.triggerBreak(true);
               this.setPhase(NightwardenBossEntity.Phase.TRANSITION_1);
               this.transitionTime = 257;
               this.transitionElapsed = 0;
               this.setInvulnerable(true);
               this.triggerAnim("nightwarden_transition", "phase_1_to_2");
            }
         } else if (this.isPhase(NightwardenBossEntity.Phase.TRANSITION_1)) {
            this.transitionElapsed++;
            if (this.getTarget() != null) {
               if (this.transitionElapsed <= 6 && this.transitionElapsed % 2 == 0) {
                  this.forceFaceTarget();
               } else if (this.transitionElapsed >= 128 && this.transitionElapsed < 134 && this.transitionElapsed % 2 == 0) {
                  this.forceFaceTarget();
               }
            }

            if (!this.level().isClientSide) {
               this.createPhaseTransitionParticles(this.transitionElapsed);
            }

            this.handlePhaseOneToTwoTransition();
            if (this.transitionElapsed % 3 == 0 && this.transitionElapsed < 128) {
               TravelopticsMessages.sendBossMessageToRange(
                  this,
                  Component.translatable("entity.traveloptics.message.nightwarden.phase_two_warning.1"),
                  TravelopticsColors.rgbToARGB(6619356, 0.5F),
                  100,
                  32.0,
                  false
               );
            }

            if (--this.transitionTime <= 0) {
               this.setPhase(NightwardenBossEntity.Phase.SECOND);
               this.setPhaseTwoGoals();
               this.setInvulnerable(false);
            }
         } else if (this.isPhase(NightwardenBossEntity.Phase.SECOND)) {
            if (this.getHealth() <= phaseTwoThreshold) {
               if (!this.isDeadOrDying()) {
                  this.setHealth(phaseTwoThreshold);
               }

               this.triggerBreak(false);
               this.setPhase(NightwardenBossEntity.Phase.TRANSITION_2);
               this.transitionTime = 410;
               this.transitionElapsed = 0;
               this.setInvulnerable(true);
               this.triggerAnim("nightwarden_transition", "phase_2_to_3");
            }
         } else if (this.isPhase(NightwardenBossEntity.Phase.TRANSITION_2)) {
            this.setShouldShowWings(true, 2);
            this.transitionElapsed++;
            if (this.getTarget() != null) {
               if (this.transitionElapsed <= 6 && this.transitionElapsed % 2 == 0) {
                  this.forceFaceTarget();
               } else if (this.transitionElapsed >= 205 && this.transitionElapsed < 211 && this.transitionElapsed % 2 == 0) {
                  this.forceFaceTarget();
               }
            }

            if (!this.level().isClientSide) {
               this.createPhaseTransitionParticles(this.transitionElapsed);
            }

            this.handleSupernovaSequence();
            if (this.transitionElapsed % 3 == 0) {
               float thirdDuration = 136.66667F;
               if ((float)this.transitionElapsed < thirdDuration) {
                  TOGeneralUtils.notifyPlayersInRange(
                     this, Component.translatable("entity.traveloptics.message.nightwarden.phase_three_warning.1").withStyle(ChatFormatting.RED), 32.0
                  );
               } else if ((float)this.transitionElapsed < 2.0F * thirdDuration) {
                  TravelopticsMessages.sendBossMessageToRange(
                     this,
                     Component.translatable("entity.traveloptics.message.nightwarden.phase_three_warning.2"),
                     TravelopticsColors.rgbToARGB(6619356, 0.5F),
                     60,
                     32.0,
                     false
                  );
               } else {
                  TravelopticsMessages.sendBossMessageToRange(
                     this,
                     Component.translatable("entity.traveloptics.message.nightwarden.phase_three_warning.3"),
                     TravelopticsColors.rgbToARGB(6619356, 0.5F),
                     60,
                     32.0,
                     false
                  );
               }
            }

            if (--this.transitionTime <= 0) {
               this.setPhase(NightwardenBossEntity.Phase.THIRD);
               this.setPhaseThreeGoals();
               this.setInvulnerable(false);
            }
         } else if (this.isPhase(NightwardenBossEntity.Phase.THIRD)) {
         }
      }

      if (this.level().isClientSide && this.shouldSpawnRingParticle() && this.tickCount % 4 == 0) {
         double x = this.getX();
         double y = this.getY() + (double)(this.getBbHeight() / 2.0F);
         double z = this.getZ();
         float yaw = (float)Math.toRadians((double)(-this.getYRot()));
         float yaw2 = (float)Math.toRadians((double)(-this.getYRot() + 180.0F));
         float pitch = (float)Math.toRadians((double)(-this.getXRot()));
         this.level().addParticle(new RingParticleOptions(yaw, pitch, 40, 161, 83, 254, 1.0F, 50.0F, false, 3), x, y, z, 0.0, 0.0, 0.0);
         this.level().addParticle(new RingParticleOptions(yaw2, pitch, 40, 161, 83, 254, 1.0F, 50.0F, false, 3), x, y, z, 0.0, 0.0, 0.0);
      }
   }

   private void passiveTick() {
      this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
      this.bossEvent1.setProgress(this.getResurgenceCounter() / this.getMaxResurgenceCounter());
      if (this.wingVisibilityTimer > 0) {
         this.wingVisibilityTimer--;
         if (this.wingVisibilityTimer == 0) {
            this.entityData.set(SHOULD_SHOW_WINGS, false);
         }
      }

      if (this.weaponVisibilityTimer > 0) {
         this.weaponVisibilityTimer--;
         if (this.weaponVisibilityTimer == 0) {
            this.entityData.set(SHOULD_SHOW_WEAPON, false);
         }
      }

      if (this.ringParticleTimer > 0) {
         this.ringParticleTimer--;
         if (this.ringParticleTimer == 0) {
            this.entityData.set(SHOULD_SPAWN_RING_PARTICLE, false);
         }
      }

      if (this.resurgenceCooldown > 0) {
         this.resurgenceCooldown--;
      }

      if (this.destroyBlockDelay > 0) {
         this.destroyBlockDelay--;
      }

      if (!this.level().isClientSide && this.tickCount % 60 == 0) {
         this.addResurgence(1.0F, false, false);
      }

      if (!this.hasShownCounterspellHint && this.getResurgenceCounter() >= this.getMaxResurgenceCounter()) {
         this.hasShownCounterspellHint = true;
         this.counterspellHintTicks = 30;
      }

      if (this.counterspellHintTicks > 0) {
         this.counterspellHintTicks--;
         TravelopticsMessages.sendBossMessageToRange(
            this,
            Component.translatable("entity.traveloptics.message.nightwarden.counterspell_hint"),
            TravelopticsColors.rgbToARGB(6619356, 0.5F),
            100,
            32.0,
            false
         );
      }

      if (!this.isNoAi() && this.getTarget() != null && this.getTarget().isAlive()) {
         LivingEntity target = this.getTarget();
         boolean targetIsHighGround = target.getY() > this.getY() + 3.0;
         if (targetIsHighGround) {
            this.stuckCounter++;
         } else {
            this.stuckCounter = 0;
         }

         if (this.stuckCounter >= 60) {
            NightwardenAntiCheeseTeleportHandler.tryTeleport(this, target, 50, true, true);
            this.stuckCounter = 0;
         }
      }

      if (!this.level().isClientSide()) {
         this.returnHomeHandler.tick(this, this.getHomePos());
      }

      NightwardenSummonCheeseHandler.tick(this, 8.0, 0.1F, 0.5F);
      NightwardenAntiCCHandler.tick(this);
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.isAggressive() && !this.level().isClientSide && this.isPhase(NightwardenBossEntity.Phase.FIRST) && this.bookshelfSpawnCooldown-- <= 0) {
         this.bookshelfSpawnCooldown = 400;
         this.spawnVoidTomes(this.level(), true);
         this.spawnVoidTomes(this.level(), false);
      }
   }

   protected void tickDeath() {
      this.deathTime++;
      if (this.deathTime == 1) {
         this.setPhase(NightwardenBossEntity.Phase.DEATH);
         this.animationToPlay = this.deathAnimation;
      }

      if (this.deathTime == 10 && !this.level().isClientSide && !this.collectedLoot) {
         this.populateDeathLootForNightwarden();
      }

      if (this.deathTime == 180 && !this.level().isClientSide) {
         BlockPos home = this.getHomePos();
         NightwardenDefeatedEntity defeated = new NightwardenDefeatedEntity(
            TravelopticsEntities.NIGHTWARDEN_DEFEATED.get(), this.level()
         );
         defeated.moveTo((double)home.getX() + 0.5, (double)home.getY(), (double)home.getZ() + 0.5, this.getStoredYRot(), 0.0F);
         defeated.setCooldown(3600);
         defeated.finalizeSpawn((ServerLevel)this.level(), this.level().getCurrentDifficultyAt(home), MobSpawnType.TRIGGERED, null);
         this.level().addFreshEntity(defeated);
         if (!this.deathItems.isEmpty()) {
            ItemStack currentStack = ItemStack.EMPTY;

            while (!this.deathItems.isEmpty() || !currentStack.isEmpty()) {
               if (currentStack.isEmpty()) {
                  currentStack = this.deathItems.remove(0);
               }

               if (currentStack.getCount() > 0) {
                  ItemStack one = currentStack.copy();
                  one.setCount(1);
                  currentStack.shrink(1);
                  this.spawnAtLocation(one);
               }
            }
         }

         this.level().broadcastEntityEvent(this, (byte)60);
      }

      if (this.deathTime >= 185) {
         if (!this.level().isClientSide) {
            TravelopticsMessages.sendChallengeCompleteToRange(
               this,
               Component.translatable("gui.overlay.traveloptics.challenge_complete.challenge"),
               Component.translatable("gui.overlay.traveloptics.challenge_complete.complete"),
               this.tickCount,
               10572798,
               200,
               64.0
            );
         }

         this.remove(RemovalReason.KILLED);
      }
   }

   public void onAntiMagic(MagicData magicData) {
      if ((Boolean)this.entityData.get(HAS_PENDING_RESURGENCE)) {
         this.entityData.set(HAS_PENDING_RESURGENCE, false);
         this.setResurgenceCounter(0.0F);
         this.triggerResurgenceBlast();
         TravelopticsMessages.sendBossBreakToRange(this, 0.5F, 64.0);
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0F, 0.03F, 5, 0, 2, false);
      }
   }

   public boolean hurt(DamageSource source, float damage) {
      NightwardenAntiCheeseVoidTeleportHandler.handleVoidDamage(this, source);
      if (source.is(DamageTypes.IN_WALL) && this.destroyBlockDelay <= 0) {
         TOGeneralUtils.doMobBreakSuffocatingBlocks(this);
         this.destroyBlockDelay = 40;
      }

      if (source.is(TravelopticsTags.BYPASSES_ADAPTATION)) {
         return super.hurt(source, damage);
      } else {
         Entity attacker = source.getEntity();
         ResourceLocation damageType = this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getKey(source.type());
         boolean isFullyAdapted = false;
         boolean isAdaptable = false;
         if (this.isPhase(NightwardenBossEntity.Phase.FIRST)) {
            isAdaptable = NightwardenAdaptRegistry.isMagicAdaptable(source, damageType);
         } else if (this.isPhase(NightwardenBossEntity.Phase.THIRD)) {
            isAdaptable = NightwardenAdaptRegistry.isMagicAdaptable(source, damageType) || NightwardenAdaptRegistry.isAllowedInMeleePhase(source, damageType);
         }

         float maxAdaptation = this.getAdaptiveCap();
         if (this.isPhase(NightwardenBossEntity.Phase.SECOND)) {
            if (!NightwardenAdaptRegistry.isAllowedInMeleePhase(source, damageType)) {
               float baseDamage = damage * 0.1F;
               if (this.resurgenceCooldown == 0) {
                  this.addResurgence(baseDamage, true, false);
               }

               return super.hurt(source, baseDamage);
            } else {
               return super.hurt(source, damage);
            }
         } else {
            CompoundTag adaptationData = (CompoundTag)this.entityData.get(DAMAGE_ADAPTATION);

            assert damageType != null;

            String damageKey = damageType.toString();
            float currentAdaptation = adaptationData.getFloat(damageKey);
            float adaptedDamage;
            if (isAdaptable) {
               float adaptationRatio = Mth.clamp(currentAdaptation / maxAdaptation, 0.0F, 1.0F);
               float damageScale = 1.0F - 0.8F * adaptationRatio;
               adaptedDamage = damage * damageScale;
               if (adaptationRatio >= 1.0F) {
                  isFullyAdapted = true;
                  this.sendAdaptationMessage(damageType, 0.3F, attacker, false);
               }
            } else {
               adaptedDamage = damage * 0.1F;
               isFullyAdapted = true;
            }

            float preHealth = this.getHealth();
            boolean result = super.hurt(source, adaptedDamage);
            float actualDamageTaken = preHealth - this.getHealth();
            if (result && !(actualDamageTaken <= 0.0F)) {
               if (isAdaptable && currentAdaptation < maxAdaptation) {
                  float newAdaptation = currentAdaptation + actualDamageTaken;
                  if (newAdaptation >= maxAdaptation) {
                     this.sendAdaptationMessage(damageType, 1.0F, attacker, true);
                  }

                  adaptationData.putFloat(damageKey, Math.min(maxAdaptation, newAdaptation));
                  this.entityData.set(DAMAGE_ADAPTATION, adaptationData);
               }

               boolean shouldCountResurgence = !isAdaptable && !this.isPhase(NightwardenBossEntity.Phase.SECOND)
                  || isAdaptable && currentAdaptation > 0.0F
                  || isFullyAdapted;
               if (shouldCountResurgence && this.resurgenceCooldown == 0) {
                  this.addResurgence(actualDamageTaken, true, false);
               }

               if (this.getTarget() != null && this.getTarget().isAlive()) {
                  LivingEntity target = this.getTarget();
                  if (!this.hasLineOfSight(target)) {
                     NightwardenAntiCheeseTeleportHandler.tryTeleport(this, target, 50, true, false);
                  }
               }

               return result;
            } else {
               return result;
            }
         }
      }
   }

   private void triggerResurgenceBlast() {
      AABB area = this.getBoundingBox().inflate(64.0);

      for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
         for (MobEffectInstance effect : new ArrayList<>(entity.getActiveEffects())) {
            entity.removeEffect(effect.getEffect());
         }
      }

      CompoundTag adaptationData = (CompoundTag)this.entityData.get(DAMAGE_ADAPTATION);

      for (String key : adaptationData.getAllKeys()) {
         adaptationData.remove(key);
      }

      this.entityData.set(DAMAGE_ADAPTATION, adaptationData);
      TravelopticsMessages.sendBossMessageToRange(
         this, Component.translatable("entity.traveloptics.message.nightwarden_adaptation_wave"), TravelopticsColors.rgbToARGB(6619356, 0.5F), 60, 32.0, false
      );
      this.playSound((SoundEvent)TravelopticsSounds.BOSS_BREAK.get(), 3.5F, 1.0F);
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(),
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), 32.0F),
            this.getX(),
            this.getY() + 0.165F,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 32.0F, 0.025F, 5, 0, 5, false);
      }
   }

   protected void sendAdaptationMessage(ResourceLocation damageType, float chance, @Nullable Entity attacker, boolean showInFancy) {
      if (this.random.nextFloat() < chance && attacker instanceof ServerPlayer player) {
         String translationKey = "the_nightwarden_adaptation.damage_type." + damageType.getNamespace() + "." + damageType.getPath();
         Component message = Component.translatable(
               "entity.traveloptics.message.nightwarden_adapted", new Object[]{Component.translatable(translationKey).withStyle(ChatFormatting.RED)}
            )
            .withStyle(ChatFormatting.WHITE);
         if (showInFancy) {
            TravelopticsMessages.sendBossMessage(player, message, TravelopticsColors.rgbToARGB(6619356, 0.5F), 120, false);
         } else {
            player.displayClientMessage(message, true);
         }
      }
   }

   public boolean isCastingAnimatedSpells(AbstractSpell... spellsToCheck) {
      if (!this.isCasting()) {
         return false;
      } else {
         SpellData currentSpellData = this.getMagicData().getCastingSpell();
         if (currentSpellData == null) {
            return false;
         } else {
            AbstractSpell currentSpell = currentSpellData.getSpell();

            for (AbstractSpell spell : spellsToCheck) {
               if (currentSpell.equals(spell)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public void setYRot(float yRot) {
      if (!this.lockRotation) {
         super.setYRot(yRot);
      }
   }

   public void setXRot(float xRot) {
      if (!this.lockRotation) {
         super.setXRot(xRot);
      }
   }

   private void spawnVoidTomes(Level world, boolean left) {
      float angle = (float)(left ? -90 : 90) * (float) (Math.PI / 180.0);
      Vec3 offset = this.getForward().scale(6.0).yRot(angle);
      Vec3 eyePos = this.getEyePosition();
      Vec3 dest = this.position().add(offset);
      Vec3 spawnPos = Utils.moveToRelativeGroundLevel(this.level(), Utils.raycastForBlock(this.level(), eyePos, dest, Fluid.NONE).getLocation(), 4);
      this.spawnVoidTome(spawnPos, new Vec3(0.0, 1.0, 0.0));
   }

   private void spawnVoidTome(Vec3 basePos, Vec3 localOffset) {
      VoidTomeEntity tome = new VoidTomeEntity(this.level());
      Vec3 forward = this.getLookAngle().normalize();
      Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      Vec3 up = new Vec3(0.0, 1.0, 0.0);
      Vec3 worldOffset = forward.scale(localOffset.z).add(right.scale(localOffset.x)).add(up.scale(localOffset.y));
      Vec3 spawnPos = basePos.add(worldOffset);
      tome.setPos(spawnPos);
      tome.setIsSummoned();
      if (this.getTarget() != null) {
         tome.setTarget(this.getTarget());
      }

      tome.finalizeSpawn((ServerLevel)this.level(), this.level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
      this.level().addFreshEntity(tome);
   }

   private void forceFaceTarget() {
      LivingEntity target = this.getTarget();
      if (target != null) {
         double dx = target.getX() - this.getX();
         double dz = target.getZ() - this.getZ();
         float angle = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
         this.setYBodyRot(angle);
         this.setYHeadRot(angle);
         this.setYRot(angle);
      }
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      return TravelopticsTags.EFFECTIVE_FOR_NIGHTWARDEN_LOOKUP.contains(effectInstance.getEffect()) && super.canBeAffected(effectInstance);
   }

   public boolean isAlliedTo(Entity pEntity) {
      return super.isAlliedTo(pEntity) || pEntity.getType().is(TravelopticsTags.TEAM_THE_NIGHTWARDEN);
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
      return false;
   }

   public boolean removeWhenFarAway(double p_21542_) {
      return false;
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   protected boolean canRide(Entity p_31508_) {
      return false;
   }

   protected boolean isImmobile() {
      return this.isPhaseTransitioning() || super.isImmobile();
   }

   private void populateDeathLootForNightwarden() {
      net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> resourcelocation = this.getLootTable();
      DamageSource damageSource = this.getLastDamageSource();
      if (damageSource != null) {
         LootTable loottable = this.level().getServer().reloadableRegistries().getLootTable(resourcelocation);
         net.minecraft.world.level.storage.loot.LootParams.Builder lootparamsbuilder = new net.minecraft.world.level.storage.loot.LootParams.Builder(
               (ServerLevel)this.level()
            )
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
            .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
            .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity());
         if (this.lastHurtByPlayer != null) {
            lootparamsbuilder = lootparamsbuilder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, this.lastHurtByPlayer).withLuck(this.lastHurtByPlayer.getLuck());
         }

         LootParams lootparams = lootparamsbuilder.create(LootContextParamSets.ENTITY);
         loottable.getRandomItems(lootparams, this.getLootTableSeed(), this.deathItems::add);
         if (this.isHardMode()) {
            loottable.getRandomItems(lootparams, this.getLootTableSeed() + 1L, this.deathItems::add);
         } else if (this.isOverdoseMode()) {
            loottable.getRandomItems(lootparams, this.getLootTableSeed() + 1L, this.deathItems::add);
            int currentCount = this.deathItems.size();
            int bonusCount = Math.max(1, (int)Math.ceil((double)currentCount * 0.25));
            List<ItemStack> bonusLoot = new ArrayList<>();
            loottable.getRandomItems(lootparams, this.getLootTableSeed() + 2L, bonusLoot::add);

            for (int i = 0; i < Math.min(bonusCount, bonusLoot.size()); i++) {
               this.deathItems.add(bonusLoot.get(i));
            }
         }

         this.collectedLoot = true;
      }
   }

   public ItemEntity spawnAtLocation(ItemStack stack) {
      ItemEntity itementity = this.spawnAtLocation(stack, 0.0F);
      if (itementity != null) {
         itementity.setDeltaMovement(itementity.getDeltaMovement().multiply(0.0, 1.5, 0.0));
         itementity.setGlowingTag(true);
         itementity.setExtendedLifetime();
      }

      return itementity;
   }

   protected void dropFromLootTable(DamageSource damageSource, boolean b) {
   }

   public int getExperienceReward() {
      int baseXP = this.xpReward;
      if (this.isHardMode()) {
         return baseXP * 2;
      } else {
         return this.isOverdoseMode() ? baseXP * 10 : baseXP;
      }
   }

   public void startSeenByPlayer(ServerPlayer pPlayer) {
      super.startSeenByPlayer(pPlayer);
      this.bossEvent.addPlayer(pPlayer);
      this.bossEvent1.addPlayer(pPlayer);
      PacketDistributor.sendToPlayer(pPlayer, new EntityEventPacket(this, (byte)1));
   }

   public void stopSeenByPlayer(ServerPlayer pPlayer) {
      super.stopSeenByPlayer(pPlayer);
      this.bossEvent.removePlayer(pPlayer);
      this.bossEvent1.removePlayer(pPlayer);
      PacketDistributor.sendToPlayer(pPlayer, new EntityEventPacket(this, (byte)0));
   }

   public void remove(RemovalReason reason) {
      NightwardenTargetVelocityTracker.removeBossTracker(this);
      super.remove(reason);
   }

   private void createPhaseTransitionParticles(int ticksElapsed) {
      if (ticksElapsed <= 5) {
         double centerX = this.getX();
         double centerY = this.getY() + (double)(this.getBbHeight() / 2.0F);
         double centerZ = this.getZ();
         float intensity = (float)(6 - ticksElapsed) / 5.0F;
         int particleCount = (int)(15.0F * intensity);

         for (int i = 0; i < particleCount; i++) {
            double angle = (Math.PI * 2) * (double)i / (double)particleCount;
            double distance = 0.5 + (double)ticksElapsed * 0.8;
            double offsetX = Math.cos(angle) * distance;
            double offsetZ = Math.sin(angle) * distance;
            double offsetY = this.random.nextGaussian() * 0.3 * (double)intensity;
            ((ServerLevel)this.level())
               .sendParticles(
                  (SimpleParticleType)TravelopticsParticles.PURPLE_STAR_INWARD_PARTICLE.get(),
                  centerX + offsetX,
                  centerY + offsetY,
                  centerZ + offsetZ,
                  1,
                  0.0,
                  0.0,
                  0.0,
                  0.0
               );
         }

         int spikeCount = (int)(8.0F * intensity);

         for (int i = 0; i < spikeCount; i++) {
            double angle = (Math.PI * 2) * (double)i / (double)spikeCount;
            double distance = 0.3 + (double)ticksElapsed * 0.6;
            double offsetX = Math.cos(angle) * distance;
            double offsetZ = Math.sin(angle) * distance;
            double offsetY = this.random.nextGaussian() * 0.2 * (double)intensity;
            ((ServerLevel)this.level())
               .sendParticles(
                  (SimpleParticleType)TravelopticsParticles.ABYSS_SPIKE_PARTICLE.get(),
                  centerX + offsetX,
                  centerY + offsetY,
                  centerZ + offsetZ,
                  1,
                  0.0,
                  0.0,
                  0.0,
                  0.0
               );
         }
      }
   }

   protected LookControl createLookControl() {
      return new LookControl(this) {
         protected boolean resetXRotOnTick() {
            return !NightwardenBossEntity.this.isCasting();
         }
      };
   }

   protected MoveControl createMoveControl() {
      return new MoveControl(this) {
         protected float rotlerp(float pSourceAngle, float pTargetAngle, float pMaximumChange) {
            double d0 = this.wantedX - this.mob.getX();
            double d1 = this.wantedZ - this.mob.getZ();
            return d0 * d0 + d1 * d1 < 0.5 ? pSourceAngle : super.rotlerp(pSourceAngle, pTargetAngle, pMaximumChange * 0.25F);
         }
      };
   }

   protected PathNavigation createNavigation(Level pLevel) {
      return new NotIdioticNavigation(this, pLevel);
   }

   private void handlePhaseOneToTwoTransition() {
      if (this.isPhase(NightwardenBossEntity.Phase.TRANSITION_1)) {
         this.phaseOneToTwoKeyframedMovement();
         this.phaseOneToTwoKeyframes();
      }
   }

   private void phaseOneToTwoKeyframedMovement() {
      int elapsed = 257 - this.transitionTime;
      float forwardForce;
      if (elapsed < 165) {
         forwardForce = 0.03F;
      } else if (elapsed < 193) {
         float t = ((float)elapsed - 165.0F) / 28.0F;
         forwardForce = 0.018F * (1.0F - t);
      } else {
         forwardForce = 0.0F;
      }

      float yawRad = this.getYRot() * (float) (Math.PI / 180.0);
      double forceX = (double)(-Mth.sin(yawRad) * forwardForce);
      double forceZ = (double)(Mth.cos(yawRad) * forwardForce);
      this.setDeltaMovement(this.getDeltaMovement().add(forceX, 0.0, forceZ));
   }

   private void phaseOneToTwoKeyframes() {
      int elapsed = 257 - this.transitionTime;
      if (elapsed == 5
         || elapsed == 30
         || elapsed == 55
         || elapsed == 80
         || elapsed == 105
         || elapsed == 130
         || elapsed == 155
         || elapsed == 167
         || elapsed == 179
         || elapsed == 193) {
         this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_WALK.get(), 3.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 32.0F, 0.005F, 2, 1, 1, false);
      }

      if (elapsed == 95) {
         this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SCYTHE_SPIN.get(), 1.0F, 1.0F);
      }

      if (elapsed >= 220 && elapsed <= 240) {
         this.spawnInwardChargingTrailSphere(2, 1.5, 8.0, TOGeneralUtils.hexToVector3f(6619356));
      }

      if (elapsed == 240) {
         this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_BIG_SLAM.get(), 2.0F, 1.0F);
         TravelopticsMessages.sendExplosionBurstToRange(this.level(), this.position(), 64.0, 8.5F, 10, 6619356);
         if (!this.level().isClientSide()) {
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 32.0F, 0.03F, 8, 0, 2, false);
            float offset = 1.2F;
            float yawRad = this.getYRot() * (float) (Math.PI / 180.0);
            double offsetX = (double)(-Mth.sin(yawRad) * offset);
            double offsetZ = (double)(Mth.cos(yawRad) * offset);
            MagicManager.spawnParticles(
               this.level(),
               new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), 16.0F),
               this.getX() + offsetX,
               this.getY() + 0.165F,
               this.getZ() + offsetZ,
               1,
               0.0,
               0.0,
               0.0,
               0.0,
               true
            );
         }

         this.applyKnockbackToNearbyEntities(8.0);
      }
   }

   private void applyKnockbackToNearbyEntities(double radius) {
      for (LivingEntity entity : TOEntityUtils.getEntitiesInRange(this, LivingEntity.class, radius)) {
         double dx = entity.getX() - this.getX();
         double dz = entity.getZ() - this.getZ();
         double distance = Math.sqrt(dx * dx + dz * dz);
         if (distance > 0.0) {
            double knockbackStrength = 2.5;
            entity.setDeltaMovement(entity.getDeltaMovement().add(dx / distance * knockbackStrength, 0.4, dz / distance * knockbackStrength));
            entity.hurtMarked = true;
         }
      }
   }

   private void handleSupernovaSequence() {
      if (this.isPhase(NightwardenBossEntity.Phase.TRANSITION_2)) {
         int elapsed = 410 - this.transitionTime;
         if (elapsed == 105) {
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0F, 0.03F, 15, 0, 20, false);
            this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_DEFEATED_DEATH_STARE.get(), 1.5F, 0.9F);
            TravelopticsMessages.sendLetterboxToRange(this, 20, 250, 20, 0.12F, 64.0);
         }

         if (elapsed == 135) {
            this.playSound((SoundEvent)TravelopticsSounds.NOCTURNAL_UPLIFT.get(), 2.5F, 1.0F);
            TravelopticsMessages.sendGradientCinematicToRange(this, this.position(), 64.0F, 1.0F, 25, 230, 15);
         }

         if (elapsed >= 135 && elapsed <= 385) {
            double baseHoverOffset = 4.0;
            BlockPos groundPos = this.blockPosition().below();

            while (this.level().isEmptyBlock(groundPos) && groundPos.getY() > this.level().getMinBuildHeight()) {
               groundPos = groundPos.below();
            }

            double groundHeight = (double)(groundPos.getY() + 1);
            double baseHoverHeight = groundHeight + baseHoverOffset;
            double hoverY = baseHoverHeight;
            double amplitude = 0.12;
            double speed = 0.2;
            if (elapsed >= 175 && elapsed <= 337) {
               hoverY = baseHoverHeight + amplitude * Math.sin((double)(elapsed - 175) * speed);
            }

            if (elapsed == 355) {
               hoverY += 0.35;
            }

            double currentY = this.getY();
            double deltaY = hoverY - currentY;
            if (Math.abs(deltaY) > 0.05) {
               Vec3 motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x, deltaY * 0.2, motion.z);
            }

            this.fallDistance = 0.0F;
            this.setOnGround(false);
         }

         if (elapsed == 235 && !this.level().isClientSide()) {
            DyingStarEntity dyingStar = new DyingStarEntity(this.level());
            dyingStar.moveTo(this.getX(), this.getY() + 8.0, this.getZ(), this.getYRot(), 0.0F);
            dyingStar.setOwner(this);
            dyingStar.setRadius(38.0F);
            dyingStar.setDamage(50000.0F);
            dyingStar.setBlackholeDuration(640);
            dyingStar.setBlackholeRadius(38.0F);
            float attackDamage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
            int blackholeDamage = Math.round(attackDamage / 3.0F);
            dyingStar.setBlackholeDamage((float)blackholeDamage);
            dyingStar.setOwnerVoidDamagePercent(0.1F);
            this.level().addFreshEntity(dyingStar);
         }

         NightwardenPhaseThreeSwapAnimatedParticle.handlePhaseTwoToThreeAnimatedParticles(this, elapsed);
      }
   }

   private void spawnInwardChargingTrailSphere(int particleCount, double innerRadius, double outerRadius, Vector3f color) {
      if (!this.level().isClientSide) {
         float r = color.x;
         float g = color.y;
         float b = color.z;
         Vec3 center = this.position().add(0.0, (double)this.getBbHeight() * 0.5, 0.0);

         for (int i = 0; i < particleCount; i++) {
            double theta = this.random.nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * this.random.nextDouble() - 1.0);
            double sinPhi = Math.sin(phi);
            double spawnX = center.x + outerRadius * sinPhi * Math.cos(theta);
            double spawnY = center.y + outerRadius * sinPhi * Math.sin(theta);
            double spawnZ = center.z + outerRadius * Math.cos(phi);
            double destX = center.x + innerRadius * sinPhi * Math.cos(theta);
            double destY = center.y + innerRadius * sinPhi * Math.sin(theta);
            double destZ = center.z + innerRadius * Math.cos(phi);
            MagicManager.spawnParticles(
               this.level(), new ChargingTrailParticleOptions(r, g, b, 6, true, false, 1.8F), spawnX, spawnY, spawnZ, 0, destX, destY, destZ, 1.0, false
            );
         }
      }
   }

   public void playAnimation(String animationId) {
      try {
         NightwardenAttackGoal.AttackType attackType = NightwardenAttackGoal.AttackType.valueOf(animationId);
         this.animationToPlay = RawAnimation.begin().thenPlay(attackType.data.animationId);
         this.lastAnimationId = attackType.data.animationId;
      } catch (Exception var3) {
         System.err.println("NightwardenBoss failed to play animation: " + animationId);
      }
   }

   private PlayState meleePredicate(AnimationState<NightwardenBossEntity> animationEvent) {
      AnimationController<NightwardenBossEntity> controller = animationEvent.getController();
      if (this.animationToPlay != null) {
         controller.forceAnimationReset();
         controller.setAnimation(this.animationToPlay);
         this.animationToPlay = null;
      }

      return PlayState.CONTINUE;
   }

   private PlayState extraIdlePredicate(AnimationState<NightwardenBossEntity> event) {
      event.getController().setAnimation(RawAnimation.begin().thenLoop("nightwarden_extra_idles"));
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.meleeController});
      controllerRegistrar.add(
         new AnimationController[]{
            new AnimationController(this, "nightwarden_transition", 0, state -> PlayState.STOP)
               .triggerableAnim("phase_1_to_2", this.phase_transition_1_animation)
               .triggerableAnim("phase_2_to_3", this.phase_transition_2_animation)
         }
      );
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "extra_idle_controller", 10, this::extraIdlePredicate)});
      super.registerControllers(controllerRegistrar);
   }

   public boolean shouldAlwaysAnimateHead() {
      return !this.isPhaseTransitioning() && (this.lastAnimationId == null || !NO_HEAD_ANIMATION_IDS.contains(this.lastAnimationId));
   }

   public boolean isAnimating() {
      return this.isPhaseTransitioning() || this.meleeController.getAnimationState() == State.RUNNING || super.isAnimating();
   }

   public boolean shouldAlwaysAnimateLegs() {
      return !this.isPhaseTransitioning() && this.meleeController.getAnimationState() != State.RUNNING;
   }

   public static enum Phase {
      FIRST(0),
      TRANSITION_1(1),
      SECOND(2),
      TRANSITION_2(3),
      THIRD(4),
      DEATH(5);

      final int value;

      private Phase(int value) {
         this.value = value;
      }
   }
}
