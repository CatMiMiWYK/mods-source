package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.eruption_fireball;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal.EruptionGroundDecalEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.network.particles.FieryExplosionParticlesPacket;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EruptionFireballEntity extends AbstractMagicProjectile implements IZaevorathDiscardable {
   private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(EruptionFireballEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> WINDUP_TIME = SynchedEntityData.defineId(EruptionFireballEntity.class, EntityDataSerializers.INT);

   public EruptionFireballEntity(EntityType<EruptionFireballEntity> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   public EruptionFireballEntity(Level level, LivingEntity shooter, float damage, float hpDamage, float explosionRadius, int windupTime) {
      this(TravelopticsEntities.ERUPTION_FIREBALL.get(), level);
      this.setOwner(shooter);
      this.setDamage(damage);
      this.setHpDamage(hpDamage);
      this.setExplosionRadius(explosionRadius);
      this.setWindupTime(windupTime);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(HP_DAMAGE, 0.0F);
      builder.define(WINDUP_TIME, 40);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("HpDamage", this.getHpDamage());
      tag.putInt("WindupTime", this.getWindupTime());
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setHpDamage(tag.getFloat("HpDamage"));
      this.setWindupTime(tag.getInt("WindupTime"));
   }

   public float getHpDamage() {
      return (Float)this.entityData.get(HP_DAMAGE);
   }

   public void setHpDamage(float v) {
      this.entityData.set(HP_DAMAGE, v);
   }

   public int getWindupTime() {
      return (Integer)this.entityData.get(WINDUP_TIME);
   }

   public void setWindupTime(int v) {
      this.entityData.set(WINDUP_TIME, v);
   }

   public void trailParticles() {
      Vec3 vec3 = this.getDeltaMovement();
      double d0 = this.getX() - vec3.x;
      double d1 = this.getY() - vec3.y;
      double d2 = this.getZ() - vec3.z;
      int count = Mth.clamp((int)vec3.lengthSqr(), 1, 2);

      for (int i = 0; i < count; i++) {
         Vec3 rand = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2F));
         float f = (float)i / (float)count;
         double x = Mth.lerp((double)f, d0, this.getX() + vec3.x);
         double y = Mth.lerp((double)f, d1, this.getY() + vec3.y);
         double z = Mth.lerp((double)f, d2, this.getZ() + vec3.z);
         this.level()
            .addParticle(
               ParticleHelper.FIERY_SMOKE, true, x - rand.x, y + (double)(this.getBbHeight() * 0.5F) - rand.y, z - rand.z, 0.0, 0.0, 0.0
            );
      }
   }

   public void impactParticles(double x, double y, double z) {
   }

   public float getSpeed() {
      return 1.15F;
   }

   public Optional<Holder<SoundEvent>> getImpactSound() {
      return Optional.of(SoundEvents.GENERIC_EXPLODE);
   }

   protected void onHit(HitResult hitResult) {
      if (!this.level().isClientSide) {
         PacketDistributor.sendToPlayersTrackingEntity(
            this, new FieryExplosionParticlesPacket(hitResult.getLocation().subtract(this.getDeltaMovement().scale(0.5)), this.getExplosionRadius())
         );
         this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, (1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F) * 0.7F);
         Vec3 spawnPos = this.findDecalSpawnPos(hitResult);
         EruptionGroundDecalEntity decal = new EruptionGroundDecalEntity(
            this.level(),
            spawnPos.x,
            spawnPos.y,
            spawnPos.z,
            this.getOwner() instanceof LivingEntity living ? living : null,
            this.damage,
            this.getWindupTime()
         );
         decal.setHpDamage(this.getHpDamage());
         this.level().addFreshEntity(decal);
         this.discardHelper(hitResult);
      }
   }

   private Vec3 findDecalSpawnPos(HitResult hitResult) {
      Vec3 impact = hitResult.getLocation();
      if (hitResult instanceof BlockHitResult blockHit && blockHit.getDirection() == Direction.UP) {
         BlockPos pos = blockHit.getBlockPos();
         return new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5);
      }

      BlockPos startPos = BlockPos.containing(impact);

      for (int dy = 0; dy <= 4; dy++) {
         BlockPos check = startPos.below(dy);
         BlockState state = this.level().getBlockState(check);
         if (!state.isAir() && !state.getCollisionShape(this.level(), check).isEmpty()) {
            BlockState above = this.level().getBlockState(check.above());
            if (above.isAir() || above.getCollisionShape(this.level(), check.above()).isEmpty()) {
               return new Vec3((double)check.getX() + 0.5, (double)check.getY() + 1.0, (double)check.getZ() + 0.5);
            }
         }
      }

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            BlockPos check = startPos.offset(dx, 0, dz);
            BlockState state = this.level().getBlockState(check);
            if (!state.isAir() && !state.getCollisionShape(this.level(), check).isEmpty()) {
               BlockState above = this.level().getBlockState(check.above());
               if (above.isAir() || above.getCollisionShape(this.level(), check.above()).isEmpty()) {
                  return new Vec3((double)check.getX() + 0.5, (double)check.getY() + 1.0, (double)check.getZ() + 0.5);
               }
            }
         }
      }

      return impact;
   }
}
