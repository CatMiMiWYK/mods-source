package com.gametechbc.traveloptics.entity.projectiles.asteroid;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.api.particle.AdvancedCylinderParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.entity.visual.TOScreenFlashEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.PrimalMagmaBlock;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AsteroidEntity extends AbstractMagicProjectile {
   private int tickCounter = 0;
   private float craterDamage = 5.0F;
   private float craterDepth = 1.0F;
   private float craterInnerRadius = 6.0F;
   private float shockwaveDamage = 10.0F;
   private float shockwaveRadius = 15.0F;
   private double targetY = 60.0;
   private boolean hasImpacted = false;

   public AsteroidEntity(EntityType<AsteroidEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
   }

   public AsteroidEntity(Level pLevel, LivingEntity pCaster) {
      this(TravelopticsEntities.ASTEROID.get(), pLevel);
      this.setOwner(pCaster);
   }

   public float getCraterDamage() {
      return this.craterDamage;
   }

   public void setCraterDamage(float craterDamage) {
      this.craterDamage = craterDamage;
   }

   public float getCraterDepth() {
      return this.craterDepth;
   }

   public void setCraterDepth(float craterDepth) {
      this.craterDepth = craterDepth;
   }

   public float getCraterInnerRadius() {
      return this.craterInnerRadius;
   }

   public void setCraterInnerRadius(float craterInnerRadius) {
      this.craterInnerRadius = craterInnerRadius;
   }

   public float getShockwaveDamage() {
      return this.shockwaveDamage;
   }

   public void setShockwaveDamage(float shockwaveDamage) {
      this.shockwaveDamage = shockwaveDamage;
   }

   public float getShockwaveRadius() {
      return this.shockwaveRadius;
   }

   public void setShockwaveRadius(float shockwaveRadius) {
      this.shockwaveRadius = shockwaveRadius;
   }

   public double getTargetY() {
      return this.targetY;
   }

   public void setTargetY(double targetY) {
      this.targetY = targetY;
   }

   public void tick() {
      super.tick();
      this.tickCounter++;
      if (this.tickCounter >= 20) {
         this.level().playSound(null, this, (SoundEvent)TravelopticsSounds.ASTEROID_LOOP.get(), SoundSource.AMBIENT, 4.0F, 1.0F);
         this.tickCounter = 0;
      }

      if (!this.hasImpacted && this.getY() <= this.targetY) {
         this.hasImpacted = true;
         this.performImpact();
      }
   }

   protected void onHit(HitResult hitResult) {
   }

   private void performImpact() {
      Vec3 impactLocation = this.position();
      HitResult fakeHitResult = new BlockHitResult(impactLocation, Direction.DOWN, BlockPos.containing(impactLocation), false);
      if (!this.level().isClientSide) {
         this.spawnAsteroidCraterEntity(fakeHitResult);
         this.handleExplosionParticle();
         this.applyImpactDamage(fakeHitResult);
         this.applyShockwaveDamage(fakeHitResult);
         this.handleBlockBreakingAndReplacing(fakeHitResult);
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getShockwaveRadius(), 0.1F, 10, 0, 20, false);
         TOScreenFlashEntity.createWhiteFlash(this.level(), this.position(), this.getShockwaveRadius(), 1.0F, 10, 20, 20, false);
         this.playSound((SoundEvent)ACSoundRegistry.NUCLEAR_EXPLOSION.get(), 4.0F, 1.0F);
         this.discard();
      }
   }

   public void spawnAsteroidCraterEntity(HitResult hitResult) {
      float explosionRadius = this.getExplosionRadius();
      BlockPos hitPos = BlockPos.containing(hitResult.getLocation());

      for (int angle = 0; angle < 360; angle += 10) {
         double radians = Math.toRadians((double)angle);

         for (int step = (int)this.getCraterInnerRadius(); (float)step <= explosionRadius - 2.0F; step++) {
            int x = hitPos.getX() + (int)((double)step * Math.cos(radians));
            int z = hitPos.getZ() + (int)((double)step * Math.sin(radians));
            BlockPos surfacePos = this.findTopSolidBlock(new BlockPos(x, hitPos.getY(), z));

            for (int depth = 1; (float)depth < this.getCraterDepth(); depth++) {
               BlockPos var12 = surfacePos.below(depth);
            }
         }
      }

      AsteroidImpactCraterEntity asteroidImpactCrater = new AsteroidImpactCraterEntity(this.level());
      asteroidImpactCrater.setOwner(this.getOwner());
      asteroidImpactCrater.setDamage(this.getCraterDamage());
      asteroidImpactCrater.setDuration(200);
      asteroidImpactCrater.setRadius(explosionRadius);
      asteroidImpactCrater.setCircular();
      asteroidImpactCrater.moveTo(hitResult.getLocation().add(0.0, -1.8, 0.0));
      this.level().addFreshEntity(asteroidImpactCrater);
   }

   public void handleBlockBreakingAndReplacing(HitResult hitResult) {
      float explosionRadius = this.getExplosionRadius();
      BlockPos hitPos = BlockPos.containing(hitResult.getLocation());
      Random random = new Random();
      int innerRadius = (int)this.getCraterInnerRadius();
      int edgeMargin = 2;
      int depth = (int)this.getCraterDepth();

      for (int angle = 0; angle < 360; angle += 10) {
         double radians = Math.toRadians((double)angle);

         for (int step = innerRadius; (float)step <= explosionRadius - (float)edgeMargin; step++) {
            for (int thickness = -1; thickness <= 0; thickness++) {
               int x = hitPos.getX() + (int)((double)step * Math.cos(radians)) + random.nextInt(3) - 1 + thickness;
               int z = hitPos.getZ() + (int)((double)step * Math.sin(radians)) + random.nextInt(3) - 1 + thickness;
               BlockPos targetPos = this.findTopSolidBlock(new BlockPos(x, hitPos.getY(), z));
               BlockState targetBlockState = this.level().getBlockState(targetPos);
               if (targetBlockState.isSolid()
                  && !targetBlockState.is((Block)ACBlockRegistry.PRIMAL_MAGMA.get())
                  && !targetBlockState.is(TravelopticsTags.EXTINCTION_BLOCK_BLACKLIST)) {
                  for (int d = 0; d < depth - 1; d++) {
                     this.level().setBlock(targetPos.below(d), Blocks.AIR.defaultBlockState(), 3);
                  }

                  boolean isActive = random.nextInt(100) < 60;
                  BlockState primalMagmaBlockState = (BlockState)((BlockState)((Block)ACBlockRegistry.PRIMAL_MAGMA.get())
                        .defaultBlockState()
                        .setValue(PrimalMagmaBlock.ACTIVE, isActive))
                     .setValue(PrimalMagmaBlock.PERMANENT, true);
                  this.level().setBlock(targetPos.below(depth - 1), primalMagmaBlockState, 3);
               }
            }
         }
      }
   }

   private BlockPos findTopSolidBlock(BlockPos pos) {
      MutableBlockPos mutablePos = pos.mutable();

      while (this.level().getBlockState(mutablePos).isSolid() && mutablePos.getY() < this.level().getMaxBuildHeight()) {
         mutablePos.move(0, 1, 0);
      }

      return mutablePos.below();
   }

   public void applyImpactDamage(HitResult hitResult) {
      float explosionRadius = this.getExplosionRadius();
      float explosionRadiusSqr = explosionRadius * explosionRadius;
      List<Entity> entities = this.level().getEntities(this, this.getBoundingBox().inflate((double)explosionRadius));
      Vec3 losPoint = Utils.raycastForBlock(this.level(), this.position(), this.position().add(0.0, 2.0, 0.0), Fluid.NONE).getLocation();

      for (Entity entity : entities) {
         double distanceSqr = entity.distanceToSqr(hitResult.getLocation());
         if (distanceSqr < (double)explosionRadiusSqr
            && this.canHitEntity(entity)
            && Utils.hasLineOfSight(this.level(), losPoint, entity.getBoundingBox().getCenter(), false)) {
            double p = 1.0 - distanceSqr / (double)explosionRadiusSqr;
            float damage = (float)((double)this.damage * p);
            DamageSources.applyDamage(entity, damage, ((AbstractSpell)TravelopticsSpells.EXTINCTION_SPELL.get()).getDamageSource(this, this.getOwner()));
         }
      }
   }

   public void applyShockwaveDamage(HitResult hitResult) {
      float shockwaveDamage = this.getShockwaveDamage();
      float shockwaveRadius = this.getShockwaveRadius();
      float explosionRadius = this.getExplosionRadius();
      double explosionRadiusSqr = (double)(explosionRadius * explosionRadius);
      double shockwaveRadiusSqr = (double)(shockwaveRadius * shockwaveRadius);
      List<Entity> entities = this.level().getEntities(this, this.getBoundingBox().inflate((double)shockwaveRadius));
      Vec3 losPoint = Utils.raycastForBlock(this.level(), this.position(), this.position().add(0.0, 2.0, 0.0), Fluid.NONE).getLocation();

      for (Entity entity : entities) {
         double distanceSqr = entity.distanceToSqr(hitResult.getLocation());
         if (distanceSqr >= explosionRadiusSqr
            && distanceSqr < shockwaveRadiusSqr
            && this.canHitEntity(entity)
            && Utils.hasLineOfSight(this.level(), losPoint, entity.getBoundingBox().getCenter(), false)) {
            double p = 1.0 - (distanceSqr - explosionRadiusSqr) / (shockwaveRadiusSqr - explosionRadiusSqr);
            float damage = (float)((double)shockwaveDamage * p);
            DamageSources.applyDamage(entity, damage, ((AbstractSpell)TravelopticsSpells.EXTINCTION_SPELL.get()).getDamageSource(this, this.getOwner()));
         }
      }

      MagicManager.spawnParticles(
         this.level(),
         new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.FIRE.get()).getTargetingColor(), shockwaveRadius),
         this.position().x,
         this.position().y + 0.165F,
         this.position().z,
         1,
         0.0,
         0.0,
         0.0,
         0.0,
         true
      );
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("CraterDamage", this.craterDamage);
      compound.putFloat("CraterDepth", this.craterDepth);
      compound.putFloat("CraterInnerRadius", this.craterInnerRadius);
      compound.putFloat("ShockwaveDamage", this.shockwaveDamage);
      compound.putFloat("ShockwaveRadius", this.shockwaveRadius);
      compound.putInt("CraterEntityDuration", 200);
      compound.putDouble("TargetY", this.targetY);
      compound.putBoolean("HasImpacted", this.hasImpacted);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("CraterDamage")) {
         this.craterDamage = compound.getFloat("CraterDamage");
      }

      if (compound.contains("CraterDepth")) {
         this.craterDepth = compound.getFloat("CraterDepth");
      }

      if (compound.contains("CraterInnerRadius")) {
         this.craterInnerRadius = compound.getFloat("CraterInnerRadius");
      }

      if (compound.contains("ShockwaveDamage")) {
         this.shockwaveDamage = compound.getFloat("ShockwaveDamage");
      }

      if (compound.contains("ShockwaveRadius")) {
         this.shockwaveRadius = compound.getFloat("ShockwaveRadius");
      }

      if (compound.contains("TargetY")) {
         this.targetY = compound.getDouble("TargetY");
      }

      if (compound.contains("HasImpacted")) {
         this.hasImpacted = compound.getBoolean("HasImpacted");
      }
   }

   public float getSpeed() {
      return 1.2F;
   }

   public Optional<Holder<SoundEvent>> getImpactSound() {
      return Optional.empty();
   }

   public void trailParticles() {
      Vec3 movement = this.getDeltaMovement();
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      double speed = 0.2;

      for (int i = 0; i < 10; i++) {
         ParticleOptions particle = switch (this.level().random.nextInt(2)) {
            case 0 -> (SimpleParticleType)ACParticleRegistry.TEPHRA_SMALL.get();
            case 1 -> (SimpleParticleType)ACParticleRegistry.TEPHRA_FLAME.get();
            default -> (SimpleParticleType)ACParticleRegistry.TEPHRA_SMALL.get();
         };
         double xOffset = (this.random.nextDouble() - 0.5) * (double)this.getBbWidth();
         double yOffset = (this.random.nextDouble() - 0.5) * (double)this.getBbHeight();
         double zOffset = (this.random.nextDouble() - 0.5) * (double)this.getBbWidth();
         this.level()
            .addAlwaysVisibleParticle(
               particle,
               true,
               x + xOffset,
               y + yOffset,
               z + zOffset,
               -movement.x * speed + (this.random.nextDouble() - 0.5) * 0.05,
               -movement.y * speed + (this.random.nextDouble() - 0.5) * 0.05,
               -movement.z * speed + (this.random.nextDouble() - 0.5) * 0.05
            );
      }
   }

   public void handleExplosionParticle() {
      AdvancedCylinderParticleManager.spawnParticles(
         this.level(), this.position(), 80, ParticleTypes.CAMPFIRE_COSY_SMOKE, ParticleDirection.OUTWARD, 8.0, 8.0, 0.0, 0.0, 0.0, 1.5, true
      );
      AdvancedCylinderParticleManager.spawnParticles(
         this.level(),
         this.position(),
         40,
         (ParticleOptions)ACParticleRegistry.TEPHRA_SMALL.get(),
         ParticleDirection.OUTWARD,
         8.0,
         8.0,
         0.0,
         0.0,
         0.0,
         2.2,
         true
      );
      AdvancedCylinderParticleManager.spawnParticles(
         this.level(),
         this.position(),
         40,
         (ParticleOptions)ACParticleRegistry.TEPHRA_FLAME.get(),
         ParticleDirection.OUTWARD,
         10.0,
         10.0,
         0.0,
         0.0,
         0.0,
         2.0,
         true
      );
   }

   public void impactParticles(double x, double y, double z) {
   }
}
