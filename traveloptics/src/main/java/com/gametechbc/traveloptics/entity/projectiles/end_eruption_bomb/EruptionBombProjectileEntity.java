package com.gametechbc.traveloptics.entity.projectiles.end_eruption_bomb;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.EndEruptionEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class EruptionBombProjectileEntity extends AbstractMagicProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Boolean> IS_FUSING = SynchedEntityData.defineId(EruptionBombProjectileEntity.class, EntityDataSerializers.BOOLEAN);
   private int animationTimer = 20;
   private boolean hasBounced = false;
   private int bounceCooldown = 0;
   private static final RawAnimation TRAVEL_ANIM = RawAnimation.begin().thenLoop("eruption_bomb_travel");
   private static final RawAnimation FUSE_ANIM = RawAnimation.begin().thenPlay("eruption_bomb_fuse");
   private final AnimationController<EruptionBombProjectileEntity> controller = new AnimationController(this, "bomb_controller", 0, this::animationPredicate);

   public EruptionBombProjectileEntity(EntityType<EruptionBombProjectileEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public EruptionBombProjectileEntity(Level pLevel, LivingEntity pShooter) {
      this(TravelopticsEntities.END_ERUPTION_BOMB.get(), pLevel);
      this.setOwner(pShooter);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(IS_FUSING, true);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("IsFusing", this.isFusing());
      tag.putBoolean("HasBounced", this.hasBounced);
      tag.putInt("BounceCooldown", this.bounceCooldown);
      tag.putInt("AnimTimer", this.animationTimer);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("IsFusing")) {
         this.setFusing(tag.getBoolean("IsFusing"));
      }

      if (tag.contains("HasBounced")) {
         this.hasBounced = tag.getBoolean("HasBounced");
      }

      if (tag.contains("BounceCooldown")) {
         this.bounceCooldown = tag.getInt("BounceCooldown");
      }

      if (tag.contains("AnimTimer")) {
         this.animationTimer = tag.getInt("AnimTimer");
      }
   }

   public boolean isFusing() {
      return (Boolean)this.entityData.get(IS_FUSING);
   }

   private void setFusing(boolean fusing) {
      this.entityData.set(IS_FUSING, fusing);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.animationTimer > 0) {
         this.animationTimer--;
         if (this.animationTimer <= 0) {
            this.setFusing(false);
         }
      }

      if (this.bounceCooldown > 0) {
         this.bounceCooldown--;
      }
   }

   protected void onHitBlock(BlockHitResult result) {
      super.onHitBlock(result);
      if (!this.level().isClientSide) {
         if (result.getDirection() == Direction.UP) {
            this.spawnGroundedEruption(this.getX(), this.getZ(), this.getY() - 10.0, this.getY() + 5.0);
            this.discard();
         } else if (this.bounceCooldown <= 0 && !this.hasBounced) {
            Vec3 currentMovement = this.getDeltaMovement();
            Vec3 normal = Vec3.atLowerCornerOf(result.getDirection().getNormal());
            Vec3 reflection = currentMovement.subtract(normal.scale(2.0 * currentMovement.dot(normal)));
            Vec3 newMovement = new Vec3(reflection.x * 0.3, Math.min(reflection.y * 0.5, -0.1), reflection.z * 0.3);
            this.setDeltaMovement(newMovement);
            this.setNoGravity(false);
            this.hasBounced = true;
            this.bounceCooldown = 10;
            this.playSound(SoundEvents.SLIME_BLOCK_HIT, 0.6F, 1.2F);
         }
      }
   }

   private void spawnGroundedEruption(double x, double z, double minY, double maxY) {
      BlockPos pos = new BlockPos((int)x, (int)maxY, (int)z);
      boolean flag = false;
      double d0 = 0.0;

      do {
         BlockPos pos1 = pos.below();
         BlockState blockState = this.level().getBlockState(pos1);
         if (blockState.isFaceSturdy(this.level(), pos1, Direction.UP)) {
            if (!this.level().isEmptyBlock(pos)) {
               BlockState blockState1 = this.level().getBlockState(pos);
               VoxelShape voxelShape = blockState1.getCollisionShape(this.level(), pos);
               if (!voxelShape.isEmpty()) {
                  d0 = voxelShape.max(Axis.Y);
               }
            }

            flag = true;
            break;
         }

         pos = pos.below();
      } while (pos.getY() >= Mth.floor(minY) - 1);

      if (flag) {
         double finalY = (double)pos.getY() + d0;
         if (!this.level().isClientSide) {
            MagicManager.spawnParticles(this.level(), ParticleTypes.EXPLOSION_EMITTER, x, finalY + 1.0, z, 1, 0.0, 0.0, 0.0, 0.0, true);
            MagicManager.spawnParticles(
               this.level(), (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(), x, finalY + 0.75, z, 25, 1.5, 0.75, 1.5, 0.05, false
            );
         }

         this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.0F);
         TravelopticsMessages.sendExplosionBurstToRange(this.level(), this.position(), 24.0, 6.5F, 8, 6619356);
         EndEruptionEntity eruption = new EndEruptionEntity(this.level());
         eruption.moveTo(x, finalY, z);
         eruption.setOwner(this.getOwner());
         eruption.setWindupDuration(30);
         eruption.setRadius(4.0F);
         eruption.setDamage(this.getDamage());
         this.level().addFreshEntity(eruption);
      }
   }

   protected void onHitEntity(EntityHitResult hitResult) {
      if (!this.level().isClientSide && this.bounceCooldown <= 0 && !this.hasBounced) {
         Vec3 currentMovement = this.getDeltaMovement();
         Entity hitEntity = hitResult.getEntity();
         Vec3 entityPos = hitEntity.position();
         Vec3 projectilePos = this.position();
         Vec3 bounceDirection = projectilePos.subtract(entityPos).normalize();
         Vec3 newMovement = new Vec3(
            bounceDirection.x * Math.abs(currentMovement.x) * 0.4 + (Math.random() - 0.5) * 0.2,
            Math.min(currentMovement.y * 0.3, -0.1),
            bounceDirection.z * Math.abs(currentMovement.z) * 0.4 + (Math.random() - 0.5) * 0.2
         );
         this.setDeltaMovement(newMovement);
         this.setNoGravity(false);
         this.hasBounced = true;
         this.bounceCooldown = 10;
         this.playSound(SoundEvents.SLIME_BLOCK_STEP, 0.6F, 1.5F);
      }
   }

   public void trailParticles() {
      double x = this.getX();
      double y = this.getY() + 0.1;
      double z = this.getZ();

      for (int i = 0; i < 3; i++) {
         double offsetX = (this.random.nextDouble() - 0.5) * 0.3;
         double offsetY = (this.random.nextDouble() - 0.5) * 0.3;
         double offsetZ = (this.random.nextDouble() - 0.5) * 0.3;
         double velX = (this.random.nextDouble() - 0.5) * 0.02;
         double velY = (this.random.nextDouble() - 0.5) * 0.02;
         double velZ = (this.random.nextDouble() - 0.5) * 0.02;
         if (this.isFusing()) {
            if (this.random.nextFloat() < 0.25F) {
               this.level()
                  .addParticle((ParticleOptions)TravelopticsParticles.ABYSS_SPIKE_PARTICLE.get(), x + offsetX, y + offsetY, z + offsetZ, velX, velY, velZ);
            } else {
               this.level().addParticle(ParticleTypes.SMOKE, x + offsetX, y + offsetY, z + offsetZ, velX * 0.5, velY * 0.5, velZ * 0.5);
            }
         } else {
            this.level().addParticle(ParticleTypes.SMOKE, x + offsetX, y + offsetY, z + offsetZ, velX * 0.5, velY * 0.5, velZ * 0.5);
         }
      }

      if (this.isUnderWater()) {
         for (int ix = 0; ix < 2; ix++) {
            double bubbleOffsetX = (this.random.nextDouble() - 0.5) * 0.4;
            double bubbleOffsetY = (this.random.nextDouble() - 0.5) * 0.2;
            double bubbleOffsetZ = (this.random.nextDouble() - 0.5) * 0.4;
            double bubbleVelX = (this.random.nextDouble() - 0.5) * 0.03;
            double bubbleVelY = this.random.nextDouble() * 0.05;
            double bubbleVelZ = (this.random.nextDouble() - 0.5) * 0.03;
            this.level().addParticle(ParticleTypes.BUBBLE, x + bubbleOffsetX, y + bubbleOffsetY, z + bubbleOffsetZ, bubbleVelX, bubbleVelY, bubbleVelZ);
         }
      }
   }

   public void impactParticles(double v, double v1, double v2) {
   }

   public float getSpeed() {
      return 0.0F;
   }

   public Optional<Holder<SoundEvent>> getImpactSound() {
      return Optional.empty();
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   private PlayState animationPredicate(AnimationState<EruptionBombProjectileEntity> state) {
      if (this.isFusing()) {
         state.getController().setAnimation(FUSE_ANIM);
      } else {
         state.getController().setAnimation(TRAVEL_ANIM);
      }

      return PlayState.CONTINUE;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
