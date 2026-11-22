package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.waning_moon;

import com.gametechbc.traveloptics.entity.misc.elemental_burn_effect.ElementalBurnEffectEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.luna_bolt.LunaBoltEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarLunaParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsImpactFramePresets;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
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

public class WaningMoonEntity extends Projectile implements GeoEntity, IZaevorathDiscardable {
   private static final int LIFETIME = 70;
   private static final double BOLT_SPEED = 1.0;
   private static final double SCATTER_RADIUS = 28.0;
   private static final double EXPLOSION_SPACING = 12.5;
   private static final EntityDataAccessor<Boolean> HAS_TARGET = SynchedEntityData.defineId(WaningMoonEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final RawAnimation WANING_ANIMATION = RawAnimation.begin().thenPlayAndHold("waning2");
   @Nullable
   private UUID targetUUID;
   private float boltDamage = 6.0F;
   private float boltHpDamage = 0.08F;
   private float boltExplosionRadius = 6.0F;
   private float burstRadius = 28.0F;
   private float blastDamage = 0.0F;
   private int burnDuration = 100;
   private boolean hasSpawnedImpactFrame = false;

   public WaningMoonEntity(EntityType<WaningMoonEntity> entityType, Level level) {
      super(entityType, level);
      this.noCulling = true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(HAS_TARGET, false);
   }

   public void setTarget(@Nullable LivingEntity target) {
      if (target != null) {
         this.targetUUID = target.getUUID();
         this.entityData.set(HAS_TARGET, true);
      } else {
         this.targetUUID = null;
         this.entityData.set(HAS_TARGET, false);
      }
   }

   @Nullable
   public LivingEntity resolveTarget() {
      if (this.targetUUID != null && this.level() instanceof ServerLevel serverLevel) {
         if (serverLevel.getEntity(this.targetUUID) instanceof LivingEntity living && living.isAlive()) {
            return living;
         }

         return null;
      } else {
         return null;
      }
   }

   public boolean hasTarget() {
      return (Boolean)this.entityData.get(HAS_TARGET);
   }

   public float getBoltDamage() {
      return this.boltDamage;
   }

   public void setBoltDamage(float damage) {
      this.boltDamage = damage;
   }

   public float getBoltHpDamage() {
      return this.boltHpDamage;
   }

   public void setBoltHpDamage(float percent) {
      this.boltHpDamage = percent;
   }

   public float getBoltExplosionRadius() {
      return this.boltExplosionRadius;
   }

   public void setBoltExplosionRadius(float radius) {
      this.boltExplosionRadius = radius;
   }

   public float getBurstRadius() {
      return this.burstRadius;
   }

   public void setBurstRadius(float radius) {
      this.burstRadius = radius;
   }

   public int getBurnDuration() {
      return this.burnDuration;
   }

   public void setBurnDuration(int duration) {
      this.burnDuration = duration;
   }

   public float getBlastDamage() {
      return this.blastDamage;
   }

   public void setBlastDamage(float damage) {
      this.blastDamage = damage;
   }

   public void tick() {
      super.tick();
      int impactFrameTick = 65;
      if (this.tickCount == impactFrameTick && !this.hasSpawnedImpactFrame) {
         if (!this.level().isClientSide) {
            if (this.getOwner() instanceof ServerPlayer serverPlayer) {
               TravelopticsMessages.sendImpactFrame(
                  serverPlayer,
                  TravelopticsImpactFramePresets.sequenceShorter(TravelopticsImpactFramePresets.AQUA_SHADOWS, TravelopticsImpactFramePresets.AQUA_TONES)
               );
            } else {
               TravelopticsMessages.sendImpactFrameToRange(
                  this, 64.0F, TravelopticsImpactFramePresets.sequence(TravelopticsImpactFramePresets.AQUA_SHADOWS, TravelopticsImpactFramePresets.AQUA_TONES)
               );
            }

            MagicManager.spawnParticles(
               this.level(), new AnimatedStarLunaParticleOptions(10.0F, 5), this.getX(), this.getY(), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0, true
            );
         }

         this.hasSpawnedImpactFrame = true;
      }

      if (this.tickCount >= 70) {
         if (!this.level().isClientSide) {
            if (this.getOwner() instanceof Player) {
               this.applyLunarBurn();
            } else {
               this.fireScatterPattern();
            }

            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0F, 0.03F, 10, 0, 5, false);
         }

         if (this.level().isClientSide) {
            double cx = this.getX();
            double cy = this.getY();
            double cz = this.getZ();
            double burstRadius = 18.0;
            int burstArcs = 24;
            double angleStep = (Math.PI * 2) / (double)burstArcs;

            for (int i = 0; i < burstArcs; i++) {
               double angle = angleStep * (double)i;
               double endX = cx + Math.cos(angle) * burstRadius;
               double endZ = cz + Math.sin(angle) * burstRadius;
               this.level().addParticle(new CircleLightningParticleOptions(0.1F, 175, 174, 215), cx, cy, cz, endX, cy, endZ);
               if (i % 2 == 0) {
                  double midAngle = angle + angleStep * 0.5;
                  double midX = cx + Math.cos(midAngle) * burstRadius * 0.6;
                  double midZ = cz + Math.sin(midAngle) * burstRadius * 0.6;
                  double midY = cy + burstRadius * 0.25;
                  this.level().addParticle(new CircleLightningParticleOptions(0.1F, 175, 174, 215), cx, cy, cz, midX, midY, midZ);
               }
            }
         }

         this.level()
            .playSound(
               null,
               this.getX(),
               this.getY(),
               this.getZ(),
               (SoundEvent)TravelopticsSounds.SUPERNOVA_EXPLODE.get(),
               SoundSource.NEUTRAL,
               3.0F,
               0.85F + this.random.nextFloat() * 0.15F
            );
         this.level()
            .playSound(
               null,
               this.getX(),
               this.getY(),
               this.getZ(),
               SoundEvents.AMETHYST_BLOCK_BREAK,
               SoundSource.NEUTRAL,
               4.0F,
               0.8F + this.random.nextFloat() * 0.3F
            );
         this.discard();
      }
   }

   private void applyLunarBurn() {
      Entity owner = this.getOwner();
      Vec3 center = this.position();
      AABB burstBox = new AABB(
         center.x - (double)this.burstRadius,
         center.y - (double)this.burstRadius,
         center.z - (double)this.burstRadius,
         center.x + (double)this.burstRadius,
         center.y + (double)this.burstRadius,
         center.z + (double)this.burstRadius
      );
      double radiusSqr = (double)(this.burstRadius * this.burstRadius);
      DamageSource blastSource = ((AbstractSpell)TravelopticsSpells.RIFT_OF_WANING_MOON_SPELL.get()).getDamageSource(this, owner);

      for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, burstBox)) {
         if (target != owner) {
            if (owner instanceof LivingEntity) {
               LivingEntity livingOwner = (LivingEntity)owner;
               if (target.isAlliedTo(livingOwner)) {
                  continue;
               }
            }

            double dx = target.getX() - center.x;
            double dz = target.getZ() - center.z;
            if (dx * dx + dz * dz <= radiusSqr) {
               if (this.blastDamage > 0.0F) {
                  DamageSources.applyDamage(target, this.blastDamage, blastSource);
               }

               ElementalBurnEffectEntity.applyBurnEffect(target, owner, this.boltDamage, this.burnDuration, 4);
            }
         }
      }
   }

   private void fireScatterPattern() {
      LivingEntity target = this.resolveTarget();
      if (target != null) {
         double flatGroundY = target.getY();
         Vec3 center = new Vec3(this.getX(), flatGroundY, this.getZ());

         for (Vec3 pos : this.buildHexGrid(center, flatGroundY)) {
            Vec3 toTarget = new Vec3(pos.x - this.getX(), 0.0, pos.z - this.getZ());
            double flatDist = toTarget.length();
            Vec3 outward = flatDist > 0.001 ? toTarget.normalize() : new Vec3(1.0, 0.0, 0.0);
            double perpAngle = (this.random.nextDouble() - 0.5) * Math.PI * 0.8;
            Vec3 perp = new Vec3(-outward.z * Math.sin(perpAngle), 0.0, outward.x * Math.sin(perpAngle));
            float style = this.random.nextFloat();
            Vec3 launchDir;
            if (style < 0.3F) {
               launchDir = outward.scale(0.3).add(perp.scale(0.2)).add(0.0, 1.0 + this.random.nextDouble() * 0.5, 0.0).normalize();
            } else if (style < 0.55F) {
               launchDir = outward.scale(0.2).add(perp.scale(0.9)).add(0.0, 0.35 + this.random.nextDouble() * 0.2, 0.0).normalize();
            } else if (style < 0.75F) {
               launchDir = outward.scale(-0.4).add(perp.scale(0.3)).add(0.0, 0.7 + this.random.nextDouble() * 0.4, 0.0).normalize();
            } else {
               launchDir = outward.add(perp.scale(0.4)).add(0.0, 0.4 + this.random.nextDouble() * 0.3, 0.0).normalize();
            }

            this.spawnBolt(pos, launchDir);
         }
      }
   }

   private List<Vec3> buildHexGrid(Vec3 center, double flatGroundY) {
      List<Vec3> positions = new ArrayList<>();
      double spacing = 12.5;
      double rowSpacing = spacing * (Math.sqrt(3.0) / 2.0);
      int rows = (int)Math.ceil(28.0 / rowSpacing);

      for (int row = -rows; row <= rows; row++) {
         double z = (double)row * rowSpacing;
         double colOffset = row % 2 != 0 ? spacing / 2.0 : 0.0;
         int cols = (int)Math.ceil(28.0 / spacing);

         for (int col = -cols; col <= cols; col++) {
            double x = (double)col * spacing + colOffset;
            if (!(x * x + z * z > 784.0)) {
               positions.add(new Vec3(center.x + x, flatGroundY, center.z + z));
            }
         }
      }

      return positions;
   }

   private double findGroundY(LivingEntity target) {
      return this.findGroundYAt(target.getX(), target.getY() + 0.5, target.getZ());
   }

   private double findGroundYAt(double x, double startY, double z) {
      MutableBlockPos pos = new MutableBlockPos(x, startY, z);

      for (int i = 0; i <= 64; i++) {
         BlockState state = this.level().getBlockState(pos);
         VoxelShape shape = state.getCollisionShape(this.level(), pos);
         if (!shape.isEmpty()) {
            return (double)pos.getY() + shape.max(Axis.Y);
         }

         pos.move(Direction.DOWN);
      }

      return Math.floor(startY);
   }

   private void spawnBolt(Vec3 boltTarget, Vec3 initialDir) {
      double distance = this.position().distanceTo(boltTarget);
      double travelTime = distance / 1.0;
      int indicatorDuration = (int)Math.ceil(travelTime) + 5;
      double indicatorY = boltTarget.y + 0.05;
      AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity(
         TravelopticsEntities.ATTACK_INDICATOR_RADIUS.get(), this.level()
      );
      indicator.setPos(boltTarget.x, indicatorY, boltTarget.z);
      indicator.setRadius(this.boltExplosionRadius);
      indicator.setDuration(indicatorDuration);
      indicator.setColor(13618148);
      indicator.setFading(true, true);
      this.level().addFreshEntity(indicator);
      LunaBoltEntity bolt = new LunaBoltEntity(this.level(), this.getOwner() instanceof LivingEntity owner ? owner : null);
      bolt.setPos(this.getX(), this.getY(), this.getZ());
      bolt.setDamage(this.boltDamage);
      bolt.setHpDamage(this.boltHpDamage);
      bolt.setExplosionRadius(this.boltExplosionRadius);
      bolt.setMaxAge((int)Math.ceil(travelTime) + 10);
      bolt.setTargetPosition(boltTarget);
      bolt.setHitEntity(false);
      bolt.homingStrength = 0.18F;
      bolt.setDeltaMovement(initialDir.scale(1.0));
      this.level().addFreshEntity(bolt);
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.targetUUID != null) {
         compound.putUUID("TargetUUID", this.targetUUID);
      }

      compound.putFloat("BoltDamage", this.boltDamage);
      compound.putFloat("BoltHpDamage", this.boltHpDamage);
      compound.putFloat("BoltExplosionRadius", this.boltExplosionRadius);
      compound.putFloat("BurstRadius", this.burstRadius);
      compound.putFloat("BlastDamage", this.blastDamage);
      compound.putInt("BurnDuration", this.burnDuration);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.hasUUID("TargetUUID")) {
         this.targetUUID = compound.getUUID("TargetUUID");
      }

      if (compound.contains("BoltDamage")) {
         this.boltDamage = compound.getFloat("BoltDamage");
      }

      if (compound.contains("BoltHpDamage")) {
         this.boltHpDamage = compound.getFloat("BoltHpDamage");
      }

      if (compound.contains("BoltExplosionRadius")) {
         this.boltExplosionRadius = compound.getFloat("BoltExplosionRadius");
      }

      if (compound.contains("BurstRadius")) {
         this.burstRadius = compound.getFloat("BurstRadius");
      }

      if (compound.contains("BlastDamage")) {
         this.blastDamage = compound.getFloat("BlastDamage");
      }

      if (compound.contains("BurnDuration")) {
         this.burnDuration = compound.getInt("BurnDuration");
      }
   }

   protected void onHit(HitResult result) {
   }

   private PlayState animationPredicate(AnimationState<WaningMoonEntity> event) {
      event.getController().setAnimation(this.WANING_ANIMATION);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "waningcontroller", 1, this::animationPredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
