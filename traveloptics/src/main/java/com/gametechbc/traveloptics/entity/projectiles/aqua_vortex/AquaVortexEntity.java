package com.gametechbc.traveloptics.entity.projectiles.aqua_vortex;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.Bolt_strike_Entity;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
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

public class AquaVortexEntity extends AoeEntity implements GeoEntity, AntiMagicSusceptible {
   private int tickCounter;
   private float boltStrikeDamage = 5.0F;
   private final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenPlay("animation.vortex.idle");
   private final AnimationController controller = new AnimationController(this, "aqua_vortex_controller", 0, this::animationPredicate);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public AquaVortexEntity(EntityType<AquaVortexEntity> entityType, Level level) {
      super(entityType, level);
      this.tickCounter = 0;
      this.reapplicationDelay = 30;
      this.setCircular();
   }

   public AquaVortexEntity(Level level) {
      this(TravelopticsEntities.AQUA_VORTEX_ENTITY.get(), level);
   }

   public EntityDimensions getDimensions(Pose pPose) {
      return EntityDimensions.scalable(this.getRadius() * 2.0F, this.getRadius() * 1.2F);
   }

   public float getBoltStrikeDamage() {
      return this.boltStrikeDamage;
   }

   public void setBoltStrikeDamage(float boltStrikeDamage) {
      this.boltStrikeDamage = boltStrikeDamage;
   }

   public void tick() {
      super.tick();
      this.tickCounter++;
      if (this.tickCount == 2) {
         this.createScreenShake();
         this.playSound((SoundEvent)TravelopticsSounds.AQUA_VORTEX_ACTIVE.get(), 2.0F, 1.0F);
      }

      if (this.tickCount == 396) {
         this.playSound((SoundEvent)TravelopticsSounds.AQUA_VORTEX_END.get(), 2.0F, 1.0F);
      }

      if (this.tickCount == 398) {
         LightningBolt lightningBolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(this.level());

         assert lightningBolt != null;

         lightningBolt.setVisualOnly(true);
         lightningBolt.setDamage(0.0F);
         lightningBolt.setPos(this.position());
         this.level().addFreshEntity(lightningBolt);
      }

      if (!this.level().isClientSide && this.tickCount >= 400) {
         this.discard();
      }

      if (this.level().isClientSide) {
         AquaVortexPullParticleEffect pullParticleEffect = new AquaVortexPullParticleEffect(this);
         pullParticleEffect.spawnPullParticles();
         AquaVortexSwirlParticleEffect swirlParticleEffect = new AquaVortexSwirlParticleEffect(this);
         swirlParticleEffect.setBaseRadius((double)this.getRadius());
         swirlParticleEffect.setParticleCount((int)(this.getRadius() * 2.0F));
         swirlParticleEffect.spawnSwirlParticles();
      }

      if (!this.level().isClientSide) {
         if (this.tickCounter % 30 == 0) {
            this.spawnBoltstrike();
         }

         if (this.tickCounter % 20 == 0) {
            this.extinguishEntitiesOnFire();
         }

         this.pullEntitiesTowardsCenter();
      }
   }

   private void extinguishEntitiesOnFire() {
      double radius = (double)this.getRadius();
      AABB region = new AABB(
         this.getX() - radius,
         this.getY() - radius,
         this.getZ() - radius,
         this.getX() + radius,
         this.getY() + radius,
         this.getZ() + radius
      );

      for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, region)) {
         if (entity.isOnFire()) {
            entity.igniteForSeconds(0);
            entity.clearFire();
         }
      }
   }

   private void pullEntitiesTowardsCenter() {
      double radius = (double)this.getRadius();
      AABB region = new AABB(
         this.getX() - radius,
         this.getY() - radius,
         this.getZ() - radius,
         this.getX() + radius,
         this.getY() + radius,
         this.getZ() + radius
      );

      for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, region)) {
         if (entity != this.getOwner()) {
            Vec3 entityPosition = entity.position();
            Vec3 vortexCenter = new Vec3(this.getX(), this.getY(), this.getZ());
            Vec3 directionToCenter = vortexCenter.subtract(entityPosition).normalize();
            Vec3 spinDirection = new Vec3(Math.cos((double)entity.getYRot()), 0.0, Math.sin((double)entity.getYRot()));
            Vec3 pullAndSpinMovement = directionToCenter.multiply(0.05, 0.05, 0.05).add(spinDirection.multiply(0.05, 0.0, 0.05));
            entity.setDeltaMovement(entity.getDeltaMovement().add(pullAndSpinMovement));
            double distanceToCenter = entityPosition.distanceTo(vortexCenter);
            if (distanceToCenter < 2.0) {
               this.liftAndThrowEntity(entity);
            }
         }
      }
   }

   private void liftAndThrowEntity(LivingEntity entity) {
      double liftHeight = 1.5;
      double throwStrength = 1.0;
      double spinStrength = 0.2;
      Vec3 spinDirection = new Vec3(Math.cos((double)entity.getYRot()), 0.0, Math.sin((double)entity.getYRot()));
      Vec3 liftMovement = new Vec3(0.0, liftHeight, 0.0).add(spinDirection.multiply(spinStrength, 0.0, spinStrength));
      Vec3 throwDirection = spinDirection.multiply(throwStrength, 0.0, throwStrength);
      entity.setDeltaMovement(liftMovement.add(throwDirection));
      entity.setDeltaMovement(entity.getDeltaMovement().add((Math.random() - 0.5) * 0.1, 0.0, (Math.random() - 0.5) * 0.1));
   }

   private void spawnBoltstrike() {
      LivingEntity owner = this.getOwner() instanceof LivingEntity ? (LivingEntity)this.getOwner() : null;
      double radius = (double)this.getRadius();
      AABB region = new AABB(
         this.getX() - radius,
         this.getY() - radius,
         this.getZ() - radius,
         this.getX() + radius,
         this.getY() + radius,
         this.getZ() + radius
      );
      List<LivingEntity> entitiesInRadius = this.level().getEntitiesOfClass(LivingEntity.class, region);
      if (!entitiesInRadius.isEmpty()) {
         List<LivingEntity> validTargets = new ArrayList<>(
            entitiesInRadius.stream()
               .filter(entity -> entity != owner)
               .filter(entity -> owner == null || !this.isAlly(owner, entity))
               .filter(entity -> !this.isTamed(entity))
               .toList()
         );
         if (!validTargets.isEmpty()) {
            Collections.shuffle(validTargets);
            int targetCount = Math.min(5, validTargets.size());

            for (int i = 0; i < targetCount; i++) {
               LivingEntity targetEntity = validTargets.get(i);
               Vec3 targetPosition = targetEntity.position();
               this.spawnBoltAt(targetPosition);
            }
         }
      } else {
         double randomX = this.getX() + this.random.nextDouble() * 2.0 * radius - radius;
         double randomY = this.getY();
         double randomZ = this.getZ() + this.random.nextDouble() * 2.0 * radius - radius;
         Vec3 randomPosition = new Vec3(randomX, randomY, randomZ);
         this.spawnBoltAt(randomPosition);
      }
   }

   private void spawnBoltAt(Vec3 position) {
      LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
      Bolt_strike_Entity bolt = new Bolt_strike_Entity(
         this.level(), position.x, position.y, position.z, 0.0F, 0, this.getBoltStrikeDamage(), owner
      );
      bolt.setR(0);
      bolt.setG(66);
      bolt.setB(106);
      this.level().addFreshEntity(bolt);
   }

   private boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   private boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   public void onAntiMagic(MagicData playerMagicData) {
   }

   public void applyEffect(LivingEntity target) {
      SpellDamageSource damageSource = ((AbstractSpell)TravelopticsSpells.VORTEX_OF_THE_DEEP_SPELL.get()).getDamageSource(this, this.getOwner());
      DamageSources.ignoreNextKnockback(target);
      target.hurt(damageSource, this.getDamage());
      target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false, false));
      target.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 30, 1, false, false, false));
   }

   protected void createScreenShake() {
      if (!this.level().isClientSide && !this.isRemoved()) {
         CameraShakeData cameraShakeData = new CameraShakeData(this.level(), this.duration - this.tickCount, this.position(), this.getRadius() + 4.0F);
         CameraShakeManager.addCameraShake(cameraShakeData);
      }
   }

   public float getParticleCount() {
      return 0.1F * this.getRadius();
   }

   protected float particleYOffset() {
      return 0.25F;
   }

   protected float getParticleSpeedModifier() {
      return 1.4F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.of(TravelopticsParticleHelper.WATER_FOG);
   }

   protected boolean canHitTargetForGroundContext(LivingEntity target) {
      return true;
   }

   private PlayState animationPredicate(AnimationState event) {
      event.getController().setAnimation(this.SPIN_ANIMATION);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("BoltStrikeDamage", this.boltStrikeDamage);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("BoltStrikeDamage")) {
         this.boltStrikeDamage = compound.getFloat("BoltStrikeDamage");
      }
   }
}
