package com.gametechbc.traveloptics.entity.projectiles.supernova.supermassive_black_hole;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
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

public class SupermassiveBlackHoleEntity extends Projectile implements GeoEntity, AntiMagicSusceptible {
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(SupermassiveBlackHoleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(SupermassiveBlackHoleEntity.class, EntityDataSerializers.FLOAT);
   private int maxAge = 200;
   private static final int loopSoundDurationInTicks = 320;
   private final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenPlay("blackhole_spin_loop");
   private final AnimationController controller = new AnimationController(this, "blackhole_controller", 0, this::animationPredicate);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public SupermassiveBlackHoleEntity(EntityType<SupermassiveBlackHoleEntity> entityType, Level level) {
      super(entityType, level);
   }

   public SupermassiveBlackHoleEntity(Level level) {
      this(TravelopticsEntities.SUPERMASSIVE_BLACK_HOLE.get(), level);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_DAMAGE, 4.0F);
      builder.define(DATA_RADIUS, 20.0F);
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("Damage", this.getDamage());
      compound.putFloat("Radius", this.getRadius());
      compound.putInt("MaxAge", this.maxAge);
      compound.putInt("Age", this.tickCount);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Damage")) {
         this.setDamage(compound.getFloat("Damage"));
      }

      if (compound.contains("Radius")) {
         this.setRadius(compound.getFloat("Radius"));
      }

      if (compound.contains("MaxAge")) {
         this.maxAge = compound.getInt("MaxAge");
      }

      if (compound.contains("Age")) {
         this.tickCount = compound.getInt("Age");
      }
   }

   public void setRadius(float radius) {
      this.entityData.set(DATA_RADIUS, radius);
   }

   public float getRadius() {
      return (Float)this.entityData.get(DATA_RADIUS);
   }

   public void setDamage(float damage) {
      this.entityData.set(DATA_DAMAGE, damage);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_DAMAGE);
   }

   public void setMaxAge(int ticks) {
      this.maxAge = ticks;
   }

   public int getMaxAge() {
      return this.maxAge;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.tickCount >= this.maxAge) {
            this.playSound((SoundEvent)SoundRegistry.BLACK_HOLE_CAST.get(), this.getRadius() / 2.0F, 1.0F);
            this.discard();
            return;
         }

         if ((this.tickCount - 1) % 320 == 0) {
            this.playSound((SoundEvent)SoundRegistry.BLACK_HOLE_LOOP.get(), this.getRadius() / 3.0F, 1.0F);
         }

         if (this.tickCount % 30 == 0) {
            CameraShakeManager.addCameraShake(new CameraShakeData(this.level(), 35, this.position(), this.getRadius()));
         }

         LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
         AABB aabb = new AABB(this.blockPosition()).inflate((double)this.getRadius());
         Vec3 center = this.position();

         for (Entity entity : this.level().getEntities(this, aabb, e -> e != this && e != owner)) {
            if (!entity.getType().is(TravelopticsTags.SUPERMASSIVE_BLACKHOLE_PULL_BLACKLIST)) {
               if (entity instanceof Player) {
                  Player player = (Player)entity;
                  if (player.isCreative() || player.isSpectator()) {
                     continue;
                  }
               }

               Vec3 entityPos = entity.position();
               double distance = center.distanceTo(entityPos);
               if (!(distance > (double)this.getRadius())) {
                  double deadZoneRadius = 2.0;
                  if (distance <= deadZoneRadius) {
                     Vec3 centeringForce = center.subtract(entityPos).scale(0.15);
                     Vec3 currentMotion = entity.getDeltaMovement();
                     Vec3 dampedMotion = currentMotion.scale(0.7);
                     entity.setDeltaMovement(centeringForce.add(dampedMotion));
                     entity.hurtMarked = true;
                  } else {
                     double pullStrength;
                     if (distance > (double)this.getRadius() * 0.7) {
                        pullStrength = 0.02 + 0.05 * (1.0 - distance / (double)this.getRadius());
                     } else {
                        pullStrength = 0.08 + 0.15 * (1.0 - distance / (double)this.getRadius());
                     }

                     Vec3 pullVec = center.subtract(entityPos).normalize();
                     double verticalBoost = 1.5;
                     if (entity.onGround() && pullVec.y < 0.4) {
                        pullVec = new Vec3(pullVec.x, Math.max(pullVec.y, 0.2) * verticalBoost, pullVec.z).normalize();
                     } else {
                        pullVec = new Vec3(pullVec.x, pullVec.y * verticalBoost, pullVec.z).normalize();
                     }

                     Vec3 currentVelocity = entity.getDeltaMovement();
                     Vec3 newVelocity = currentVelocity.add(pullVec.scale(pullStrength));
                     double speedCap = 0.6;
                     if (newVelocity.length() > speedCap) {
                        newVelocity = newVelocity.normalize().scale(speedCap);
                     }

                     entity.setDeltaMovement(newVelocity);
                     entity.hurtMarked = true;
                  }

                  entity.fallDistance = 0.0F;
                  if (entity instanceof LivingEntity) {
                     LivingEntity target = (LivingEntity)entity;
                     if (owner == null || !this.isAlly(owner, target) && !this.isTamed(target)) {
                        if (this.tickCount % 10 == 0 && distance < 8.0) {
                           DamageSources.applyDamage(
                              target, this.getDamage(), ((AbstractSpell)TravelopticsSpells.SUPERNOVA_SPELL.get()).getDamageSource(this, this.getOwner())
                           );
                        }

                        if (this.tickCount % 20 == 0) {
                           List<net.minecraft.core.Holder<MobEffect>> effectsToRemove = target.getActiveEffects()
                              .stream()
                              .<net.minecraft.core.Holder<MobEffect>>map(MobEffectInstance::getEffect)
                              .toList();
                           effectsToRemove.forEach(target::removeEffect);
                        }
                     }
                  }
               }
            }
         }
      }

      if (this.tickCount % 2 == 0) {
         this.createPulsarJets(10.0F, 2.0F, 2.0F, 0.15F);
      }
   }

   private void createPulsarJets(float jetLength, float jetDensity, float jetSpread, float jetSpeed) {
      if (this.level().isClientSide) {
         Vec3 center = this.position();
         RandomSource random = this.level().getRandom();
         Vec3 upVector = new Vec3(0.0, 1.5, 0.0);
         Vec3 downVector = new Vec3(0.0, -1.5, 0.0);
         this.createJet(center, upVector, jetLength, jetDensity, jetSpread, jetSpeed, random);
         this.createJet(center, downVector, jetLength, jetDensity, jetSpread, jetSpeed, random);
      }
   }

   private void createJet(Vec3 center, Vec3 direction, float jetLength, float jetDensity, float jetSpread, float jetSpeed, RandomSource random) {
      int particleCount = (int)(jetDensity * 15.0F);

      for (int i = 0; i < particleCount; i++) {
         float distanceFactor = random.nextFloat();
         float distance = distanceFactor * jetLength;
         float coneRadius = distanceFactor * jetSpread;
         double angle = random.nextDouble() * 2.0 * Math.PI;
         double offsetX = Math.cos(angle) * (double)coneRadius;
         double offsetZ = Math.sin(angle) * (double)coneRadius;
         Vec3 pos = center.add(
            direction.x * (double)distance + offsetX, direction.y * (double)distance, direction.z * (double)distance + offsetZ
         );
         Vec3 particleDirection = new Vec3(direction.x + offsetX * 0.1, direction.y, direction.z + offsetZ * 0.1).normalize();
         double speedVariation = 0.5 + random.nextDouble();
         Vec3 velocity = particleDirection.scale((double)jetSpeed * speedVariation);
         this.level()
            .addParticle(
               (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
               true,
               pos.x,
               pos.y,
               pos.z,
               velocity.x,
               velocity.y,
               velocity.z
            );
      }
   }

   private boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   private boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   public void onAntiMagic(MagicData playerMagicData) {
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
}
