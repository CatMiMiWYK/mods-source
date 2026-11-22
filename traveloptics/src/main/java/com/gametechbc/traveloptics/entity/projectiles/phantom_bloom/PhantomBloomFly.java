package com.gametechbc.traveloptics.entity.projectiles.phantom_bloom;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.particle.energy_dust.EnergyDustParticleOptions;
import com.gametechbc.traveloptics.particle.reaction_text.ReactionTextParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PhantomBloomFly extends AbstractMagicProjectile implements GeoEntity {
   private static final RawAnimation FLY_LOOP = RawAnimation.begin().thenLoop("fly_loop");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private int age;
   private int maxAge = 60;
   private float speed = 0.55F;
   private boolean curveInitialised;
   private Vec3 curveAxis1 = Vec3.ZERO;
   private Vec3 curveAxis2 = Vec3.ZERO;
   private double curvePhase;
   private double curveAmplitude;
   private double initialDistance = 1.0;
   private boolean hasRebounded;

   public PhantomBloomFly(EntityType<PhantomBloomFly> entityType, Level level) {
      super(entityType, level);
      this.setNoGravity(true);
   }

   public PhantomBloomFly(Level level, LivingEntity owner) {
      this(TravelopticsEntities.PHANTOM_BLOOM_FLY.get(), level);
      this.setOwner(owner);
   }

   public void setMaxAge(int maxAge) {
      this.maxAge = Math.max(1, maxAge);
   }

   public void setSpeed(float speed) {
      this.speed = Math.max(0.05F, speed);
   }

   public float getSpeed() {
      return this.speed;
   }

   public void tick() {
      super.tick();
      if (++this.age > this.maxAge) {
         this.discard();
      }
   }

   protected void handleEntityHoming() {
      Entity target = this.getHomingTarget();
      if (target != null && !target.isRemoved()) {
         Vec3 targetPoint = target.getBoundingBox().getCenter().add(target.getDeltaMovement());
         Vec3 toTarget = targetPoint.subtract(this.position());
         double distance = toTarget.length();
         if (!this.curveInitialised) {
            this.initialiseCurve(toTarget, distance);
         }

         double progress = Mth.clamp(1.0 - distance / this.initialDistance, 0.0, 1.0);
         double falloff = (1.0 - progress) * (1.0 - progress);
         double swirl = this.curvePhase + progress * Math.PI * 1.5;
         Vec3 curveOffset = this.curveAxis1
            .scale(Math.sin(swirl))
            .add(this.curveAxis2.scale(Math.cos(swirl)))
            .scale(this.curveAmplitude * falloff);
         this.homeTowards(targetPoint.add(curveOffset), Mth.lerp((float)progress, 0.35F, 1.0F));
      }
   }

   private void initialiseCurve(Vec3 toTarget, double distance) {
      this.curveInitialised = true;
      this.initialDistance = Math.max(distance, 0.001);
      Vec3 direction = toTarget.normalize();
      Vec3 arbitrary = Math.abs(direction.y) < 0.9 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
      this.curveAxis1 = direction.cross(arbitrary).normalize();
      this.curveAxis2 = direction.cross(this.curveAxis1).normalize();
      this.curvePhase = this.random.nextDouble() * Math.PI * 2.0;
      this.curveAmplitude = this.initialDistance * 0.35;
   }

   protected boolean canHitEntity(@NotNull Entity target) {
      return target == this.getHomingTarget() && super.canHitEntity(target);
   }

   public boolean collidesWithBlocks() {
      return false;
   }

   protected void onHitBlock(@NotNull BlockHitResult result) {
   }

   public void handleHitDetection() {
      if (!this.level().isClientSide) {
         Entity target = this.getHomingTarget();
         if (target != null && !target.isRemoved()) {
            AABB sweptBox = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate((double)this.getHitDetectionInflation());
            if (sweptBox.intersects(target.getBoundingBox()) && target instanceof LivingEntity livingTarget) {
               boolean wasWet = livingTarget.hasEffect(TravelopticsEffects.WET);
               DamageSource source = new DamageSource(
                  DamageSources.getHolderFromResource(livingTarget, TravelopticsDamageTypes.PHANTOM_BLOOM), this, this.getOwner()
               );
               livingTarget.invulnerableTime = 0;
               livingTarget.hurt(source, this.damage);
               livingTarget.invulnerableTime = 0;
               Vec3 impactPoint = livingTarget.getBoundingBox().getCenter();
               this.impactParticles(impactPoint.x, impactPoint.y, impactPoint.z);
               this.getImpactSound().ifPresent(this::doImpactSound);
               if (wasWet && !this.hasRebounded && this.tryRebound(livingTarget)) {
                  this.hasRebounded = true;
                  if (this.level() instanceof ServerLevel serverLevel) {
                     serverLevel.sendParticles(
                        new ReactionTextParticleOptions(
                           "elemental_interaction.traveloptics.phantom_bloom",
                           11265535,
                           1031680,
                           Mth.nextFloat(serverLevel.random, 0.65F, 0.85F),
                           25,
                           3.0F,
                           5
                        ),
                        livingTarget.getX(),
                        livingTarget.getY() + (double)livingTarget.getBbHeight() + 0.55,
                        livingTarget.getZ(),
                        0,
                        0.0,
                        1.0,
                        0.0,
                        0.035
                     );
                  }
               } else {
                  this.discard();
               }
            }
         }
      }
   }

   private boolean tryRebound(LivingEntity from) {
      List<LivingEntity> candidates = this.level()
         .getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(8.0), candidate -> candidate != from && candidate.isAlive() && this.isValidRebound(candidate));
      boolean rebounded = false;
      if (!candidates.isEmpty()) {
         LivingEntity next = candidates.get(this.random.nextInt(candidates.size()));
         this.setHomingTarget(next);
         this.curveInitialised = false;
         rebounded = true;
         Vec3 away = Utils.getRandomVec3(1.0).normalize().add(0.0, 0.6, 0.0).normalize();
         this.setDeltaMovement(away.scale((double)this.speed));
      }

      return rebounded;
   }

   private boolean isValidRebound(LivingEntity candidate) {
      Entity owner = this.getOwner();
      if (candidate == owner) {
         return false;
      } else {
         if (candidate instanceof TamableAnimal tamable && tamable.isTame()) {
            return false;
         }

         return owner == null || !candidate.isAlliedTo(owner) && !owner.isAlliedTo(candidate);
      }
   }

   public void trailParticles() {
      Vec3 motion = this.getDeltaMovement();
      int count = Mth.clamp((int)(motion.length() * 2.0), 1, 3);

      for (int i = 0; i < count; i++) {
         Vec3 offset = Utils.getRandomVec3(0.1);
         float f = (float)i / (float)count;
         Vec3 back = motion.scale((double)(-f));
         this.level()
            .addParticle(
               ParticleTypes.SPORE_BLOSSOM_AIR,
               this.getX() + back.x + offset.x,
               this.getY() + back.y + offset.y,
               this.getZ() + back.z + offset.z,
               offset.x * 0.2,
               offset.y * 0.2,
               offset.z * 0.2
            );
      }

      for (int i = 0; i < 2; i++) {
         float f = this.random.nextFloat();
         Vec3 back = motion.scale((double)(-f));
         Vec3 spread = Utils.getRandomVec3(0.22);
         this.level()
            .addParticle(
               new EnergyDustParticleOptions(new Vector3f(0.55F, 0.95F, 0.6F), 0.8F + this.random.nextFloat() * 0.5F, 12 + this.random.nextInt(8)),
               this.getX() + back.x + spread.x,
               this.getY() + back.y + spread.y,
               this.getZ() + back.z + spread.z,
               spread.x * 0.2,
               spread.y * 0.2 + 0.01,
               spread.z * 0.2
            );
      }

      if (this.random.nextInt(4) == 0) {
         Vec3 drift = Utils.getRandomVec3(0.45);
         this.level()
            .addParticle(
               new EnergyDustParticleOptions(new Vector3f(0.55F, 0.95F, 0.6F), 0.7F, 18),
               this.getX() + drift.x,
               this.getY() + drift.y,
               this.getZ() + drift.z,
               drift.x * 0.1,
               drift.y * 0.1 + 0.02,
               drift.z * 0.1
            );
      }
   }

   public void impactParticles(double x, double y, double z) {
      MagicManager.spawnParticles(this.level(), ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 14, 0.1, 0.1, 0.1, 0.16, false);
      MagicManager.spawnParticles(
         this.level(), new EnergyDustParticleOptions(new Vector3f(0.55F, 0.95F, 0.6F), 1.2F, 18), x, y, z, 16, 0.15, 0.15, 0.15, 0.2, false
      );
   }

   public Optional<Holder<SoundEvent>> getImpactSound() {
      return Optional.of(SoundRegistry.FIREFLY_SWARM_ATTACK);
   }

   protected void doImpactSound(Supplier<SoundEvent> sound) {
      this.playSound(sound.get(), 1.5F, 0.9F + Utils.random.nextFloat() * 0.2F);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("FlyAge", this.age);
      tag.putInt("MaxAge", this.maxAge);
      tag.putFloat("Speed", this.speed);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.age = tag.getInt("FlyAge");
      this.maxAge = tag.getInt("MaxAge");
      this.speed = tag.getFloat("Speed");
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "fly", 0, state -> state.setAndContinue(FLY_LOOP))});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
