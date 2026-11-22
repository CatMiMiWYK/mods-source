package com.gametechbc.traveloptics.entity.projectiles.catalytic_sawblade_projectile;

import com.gametechbc.traveloptics.entity.misc.elemental_wound_effect.ElementalWoundEffectEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CatalyticSawbladeProjectileEntity extends Projectile implements GeoEntity {
   private static final int MAX_LIFE = 40;
   private static final int DISCARD_ANIM_START = 35;
   private int bounceCooldown = 0;
   private static final EntityDataAccessor<Integer> DATA_ELEMENT = SynchedEntityData.defineId(
      CatalyticSawbladeProjectileEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Float> DATA_WOUND_DAMAGE = SynchedEntityData.defineId(
      CatalyticSawbladeProjectileEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Boolean> DATA_PLAY_SPAWN_SOUND = SynchedEntityData.defineId(
      CatalyticSawbladeProjectileEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> DATA_APPLY_EFFECT = SynchedEntityData.defineId(
      CatalyticSawbladeProjectileEntity.class, EntityDataSerializers.BOOLEAN
   );
   public double xPower;
   public double yPower;
   public double zPower;
   private int lifeTicks = 0;
   private boolean hasPlayedSummon = false;
   private boolean hasTriggeredDiscard = false;
   private final List<Entity> victims = new ArrayList<>();
   private LivingEntity cachedOwner;
   private UUID ownerUUID;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final RawAnimation ANIM_SPIN = RawAnimation.begin().thenLoop("spin");
   private static final RawAnimation ANIM_SUMMON = RawAnimation.begin().thenPlay("summon");
   private static final RawAnimation ANIM_DISCARD = RawAnimation.begin().thenPlay("discard");
   private final AnimationController<CatalyticSawbladeProjectileEntity> idleController = new AnimationController(
      this, "idle_controller", 0, this::idlePredicate
   );
   private final AnimationController<CatalyticSawbladeProjectileEntity> summonController = new AnimationController(
      this, "summon_controller", 0, this::summonPredicate
   );
   private final AnimationController<CatalyticSawbladeProjectileEntity> discardController = new AnimationController(
         this, "discard_controller", 0, state -> PlayState.STOP
      )
      .triggerableAnim("discard_trigger", ANIM_DISCARD);

   public CatalyticSawbladeProjectileEntity(EntityType<CatalyticSawbladeProjectileEntity> entityType, Level level) {
      super(entityType, level);
      this.noCulling = true;
      this.setNoGravity(true);
   }

   public CatalyticSawbladeProjectileEntity(
      Level level, LivingEntity owner, double dirX, double dirY, double dirZ, int element, float woundDamage, boolean applyEffect
   ) {
      this(TravelopticsEntities.CATALYTIC_SAWBLADE_PROJECTILE.get(), level);
      this.cachedOwner = owner;
      this.ownerUUID = owner.getUUID();
      this.setOwner(owner);
      this.moveTo(owner.getX(), owner.getEyeY() - 0.1, owner.getZ(), owner.getYRot(), owner.getXRot());
      this.reapplyPosition();
      this.setElement(element);
      this.setWoundDamage(woundDamage);
      this.setApplyEffect(applyEffect);
      double len = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
      if (len != 0.0) {
         this.xPower = dirX / len * 0.15;
         this.yPower = dirY / len * 0.15;
         this.zPower = dirZ / len * 0.15;
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_ELEMENT, 0);
      builder.define(DATA_WOUND_DAMAGE, 5.0F);
      builder.define(DATA_PLAY_SPAWN_SOUND, true);
      builder.define(DATA_APPLY_EFFECT, true);
   }

   public boolean shouldPlaySpawnSound() {
      return (Boolean)this.entityData.get(DATA_PLAY_SPAWN_SOUND);
   }

   public void setPlaySpawnSound(boolean play) {
      this.entityData.set(DATA_PLAY_SPAWN_SOUND, play);
   }

   public int getElement() {
      return (Integer)this.entityData.get(DATA_ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(DATA_ELEMENT, element);
   }

   public float getWoundDamage() {
      return (Float)this.entityData.get(DATA_WOUND_DAMAGE);
   }

   public void setWoundDamage(float damage) {
      this.entityData.set(DATA_WOUND_DAMAGE, damage);
   }

   public boolean isApplyEffect() {
      return (Boolean)this.entityData.get(DATA_APPLY_EFFECT);
   }

   public void setApplyEffect(boolean applyEffect) {
      this.entityData.set(DATA_APPLY_EFFECT, applyEffect);
   }

   @Nullable
   public LivingEntity getOwnerAsLiving() {
      if (this.cachedOwner == null
         && this.ownerUUID != null
         && this.level() instanceof ServerLevel serverLevel
         && serverLevel.getEntity(this.ownerUUID) instanceof LivingEntity living) {
         this.cachedOwner = living;
      }

      return this.cachedOwner;
   }

   public void setOwner(@Nullable Entity entity) {
      super.setOwner(entity);
      if (entity instanceof LivingEntity living) {
         this.cachedOwner = living;
         this.ownerUUID = living.getUUID();
      }
   }

   protected boolean canHitEntity(Entity target) {
      if (!target.canBeHitByProjectile()) {
         return false;
      } else {
         Entity owner = this.getOwner();
         return owner == null || !owner.equals(target) && !owner.isAlliedTo(target);
      }
   }

   public void tick() {
      Entity ownerEntity = this.getOwner();
      if (!this.level().isClientSide && ownerEntity != null && ownerEntity.isRemoved()) {
         this.discard();
      }

      super.tick();
      this.lifeTicks++;
      if (this.bounceCooldown > 0) {
         this.bounceCooldown--;
      }

      if (this.lifeTicks == 1 && this.shouldPlaySpawnSound()) {
         LivingEntity owner = this.getOwnerAsLiving();
         BlockPos soundPos = owner != null ? owner.blockPosition() : this.blockPosition();

         this.level().playSound(null, soundPos, switch (this.getElement()) {
            case 1 -> (SoundEvent)TravelopticsSounds.CATALYTIC_SAWBLADE_LAUNCH_FIRE.get();
            case 2 -> (SoundEvent)TravelopticsSounds.CATALYTIC_SAWBLADE_LAUNCH_AQUA.get();
            default -> (SoundEvent)TravelopticsSounds.CATALYTIC_SAWBLADE_LAUNCH_NATURE.get();
         }, SoundSource.PLAYERS, 1.5F, 0.8F + this.random.nextFloat() * 0.4F);
      }

      if (this.lifeTicks >= 40) {
         this.discard();
      } else {
         if (!this.level().isClientSide && this.lifeTicks >= 35 && !this.hasTriggeredDiscard) {
            this.hasTriggeredDiscard = true;
            this.triggerAnim("discard_controller", "discard_trigger");
         }

         Vec3 vec3 = this.getDeltaMovement();
         Vec3 currentPos = this.position();
         Vec3 nextPos = currentPos.add(vec3);
         if (this.bounceCooldown > 0) {
            this.bounceCooldown--;
         } else {
            BlockHitResult blockHit = this.level().clip(new ClipContext(currentPos, nextPos, Block.COLLIDER, Fluid.NONE, this));
            if (blockHit.getType() == Type.BLOCK) {
               Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
               Vec3 reflected = vec3.subtract(normal.scale(2.0 * vec3.dot(normal)));
               this.xPower = reflected.x * 0.1;
               this.yPower = reflected.y * 0.1;
               this.zPower = reflected.z * 0.1;
               vec3 = reflected;
               this.bounceCooldown = 3;
            }
         }

         double d0 = this.getX() + vec3.x;
         double d1 = this.getY() + vec3.y;
         double d2 = this.getZ() + vec3.z;
         ProjectileUtil.rotateTowardsMovement(this, 0.2F);
         this.setDeltaMovement(vec3.add(this.xPower, this.yPower, this.zPower));
         this.setPos(d0, d1, d2);
         this.checkInsideBlocks();
         if (this.level().isClientSide) {
            this.spawnTrailParticles();
         }

         if (!this.level().isClientSide) {
            AABB hitBox = this.getBoundingBox().inflate(0.5);

            for (Entity target : this.level().getEntities(this, hitBox)) {
               if (this.canHitEntity(target) && !this.victims.contains(target) && target.getBoundingBox().intersects(hitBox)) {
                  this.onHitEntity(new EntityHitResult(target));
               }
            }
         }
      }
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (!this.level().isClientSide) {
         Entity target = result.getEntity();
         if (!this.victims.contains(target)) {
            if (target instanceof LivingEntity livingTarget) {
               LivingEntity owner = this.getOwnerAsLiving();
               if (livingTarget == owner) {
                  return;
               }

               if (owner != null && owner.isAlliedTo(livingTarget)) {
                  return;
               }

               ElementalWoundEffectEntity.applyWoundedEffect(livingTarget, owner, this.getWoundDamage(), this.getElement(), this.isApplyEffect());
               this.victims.add(target);
            }
         }
      }
   }

   protected void onHitBlock(BlockHitResult result) {
      if (this.bounceCooldown <= 0) {
         Vec3 movement = this.getDeltaMovement();
         Vec3 normal = Vec3.atLowerCornerOf(result.getDirection().getNormal());
         Vec3 reflected = movement.subtract(normal.scale(2.0 * movement.dot(normal)));
         this.xPower = reflected.x * 0.1;
         this.yPower = reflected.y * 0.1;
         this.zPower = reflected.z * 0.1;
         this.setDeltaMovement(reflected);
         this.bounceCooldown = 3;
      }
   }

   private void spawnTrailParticles() {
      AABB bb = this.getBoundingBox();
      Vec3 movement = this.getDeltaMovement();
      double movementLength = movement.length();

      float[] rgb = switch (this.getElement()) {
         case 1 -> new float[]{1.0F, 0.53F, 0.11F};
         case 2 -> new float[]{0.46F, 0.83F, 0.96F};
         default -> new float[]{0.55F, 1.0F, 0.03F};
      };
      int r = (int)(rgb[0] * 255.0F);
      int g = (int)(rgb[1] * 255.0F);
      int b = (int)(rgb[2] * 255.0F);
      Vec3 backDir = movementLength > 0.01 ? movement.normalize().scale(-1.0) : Vec3.ZERO;

      for (int i = 0; i < 2; i++) {
         double startX = bb.minX + this.random.nextDouble() * bb.getXsize();
         double startY = bb.minY + this.random.nextDouble() * bb.getYsize();
         double startZ = bb.minZ + this.random.nextDouble() * bb.getZsize();
         double trailDistance = 0.5 + movementLength * 0.4;
         double endX = startX + backDir.x * trailDistance;
         double endY = startY + backDir.y * trailDistance;
         double endZ = startZ + backDir.z * trailDistance;
         this.level().addParticle(new CircleLightningParticleOptions(0.1F, r, g, b), startX, startY, startZ, endX, endY, endZ);
      }

      switch (this.getElement()) {
         case 1:
            for (int i = 0; i < 2; i++) {
               double x = bb.minX + this.random.nextDouble() * bb.getXsize();
               double y = bb.minY + this.random.nextDouble() * bb.getYsize();
               double z = bb.minZ + this.random.nextDouble() * bb.getZsize();
               this.level().addParticle(ParticleHelper.EMBERS, x, y, z, 0.0, 0.0, 0.0);
            }
            break;
         case 2:
            for (int i = 0; i < 2; i++) {
               double x = bb.minX + this.random.nextDouble() * bb.getXsize();
               double y = bb.minY + this.random.nextDouble() * bb.getYsize();
               double z = bb.minZ + this.random.nextDouble() * bb.getZsize();
               this.level().addParticle((ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), x, y, z, 0.0, 0.0, 0.0);
            }
            break;
         default:
            for (int i = 0; i < 2; i++) {
               double x = bb.minX + this.random.nextDouble() * bb.getXsize();
               double y = bb.minY + this.random.nextDouble() * bb.getYsize();
               double z = bb.minZ + this.random.nextDouble() * bb.getZsize();
               this.level().addParticle((ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), x, y, z, 0.0, 0.0, 0.0);
            }
      }
   }

   public boolean isInWater() {
      return false;
   }

   public boolean isUnderWater() {
      return false;
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Element", this.getElement());
      tag.putFloat("WoundDamage", this.getWoundDamage());
      tag.putInt("LifeTicks", this.lifeTicks);
      tag.putBoolean("HasPlayedSummon", this.hasPlayedSummon);
      tag.putBoolean("HasTriggeredDiscard", this.hasTriggeredDiscard);
      tag.putDouble("xPower", this.xPower);
      tag.putDouble("yPower", this.yPower);
      tag.putDouble("zPower", this.zPower);
      if (this.ownerUUID != null) {
         tag.putUUID("OwnerUUID", this.ownerUUID);
      }

      tag.putBoolean("PlaySpawnSound", this.shouldPlaySpawnSound());
      tag.putInt("BounceCooldown", this.bounceCooldown);
      tag.putBoolean("ApplyEffect", this.isApplyEffect());
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Element")) {
         this.setElement(tag.getInt("Element"));
      }

      if (tag.contains("WoundDamage")) {
         this.setWoundDamage(tag.getFloat("WoundDamage"));
      }

      if (tag.contains("LifeTicks")) {
         this.lifeTicks = tag.getInt("LifeTicks");
      }

      if (tag.contains("HasPlayedSummon")) {
         this.hasPlayedSummon = tag.getBoolean("HasPlayedSummon");
      }

      if (tag.contains("HasTriggeredDiscard")) {
         this.hasTriggeredDiscard = tag.getBoolean("HasTriggeredDiscard");
      }

      if (tag.contains("xPower")) {
         this.xPower = tag.getDouble("xPower");
      }

      if (tag.contains("yPower")) {
         this.yPower = tag.getDouble("yPower");
      }

      if (tag.contains("zPower")) {
         this.zPower = tag.getDouble("zPower");
      }

      if (tag.hasUUID("OwnerUUID")) {
         this.ownerUUID = tag.getUUID("OwnerUUID");
      }

      if (tag.contains("PlaySpawnSound")) {
         this.setPlaySpawnSound(tag.getBoolean("PlaySpawnSound"));
      }

      if (tag.contains("BounceCooldown")) {
         this.bounceCooldown = tag.getInt("BounceCooldown");
      }

      if (tag.contains("ApplyEffect")) {
         this.setApplyEffect(tag.getBoolean("ApplyEffect"));
      }
   }

   private PlayState idlePredicate(AnimationState<CatalyticSawbladeProjectileEntity> state) {
      if (this.lifeTicks > 5 && this.lifeTicks < 35) {
         state.getController().setAnimation(ANIM_SPIN);
         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   private PlayState summonPredicate(AnimationState<CatalyticSawbladeProjectileEntity> state) {
      if (!this.hasPlayedSummon && this.lifeTicks <= 5) {
         state.getController().setAnimation(ANIM_SUMMON);
         if (this.lifeTicks == 5) {
            this.hasPlayedSummon = true;
         }

         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{this.idleController});
      controllers.add(new AnimationController[]{this.summonController});
      controllers.add(new AnimationController[]{this.discardController});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 4096.0;
   }
}
