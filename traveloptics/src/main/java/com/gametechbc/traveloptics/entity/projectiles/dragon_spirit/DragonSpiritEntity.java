package com.gametechbc.traveloptics.entity.projectiles.dragon_spirit;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.entity.projectiles.StellarTrailAoeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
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

public class DragonSpiritEntity extends Entity implements GeoEntity, TraceableEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Boolean> MAGIC_DAMAGE_MODE = SynchedEntityData.defineId(DragonSpiritEntity.class, EntityDataSerializers.BOOLEAN);
   private float damage = 10.0F;
   private float hpBasedDamagePercent = 0.0F;
   private int age;
   private Vec3 direction = Vec3.ZERO;
   private float speed = 0.3F;
   @Nullable
   private UUID ownerUUID;
   @Nullable
   private Entity cachedOwner;
   private final RawAnimation ANIMATION_LOOP = RawAnimation.begin().thenLoop("dragon_spirit_projectile_move_3");
   private final AnimationController<DragonSpiritEntity> controller = new AnimationController(this, "dragon_controller", 0, this::animationPredicate);

   public DragonSpiritEntity(EntityType<DragonSpiritEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
      this.noCulling = true;
   }

   public DragonSpiritEntity(Level pLevel, LivingEntity pShooter) {
      this(TravelopticsEntities.DRAGON_SPIRIT_ENTITY.get(), pLevel);
      this.setOwner(pShooter);
      this.noCulling = true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(MAGIC_DAMAGE_MODE, false);
   }

   public void shoot(Vec3 direction) {
      this.direction = direction.normalize();
      this.setDeltaMovement(this.direction.scale((double)this.speed));
      double horizontalDistance = direction.horizontalDistance();
      this.setYRot((float)(Mth.atan2(direction.x, direction.z) * (180.0 / Math.PI)));
      this.setXRot((float)(Mth.atan2(direction.y, horizontalDistance) * (180.0 / Math.PI)));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
   }

   public void shootFromRotation(Entity shooter, float pitch, float yaw, float roll, float velocity, float inaccuracy) {
      float f = -Mth.sin(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
      float f1 = -Mth.sin((pitch + roll) * (float) (Math.PI / 180.0));
      float f2 = Mth.cos(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
      Vec3 shootDirection = new Vec3((double)f, (double)f1, (double)f2);
      if (inaccuracy > 0.0F) {
         shootDirection = shootDirection.add(
            this.random.triangle(0.0, 0.0172275 * (double)inaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)inaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)inaccuracy)
         );
      }

      this.shoot(shootDirection.scale((double)velocity));
      Vec3 shooterMotion = shooter.getDeltaMovement();
      this.setDeltaMovement(this.getDeltaMovement().add(shooterMotion.x, shooter.onGround() ? 0.0 : shooterMotion.y, shooterMotion.z));
   }

   public void tick() {
      super.tick();
      this.age++;
      if (this.age == 1) {
         this.playSound((SoundEvent)TravelopticsSounds.DRAGON_SPIRIT_AMBIENT.get(), 5.0F, 1.0F);
      }

      if (this.age == 100 || this.age == 300) {
         float pitch = 0.9F + this.random.nextFloat() * 0.3F;
         this.playSound((SoundEvent)TravelopticsSounds.DRAGON_SPIRIT_SPAWN.get(), 3.0F, pitch);
      }

      if (!this.level().isClientSide && this.age % 30 == 0) {
         CameraShakeManager.addCameraShake(new CameraShakeData(this.level(), 30, this.position(), 26.0F));
      }

      if (this.age >= 400) {
         float pitch = 0.9F + this.random.nextFloat() * 0.3F;
         this.playSound((SoundEvent)TravelopticsSounds.DRAGON_SPIRIT_AMBIENT.get(), 3.0F, pitch);
         if (!this.level().isClientSide) {
            this.spawnOutroParticleBurst();
         }

         this.discard();
      } else {
         this.customMovement();
         if (!this.level().isClientSide && this.tickCount % 2 == 0) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox())) {
               if (entity instanceof LivingEntity) {
                  LivingEntity target = (LivingEntity)entity;
                  if (target != this.getOwner()) {
                     float baseDamage = this.damage;
                     float bonusDamage = target.getMaxHealth() * this.getHpBasedDamagePercent();
                     float totalDamage = baseDamage + bonusDamage;
                     DamageSource source = (DamageSource)(this.isMagicDamageMode()
                        ? (this.getOwner() != null ? this.damageSources().indirectMagic(this, this.getOwner()) : this.damageSources().magic())
                        : ((AbstractSpell)TravelopticsSpells.SHEAR_OF_THE_STARS_SPELL.get()).getDamageSource(this, this.getOwner()));
                     target.invulnerableTime = 0;
                     DamageSources.ignoreNextKnockback(target);
                     DamageSources.applyDamage(target, totalDamage, source);
                  }
               }
            }
         }

         if (this.level().isClientSide) {
            AABB box = this.getBoundingBox();
            int particleCount = 38;

            for (int i = 0; i < particleCount; i++) {
               double x = box.minX + this.random.nextDouble() * (box.maxX - box.minX);
               double y = box.minY + this.random.nextDouble() * (box.maxY - box.minY);
               double z = box.minZ + this.random.nextDouble() * (box.maxZ - box.minZ);
               Vec3 motion = this.getDeltaMovement().scale(-0.01);
               if (this.random.nextFloat() < 0.5F) {
                  this.level()
                     .addAlwaysVisibleParticle(
                        TravelopticsParticleHelper.DRAGON_SPIRIT_LIGHT_PURPLE_GLOWING_ENCHANT, true, x, y, z, motion.x, motion.y, motion.z
                     );
               } else {
                  this.level().addAlwaysVisibleParticle(TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, true, x, y, z, motion.x, motion.y, motion.z);
               }
            }
         }

         if (!this.level().isClientSide && this.shouldSpawnStellarTrail() && this.tickCount % 8 == 0) {
            AABB box = this.getBoundingBox();
            double randomX = box.minX + this.random.nextDouble() * (box.maxX - box.minX);
            double randomY = box.minY + this.random.nextDouble() * (box.maxY - box.minY);
            double randomZ = box.minZ + this.random.nextDouble() * (box.maxZ - box.minZ);
            StellarTrailAoeEntity stellarTrail = new StellarTrailAoeEntity(this.level());
            stellarTrail.setPos(randomX, randomY, randomZ);
            stellarTrail.setOwner(this.getOwner());
            float trailDamage = (float)Math.round(this.getDamage() / 2.0F);
            stellarTrail.setDamage(trailDamage);
            stellarTrail.setRadius(10.0F);
            stellarTrail.setDuration(200);
            this.level().addFreshEntity(stellarTrail);
         }
      }
   }

   private void spawnOutroParticleBurst() {
      AABB boundingBox = this.getBoundingBox();

      for (int i = 0; i < 200; i++) {
         double randomX = boundingBox.minX + this.random.nextDouble() * (boundingBox.maxX - boundingBox.minX);
         double randomY = boundingBox.minY + this.random.nextDouble() * (boundingBox.maxY - boundingBox.minY);
         double randomZ = boundingBox.minZ + this.random.nextDouble() * (boundingBox.maxZ - boundingBox.minZ);
         double velX = this.random.nextDouble() - 0.5;
         double velY = this.random.nextDouble() - 0.5;
         double velZ = this.random.nextDouble() - 0.5;
         MagicManager.spawnParticles(
            this.level(), TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, randomX, randomY, randomZ, 1, velX, velY, velZ, 0.03, false
         );
      }
   }

   private void customMovement() {
      Vec3 motion = this.getDeltaMovement();
      this.setPos(this.position().add(motion));
      this.updateRotation();
      if (!this.isNoGravity()) {
         this.setDeltaMovement(motion.x, motion.y - 0.05F, motion.z);
      }
   }

   private void updateRotation() {
      Vec3 motion = this.getDeltaMovement();
      if (motion.lengthSqr() > 0.0) {
         double horizontalDistance = motion.horizontalDistance();
         this.setXRot(lerpRotation(this.xRotO, (float)(Mth.atan2(motion.y, horizontalDistance) * (180.0 / Math.PI))));
         this.setYRot(lerpRotation(this.yRotO, (float)(Mth.atan2(motion.x, motion.z) * (180.0 / Math.PI))));
      }
   }

   private static float lerpRotation(float current, float target) {
      while (target - current < -180.0F) {
         current -= 360.0F;
      }

      while (target - current >= 180.0F) {
         current += 360.0F;
      }

      return Mth.lerp(0.2F, current, target);
   }

   public void setOwner(@Nullable Entity owner) {
      if (owner != null) {
         this.ownerUUID = owner.getUUID();
         this.cachedOwner = owner;
      }
   }

   @Nullable
   public Entity getOwner() {
      if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
         return this.cachedOwner;
      } else if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
         this.cachedOwner = serverLevel.getEntity(this.ownerUUID);
         return this.cachedOwner;
      } else {
         return null;
      }
   }

   public boolean isMagicDamageMode() {
      return (Boolean)this.entityData.get(MAGIC_DAMAGE_MODE);
   }

   public void setMagicDamageMode(boolean value) {
      this.entityData.set(MAGIC_DAMAGE_MODE, value);
   }

   public void setHpBasedDamagePercent(float percent) {
      this.hpBasedDamagePercent = percent;
   }

   public float getHpBasedDamagePercent() {
      return this.hpBasedDamagePercent;
   }

   public void setDamage(float damage) {
      this.damage = damage;
   }

   public float getDamage() {
      return this.damage;
   }

   public float getSpeed() {
      return 0.9F;
   }

   public boolean shouldSpawnStellarTrail() {
      if (!(this.getOwner() instanceof NightwardenBossEntity nightwarden)) {
         return false;
      } else {
         int difficulty = nightwarden.getDifficulty();
         return difficulty == 1 || difficulty == 2;
      }
   }

   public Optional<SoundEvent> getImpactSound() {
      return Optional.empty();
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean isPickable() {
      return false;
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean hurt(DamageSource pSource, float pAmount) {
      return false;
   }

   public void setSecondsOnFire(int pSeconds) {
   }

   public boolean isOnFire() {
      return false;
   }

   protected void checkInsideBlocks() {
   }

   public void onInsideBubbleColumn(boolean pDownwards) {
   }

   public boolean updateFluidHeightAndDoFluidPushing(TagKey<Fluid> pFluidTag, double pMotionScale) {
      return false;
   }

   protected void handleNetherPortal() {
   }

   public void push(Entity pEntity) {
   }

   public void push(double pX, double pY, double pZ) {
   }

   public void move(MoverType pType, Vec3 pPos) {
   }

   public void trailParticles() {
   }

   public void onAntiMagic(MagicData playerMagicData) {
   }

   public void impactParticles(double x, double y, double z) {
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("HpBonusPercent", this.hpBasedDamagePercent);
      tag.putInt("Age", this.age);
      tag.putBoolean("MagicDamageMode", this.isMagicDamageMode());
      tag.putFloat("Damage", this.damage);
      tag.putFloat("Speed", this.speed);
      if (this.ownerUUID != null) {
         tag.putUUID("Owner", this.ownerUUID);
      }

      tag.putDouble("DirectionX", this.direction.x);
      tag.putDouble("DirectionY", this.direction.y);
      tag.putDouble("DirectionZ", this.direction.z);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.hpBasedDamagePercent = tag.getFloat("HpBonusPercent");
      this.age = tag.getInt("Age");
      if (tag.contains("MagicDamageMode")) {
         this.setMagicDamageMode(tag.getBoolean("MagicDamageMode"));
      }

      this.damage = tag.getFloat("Damage");
      this.speed = tag.getFloat("Speed");
      if (tag.hasUUID("Owner")) {
         this.ownerUUID = tag.getUUID("Owner");
         this.cachedOwner = null;
      }

      this.direction = new Vec3(tag.getDouble("DirectionX"), tag.getDouble("DirectionY"), tag.getDouble("DirectionZ"));
   }

   private PlayState animationPredicate(AnimationState<DragonSpiritEntity> event) {
      AnimationController<DragonSpiritEntity> controller = event.getController();
      controller.setAnimation(this.ANIMATION_LOOP);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
