package com.gametechbc.traveloptics.entity.mobs.confluct;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.entity.mobs.IAnimatedAttacker;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.NotIdioticNavigation;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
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
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.AnimationController.State;
import software.bernie.geckolib.animation.PlayState;

public class ConfluctAcidEntity extends AbstractSpellCastingMob implements Enemy, IAnimatedAttacker {
   private boolean collectedLoot = false;
   private final List<ItemStack> deathItems = new ArrayList<>();
   private static final EntityDataAccessor<Integer> DIFFICULTY = SynchedEntityData.defineId(ConfluctAcidEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_ELEMENT = SynchedEntityData.defineId(ConfluctAcidEntity.class, EntityDataSerializers.INT);
   private static final ResourceLocation DIFFICULTY_HEALTH_UUID = ResourceLocation.fromNamespaceAndPath("traveloptics", "difficulty_modifier");
   private static final ResourceLocation DIFFICULTY_DAMAGE_UUID = ResourceLocation.fromNamespaceAndPath("traveloptics", "difficulty_modifier");
   private static final ResourceLocation DIFFICULTY_SPELL_POWER_UUID = ResourceLocation.fromNamespaceAndPath("traveloptics", "difficulty_modifier");
   private boolean lockRotation = false;
   private int rotationLockTimer = 0;
   public boolean isMeleeing;
   private static final int DRIP_BONE_COUNT = 11;
   private static final int DRIP_INTERVAL_MIN = 3;
   private static final int DRIP_INTERVAL_MAX = 6;
   public String pendingDripBone = null;
   ConfluctAcidAttackGoal combatGoalInstance;
   private RawAnimation animationToPlay = null;
   private String lastAnimationId = null;
   private int currentAnimationLength = 0;
   private final AnimationController<ConfluctAcidEntity> mainController = new AnimationController(this, "conflucid_controller", 5, this::animPredicate);

   public ConfluctAcidEntity(EntityType<ConfluctAcidEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.xpReward = 15;
      this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue((double)1.0F);
      this.noCulling = true;
      this.lookControl = this.createLookControl();
      this.moveControl = this.createMoveControl();
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DIFFICULTY, 1);
      builder.define(DATA_ELEMENT, 0);
   }

   public int getDifficulty() {
      return (Integer)this.entityData.get(DIFFICULTY);
   }

   public void setDifficulty(int difficulty) {
      this.entityData.set(DIFFICULTY, Math.max(1, difficulty));
   }

   public ConfluctAcidEntity.ConfluctElement getElement() {
      return switch (this.entityData.get(DATA_ELEMENT)) {
         case 1 -> ConfluctAcidEntity.ConfluctElement.FIRE;
         case 2 -> ConfluctAcidEntity.ConfluctElement.AQUA;
         default -> ConfluctAcidEntity.ConfluctElement.NATURE;
      };
   }

   public void setElement(ConfluctAcidEntity.ConfluctElement element) {
      this.entityData.set(DATA_ELEMENT, element.ordinal());
   }

   public void setElement(int element) {
      ConfluctAcidEntity.ConfluctElement[] values = ConfluctAcidEntity.ConfluctElement.values();
      this.entityData.set(DATA_ELEMENT, element >= 0 && element < values.length ? element : 0);
   }

   public int getElementColorHex() {
      return switch (this.getElement()) {
         case FIRE -> 16746269;
         case AQUA -> 7787510;
         case NATURE -> 7591680;
      };
   }

   public Vector3f getElementColorVector3f() {
      return TOGeneralUtils.hexToVector3f(this.getElementColorHex());
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.MAX_HEALTH, 120.0)
         .add(Attributes.ATTACK_DAMAGE, 100.0)
         .add(Attributes.FOLLOW_RANGE, 40.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.ARMOR, 10.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.1)
         .add(AttributeRegistry.SPELL_POWER, 1.0)
         .add(AttributeRegistry.SPELL_RESIST, 0.5)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
      this.applyDifficultyModifiers();
      return data;
   }

   protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
      return this.getBbHeight() * 0.6F;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.combatGoalInstance = (ConfluctAcidAttackGoal)new ConfluctAcidAttackGoal(this, 1.0, 20, 35, 32.0F)
         .setComboChance(0.3F)
         .setMeleeBias(1.0F, 1.0F)
         .setMeleeAttackInverval(20, 35)
         .setAllowFleeing(false)
         .setSpells(List.of(), List.of(), List.of(), List.of());
      this.goalSelector.addGoal(3, this.combatGoalInstance);
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
   }

   public void tick() {
      super.tick();
      this.passiveTick();
   }

   private void passiveTick() {
      if (this.currentAnimationLength > 0) {
         this.currentAnimationLength--;
      }

      if (this.rotationLockTimer > 0) {
         this.rotationLockTimer--;
         if (this.rotationLockTimer == 0) {
            this.lockRotation = false;
         }
      }

      if (this.level().isClientSide) {
         this.tickDripParticles();
      }
   }

   private void tickDripParticles() {
      int interval = 3 + this.getRandom().nextInt(4);
      if (this.tickCount % interval == 0) {
         int boneIndex = 1 + this.getRandom().nextInt(11);
         this.pendingDripBone = "dripBone" + boneIndex;
      }
   }

   private void applyDifficultyModifiers() {
      int diff = this.getDifficulty();
      if (diff > 1) {
         double multiplier = (double)(diff - 1) * 0.5;
         AttributeInstance healthAttribute = this.getAttribute(Attributes.MAX_HEALTH);
         if (healthAttribute != null && healthAttribute.getModifier(DIFFICULTY_HEALTH_UUID) == null) {
            healthAttribute.addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "confluct_difficulty_health"), multiplier, Operation.ADD_MULTIPLIED_BASE));
            this.setHealth(this.getMaxHealth());
         }

         AttributeInstance damageAttribute = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (damageAttribute != null && damageAttribute.getModifier(DIFFICULTY_DAMAGE_UUID) == null) {
            damageAttribute.addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "confluct_difficulty_damage"), multiplier, Operation.ADD_MULTIPLIED_BASE));
         }

         AttributeInstance spellPowerAttribute = this.getAttribute(AttributeRegistry.SPELL_POWER);
         if (spellPowerAttribute != null && spellPowerAttribute.getModifier(DIFFICULTY_SPELL_POWER_UUID) == null) {
            spellPowerAttribute.addPermanentModifier(
               new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "confluct_difficulty_spell_power"), multiplier, Operation.ADD_MULTIPLIED_BASE)
            );
         }
      }
   }

   protected void tickDeath() {
      this.deathTime++;
      if (this.deathTime == 10 && !this.level().isClientSide && !this.collectedLoot) {
         this.populateDeathLootForConfluct();
      }

      if (this.deathTime == 20 && !this.level().isClientSide) {
         for (ItemStack stack : this.deathItems) {
            ItemEntity item = this.spawnAtLocation(stack, 0.0F);
            if (item != null) {
               item.setGlowingTag(true);
               item.setExtendedLifetime();
            }
         }

         this.remove(RemovalReason.KILLED);
      }
   }

   private void populateDeathLootForConfluct() {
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
         int diff = this.getDifficulty();
         if (diff >= 2) {
            double multiplier = 1.0 + (double)(diff - 1) * 0.5;

            for (ItemStack stack : this.deathItems) {
               int scaled = (int)Math.ceil((double)stack.getCount() * multiplier);
               stack.setCount(Math.min(scaled, stack.getMaxStackSize()));
            }
         }

         this.collectedLoot = true;
      }
   }

   protected void dropFromLootTable(DamageSource damageSource, boolean attackedRecently) {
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

   public void setLockRotation(boolean locked) {
      this.lockRotation = locked;
   }

   public boolean isRotationLocked() {
      return this.lockRotation;
   }

   public void setTimedRotationLock(int durationTicks) {
      this.lockRotation = true;
      this.rotationLockTimer = durationTicks;
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      return TravelopticsTags.EFFECTIVE_FOR_ELITE_ENEMIES_LOOKUP.contains(effectInstance.getEffect()) && super.canBeAffected(effectInstance);
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean isPushable() {
      return true;
   }

   public boolean isInvulnerableTo(DamageSource source) {
      if (source.isCreativePlayer()) {
         return false;
      } else {
         return !source.is(DamageTypes.IN_FIRE)
               && !source.is(DamageTypes.ON_FIRE)
               && !source.is(DamageTypes.LAVA)
               && !source.is(DamageTypes.CACTUS)
               && !source.is(DamageTypes.EXPLOSION)
               && !source.is(DamageTypes.FALL)
               && !source.is(DamageTypes.FLY_INTO_WALL)
               && !source.is(DamageTypes.DROWN)
               && !source.is(ACDamageTypes.ACID)
               && !source.is(ACDamageTypes.RADIATION)
            ? super.isInvulnerableTo(source)
            : true;
      }
   }

   protected LookControl createLookControl() {
      return new LookControl(this) {
         protected boolean resetXRotOnTick() {
            return !ConfluctAcidEntity.this.isCasting();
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

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putBoolean("LockRotation", this.lockRotation);
      pCompound.putInt("RotationLockTimer", this.rotationLockTimer);
      pCompound.putInt("Difficulty", this.getDifficulty());
      pCompound.putInt("Element", (Integer)this.entityData.get(DATA_ELEMENT));
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      if (pCompound.contains("LockRotation")) {
         this.lockRotation = pCompound.getBoolean("LockRotation");
      }

      if (pCompound.contains("RotationLockTimer")) {
         this.rotationLockTimer = pCompound.getInt("RotationLockTimer");
      }

      if (pCompound.contains("Difficulty")) {
         this.setDifficulty(pCompound.getInt("Difficulty"));
         this.applyDifficultyModifiers();
      }

      if (pCompound.contains("Element")) {
         this.entityData.set(DATA_ELEMENT, pCompound.getInt("Element"));
      }
   }

   public void playAnimation(String animationId) {
      try {
         ConfluctAcidAttackGoal.AttackType attackType = ConfluctAcidAttackGoal.AttackType.valueOf(animationId);
         this.animationToPlay = RawAnimation.begin().thenPlay(attackType.data.animationId);
         this.lastAnimationId = attackType.data.animationId;
         this.currentAnimationLength = attackType.data.lengthInTicks;
      } catch (Exception var3) {
         TravelopticsMod.LOGGER.error("Entity {} failed to play animation: {}", this, animationId);
      }
   }

   public void playAnimForConflucid(String animationId, int duration) {
      this.animationToPlay = RawAnimation.begin().thenPlay(animationId);
      this.lastAnimationId = animationId;
      this.currentAnimationLength = duration;
   }

   private PlayState animPredicate(AnimationState<ConfluctAcidEntity> event) {
      AnimationController<ConfluctAcidEntity> controller = event.getController();
      if (this.currentAnimationLength > 0) {
         controller.forceAnimationReset();
         controller.setAnimation(this.animationToPlay);
         this.animationToPlay = null;
         return PlayState.CONTINUE;
      } else {
         this.lastAnimationId = "idle";
         controller.setAnimation(RawAnimation.begin().thenLoop("idle"));
         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.mainController});
      super.registerControllers(controllerRegistrar);
   }

   public boolean isAnimating() {
      return this.mainController.getAnimationState() == State.RUNNING || super.isAnimating();
   }

   public boolean shouldAlwaysAnimateHead() {
      return this.lastAnimationId == null ? true : this.lastAnimationId.equals("idle");
   }

   public static enum ConfluctElement {
      NATURE,
      FIRE,
      AQUA;
   }
}
