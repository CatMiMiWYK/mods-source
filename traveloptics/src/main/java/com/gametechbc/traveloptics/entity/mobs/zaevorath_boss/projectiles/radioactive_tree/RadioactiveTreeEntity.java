package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.radioactive_tree;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.network.AcidicExplosionParticlesPacket;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarNatureParticleOptions;
import com.gametechbc.traveloptics.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.gametechbc.traveloptics.util.TravelopticsImpactFramePresets;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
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

public class RadioactiveTreeEntity extends Entity implements GeoEntity, IZaevorathDiscardable {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Float> HORIZONTAL_RADIUS = SynchedEntityData.defineId(RadioactiveTreeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> IS_DISSOLVING = SynchedEntityData.defineId(RadioactiveTreeEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> MODEL_SCALE = SynchedEntityData.defineId(RadioactiveTreeEntity.class, EntityDataSerializers.FLOAT);
   private static final int LIFETIME_TICKS = 140;
   private static final int DAMAGE_TICK = 30;
   private static final int DISSOLVE_START_TICK = 45;
   private static final int INDICATOR_DURATION = 20;
   private static final int IMPACT_FRAME_TICK = 20;
   private static final int DISSOLVE_DAMAGE_INTERVAL = 5;
   private static final float DISSOLVE_DAMAGE_PERCENT = 0.2F;
   private static final float VERTICAL_HEIGHT = 24.0F;
   private static final float DOWN_RANGE = 10.0F;
   private float damage;
   private float hpDamage;
   private LivingEntity owner;
   private UUID ownerUuid;
   private boolean hasDamaged = false;
   private boolean hasSpawnedIndicator = false;
   private boolean hasSpawnedImpactEffects = false;
   private boolean hasSpawnedImpactFrame = false;
   private static final RawAnimation FALL_TREE_ANIM = RawAnimation.begin().thenPlayAndHold("fall_tree");

   public RadioactiveTreeEntity(EntityType<RadioactiveTreeEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public RadioactiveTreeEntity(Level level, LivingEntity owner, double x, double y, double z, float yRot, float damage, float hpDamage, float horizontalRadius) {
      this(TravelopticsEntities.RADIOACTIVE_TREE.get(), level);
      this.setPos(x, y, z);
      this.setYRot(yRot);
      this.setOwner(owner);
      this.damage = damage;
      this.hpDamage = hpDamage;
      this.setHorizontalRadius(horizontalRadius);
      this.noPhysics = true;
      this.noCulling = true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(HORIZONTAL_RADIUS, 8.0F);
      builder.define(IS_DISSOLVING, false);
      builder.define(MODEL_SCALE, 1.75F);
   }

   public void setOwner(@Nullable LivingEntity owner) {
      this.owner = owner;
      this.ownerUuid = owner == null ? null : owner.getUUID();
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.owner == null && this.ownerUuid != null && this.level() instanceof ServerLevel) {
         Entity entity = ((ServerLevel)this.level()).getEntity(this.ownerUuid);
         if (entity instanceof LivingEntity) {
            this.owner = (LivingEntity)entity;
         }
      }

      return this.owner;
   }

   public float getHorizontalRadius() {
      return (Float)this.entityData.get(HORIZONTAL_RADIUS);
   }

   public void setHorizontalRadius(float radius) {
      this.entityData.set(HORIZONTAL_RADIUS, radius);
   }

   public boolean isDissolving() {
      return (Boolean)this.entityData.get(IS_DISSOLVING);
   }

   public void setDissolving(boolean dissolving) {
      this.entityData.set(IS_DISSOLVING, dissolving);
   }

   public float getModelScale() {
      return (Float)this.entityData.get(MODEL_SCALE);
   }

   public void setModelScale(float scale) {
      this.entityData.set(MODEL_SCALE, scale);
   }

   public void tick() {
      super.tick();
      if (this.tickCount == 1 && !this.hasSpawnedIndicator) {
         this.spawnAttackIndicator();
         this.hasSpawnedIndicator = true;
      }

      if (this.tickCount == 20 && !this.hasSpawnedImpactFrame) {
         this.spawnImpactFrame();
         this.hasSpawnedImpactFrame = true;
      }

      if (this.tickCount == 30 && !this.hasDamaged) {
         this.dealDamage();
         this.hasDamaged = true;
         if (!this.hasSpawnedImpactEffects) {
            this.spawnImpactEffects();
            this.hasSpawnedImpactEffects = true;
         }
      }

      if (this.tickCount == 70) {
         this.level()
            .playSound(
               null,
               this.position().x,
               this.position().y,
               this.position().z,
               (SoundEvent)TravelopticsSounds.RADIOACTIVE_TREE_DISSOLVE.get(),
               SoundSource.NEUTRAL,
               4.0F,
               1.0F
            );
      }

      if (!this.level().isClientSide && this.tickCount == 45 && !this.isDissolving()) {
         this.setDissolving(true);
      }

      if (!this.level().isClientSide && this.isDissolving() && this.tickCount > 45 && this.tickCount % 5 == 0) {
         this.dealDissolveTickDamage();
      }

      if (this.level().isClientSide && this.isDissolving()) {
         this.spawnDissolvingParticles();
      }

      if (this.tickCount >= 140) {
         this.discard();
      }
   }

   private void spawnImpactFrame() {
      Vec3 centerPos = this.position();
      if (!this.level().isClientSide && !this.hasSpawnedImpactFrame) {
         float radius = this.getHorizontalRadius() * 2.0F;
         if (this.getOwner() instanceof ServerPlayer serverPlayer) {
            TravelopticsMessages.sendImpactFrame(
               serverPlayer,
               TravelopticsImpactFramePresets.sequenceShorter(TravelopticsImpactFramePresets.NATURE_SHADOWS, TravelopticsImpactFramePresets.NATURE_TONES)
            );
         } else {
            TravelopticsMessages.sendImpactFrameToRange(
               this,
               radius,
               TravelopticsImpactFramePresets.sequence(TravelopticsImpactFramePresets.NATURE_SHADOWS, TravelopticsImpactFramePresets.NATURE_TONES)
            );
         }
      }

      if (this.level().isClientSide) {
         AnimatedStarNatureParticleOptions starParticle = new AnimatedStarNatureParticleOptions(10.0F, 7);
         this.level().addAlwaysVisibleParticle(starParticle, true, centerPos.x, centerPos.y + 7.0, centerPos.z, 0.0, 0.0, 0.0);
      }
   }

   private void spawnDissolvingParticles() {
      Vec3 centerPos = this.position();
      float scale = this.getModelScale();
      float yawRad = (float)Math.toRadians((double)this.getYRot());
      float forwardX = -((float)Math.sin((double)yawRad));
      float forwardZ = (float)Math.cos((double)yawRad);
      float rightX = forwardZ;
      float rightZ = -forwardX;
      float frontRadius = 7.0F * scale;
      float backRadius = 5.0F * scale;
      float sideRadius = 6.0F * scale;
      int centerParticleCount = (int)((double)(8 + this.random.nextInt(5)) * Math.sqrt((double)scale));

      for (int i = 0; i < centerParticleCount; i++) {
         float randomProgress = this.random.nextFloat();
         float centerOffset = (randomProgress - 0.5F) * 2.0F;
         int side = this.random.nextInt(4);
         double spawnX;
         double spawnZ;
         switch (side) {
            case 0:
               spawnX = centerPos.x
                  + (double)(forwardX * frontRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(rightX * centerOffset * sideRadius * 0.5F);
               spawnZ = centerPos.z
                  + (double)(forwardZ * frontRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(rightZ * centerOffset * sideRadius * 0.5F);
               break;
            case 1:
               spawnX = centerPos.x
                  - (double)(forwardX * backRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(rightX * centerOffset * sideRadius * 0.5F);
               spawnZ = centerPos.z
                  - (double)(forwardZ * backRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(rightZ * centerOffset * sideRadius * 0.5F);
               break;
            case 2:
               spawnX = centerPos.x
                  - (double)(rightX * sideRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.25F);
               spawnZ = centerPos.z
                  - (double)(rightZ * sideRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.25F);
               break;
            default:
               spawnX = centerPos.x
                  + (double)(rightX * sideRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.25F);
               spawnZ = centerPos.z
                  + (double)(rightZ * sideRadius * (0.3F + this.random.nextFloat() * 0.7F))
                  + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.25F);
         }

         double velX = (this.random.nextDouble() - 0.5) * 0.08;
         double velY = 0.15 + this.random.nextDouble() * 0.25;
         double velZ = (this.random.nextDouble() - 0.5) * 0.08;
         if (this.random.nextFloat() < 0.6F) {
            this.level()
               .addParticle((ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
         } else {
            this.level()
               .addParticle((ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
         }
      }

      float radius = this.getHorizontalRadius();
      int radiusParticleCount = (int)((double)(2.0F + radius * 0.4F) * Math.sqrt((double)scale));

      for (int i = 0; i < radiusParticleCount; i++) {
         float angle = this.random.nextFloat() * 360.0F;
         float distance = this.random.nextFloat() * radius;
         double angleRad = Math.toRadians((double)angle);
         double offsetX = Math.cos(angleRad) * (double)distance;
         double offsetZ = Math.sin(angleRad) * (double)distance;
         double spawnX = centerPos.x + offsetX;
         double spawnZ = centerPos.z + offsetZ;
         double velX = (this.random.nextDouble() - 0.5) * 0.05;
         double velY = 0.1 + this.random.nextDouble() * 0.15;
         double velZ = (this.random.nextDouble() - 0.5) * 0.05;
         if (this.random.nextFloat() < 0.65F) {
            this.level()
               .addParticle((ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
         } else {
            this.level()
               .addParticle((ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
         }
      }
   }

   private void spawnAttackIndicator() {
      if (!this.level().isClientSide) {
         AttackIndicatorRadiusEntity indicator = AttackIndicatorRadiusEntity.createIndicator(
            this.level(), this.getX(), this.getY(), this.getZ(), null, this.getHorizontalRadius(), 20, 65280
         );
         indicator.setFading(true, true);
         indicator.setFollowOwner(false);
      }
   }

   private void spawnImpactEffects() {
      if (!this.level().isClientSide) {
         Vec3 centerPos = this.position();
         this.level()
            .playSound(
               null,
               centerPos.x,
               centerPos.y,
               centerPos.z,
               (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_NATURE.get(),
               SoundSource.NEUTRAL,
               4.0F,
               0.8F
            );
         this.spawnEdgeSmokeParticles(centerPos);
         this.spawnAcidicBurstParticles(centerPos);
         this.spawnEdgeFlyingBlocks(centerPos);
         this.spawnTargetingArea(centerPos);
         TOScreenShakeEntity.createScreenShake(this.level(), centerPos, this.getHorizontalRadius() * 2.0F, 0.02F, 15, 0, 5, false);
      }
   }

   private void spawnTargetingArea(Vec3 centerPos) {
      int remainingDuration = 140 - this.tickCount;
      TargetedAreaEntity visualEntity = TargetedAreaEntity.createTargetAreaEntity(this.level(), centerPos, this.getHorizontalRadius(), 65280);
      visualEntity.setDuration(remainingDuration);
      visualEntity.setOwner(this);
      visualEntity.setShouldFade(true);
   }

   private void spawnEdgeSmokeParticles(Vec3 centerPos) {
      if (!this.level().isClientSide) {
         float scale = this.getModelScale();
         float yawRad = (float)Math.toRadians((double)this.getYRot());
         float forwardX = -((float)Math.sin((double)yawRad));
         float forwardZ = (float)Math.cos((double)yawRad);
         float rightX = forwardZ;
         float rightZ = -forwardX;
         float frontRadius = 7.0F * scale;
         float backRadius = 5.0F * scale;
         float sideRadius = 6.0F * scale;
         int particlesPerEdge = (int)(45.0 * Math.sqrt((double)scale));

         for (int i = 0; i < particlesPerEdge; i++) {
            float edgeProgress = (float)i / (float)particlesPerEdge;
            float centerOffset = (edgeProgress - 0.5F) * 2.0F;
            float narrowFactor = 0.6F;
            float extremeVariation = (this.random.nextFloat() - 0.5F) * 5.0F * scale;
            float mediumVariation = (this.random.nextFloat() - 0.5F) * 3.5F * scale;
            float perpVariation = (this.random.nextFloat() - 0.5F) * 4.0F * scale;
            double frontX = centerPos.x + (double)(forwardX * frontRadius) + (double)(rightX * centerOffset * sideRadius * narrowFactor);
            double frontZ = centerPos.z + (double)(forwardZ * frontRadius) + (double)(rightZ * centerOffset * sideRadius * narrowFactor);
            this.spawnSmokeAt(frontX + (double)mediumVariation, centerPos.y, frontZ + (double)perpVariation, true);
            double backX = centerPos.x - (double)(forwardX * backRadius) + (double)(rightX * centerOffset * sideRadius * narrowFactor);
            double backZ = centerPos.z - (double)(forwardZ * backRadius) + (double)(rightZ * centerOffset * sideRadius * narrowFactor);
            this.spawnSmokeAt(backX + (double)extremeVariation, centerPos.y, backZ + (double)perpVariation, false);
            double leftX = centerPos.x
               - (double)(rightX * sideRadius * narrowFactor)
               + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5F);
            double leftZ = centerPos.z
               - (double)(rightZ * sideRadius * narrowFactor)
               + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5F);
            this.spawnSmokeAt(leftX + (double)perpVariation, centerPos.y, leftZ + (double)mediumVariation, false);
            double rightXPos = centerPos.x
               + (double)(rightX * sideRadius * narrowFactor)
               + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5F);
            double rightZPos = centerPos.z
               + (double)(rightZ * sideRadius * narrowFactor)
               + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5F);
            this.spawnSmokeAt(rightXPos + (double)perpVariation, centerPos.y, rightZPos + (double)mediumVariation, false);
         }
      }
   }

   private void spawnSmokeAt(double x, double y, double z, boolean isInside) {
      float scale = this.getModelScale();
      float size = isInside ? (4.5F + this.random.nextFloat() * 2.5F) * scale : (2.5F + this.random.nextFloat() * 2.0F) * scale;
      float gravity = 0.003F + this.random.nextFloat() * 0.008F;
      int age = 80 + this.random.nextInt(60);
      double velX = (this.random.nextDouble() - 0.5) * 0.02;
      double velY = 0.015 + this.random.nextDouble() * 0.04;
      double velZ = (this.random.nextDouble() - 0.5) * 0.02;
      CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
      MagicManager.spawnParticles(this.level(), smokeOptions, x, y + 0.2, z, 1, velX, velY, velZ, 0.0, false);
   }

   private void spawnAcidicBurstParticles(Vec3 centerPos) {
      if (!this.level().isClientSide) {
         TravelopticsMessages.sendToPlayersTrackingEntity(this, new AcidicExplosionParticlesPacket(centerPos, this.getHorizontalRadius()));
      }
   }

   private void spawnEdgeFlyingBlocks(Vec3 centerPos) {
      if (!this.level().isClientSide) {
         List<BlockState> nearbyBlocks = new ArrayList<>();
         BlockPos centerBlockPos = new BlockPos((int)centerPos.x, (int)centerPos.y - 1, (int)centerPos.z);
         int searchRadius = (int)(8.0F * this.getModelScale());

         for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
               for (int y = -1; y <= 1; y++) {
                  BlockPos checkPos = centerBlockPos.offset(x, y, z);
                  BlockState blockState = this.level().getBlockState(checkPos);
                  if (!blockState.isAir() && !blockState.liquid()) {
                     nearbyBlocks.add(blockState);
                  }
               }
            }
         }

         if (!nearbyBlocks.isEmpty()) {
            float scale = this.getModelScale();
            float yawRad = (float)Math.toRadians((double)this.getYRot());
            float forwardX = -((float)Math.sin((double)yawRad));
            float forwardZ = (float)Math.cos((double)yawRad);
            float rightX = forwardZ;
            float rightZ = -forwardX;
            float frontRadius = 7.0F * scale;
            float backRadius = 5.0F * scale;
            float sideRadius = 6.0F * scale;
            int blockCount = (int)((float)(35 + this.random.nextInt(20)) * scale);

            for (int i = 0; i < blockCount; i++) {
               BlockState randomBlock = nearbyBlocks.get(this.random.nextInt(nearbyBlocks.size()));
               int edge = this.random.nextInt(4);
               float edgeProgress = this.random.nextFloat();
               float centerOffset = (edgeProgress - 0.5F) * 2.0F;
               float extremeVariation = (this.random.nextFloat() - 0.5F) * 4.0F * scale;
               float mediumVariation = (this.random.nextFloat() - 0.5F) * 2.5F * scale;
               float perpVariation = (this.random.nextFloat() - 0.5F) * 3.0F * scale;
               double spawnX;
               double spawnZ;
               switch (edge) {
                  case 0:
                     spawnX = centerPos.x + (double)(forwardX * frontRadius) + (double)(rightX * centerOffset * sideRadius) + (double)mediumVariation;
                     spawnZ = centerPos.z + (double)(forwardZ * frontRadius) + (double)(rightZ * centerOffset * sideRadius) + (double)perpVariation;
                     break;
                  case 1:
                     spawnX = centerPos.x - (double)(forwardX * backRadius) + (double)(rightX * centerOffset * sideRadius) + (double)extremeVariation;
                     spawnZ = centerPos.z - (double)(forwardZ * backRadius) + (double)(rightZ * centerOffset * sideRadius) + (double)perpVariation;
                     break;
                  case 2:
                     spawnX = centerPos.x
                        - (double)(rightX * sideRadius)
                        + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5F)
                        + (double)perpVariation;
                     spawnZ = centerPos.z
                        - (double)(rightZ * sideRadius)
                        + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5F)
                        + (double)mediumVariation;
                     break;
                  default:
                     spawnX = centerPos.x
                        + (double)(rightX * sideRadius)
                        + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5F)
                        + (double)perpVariation;
                     spawnZ = centerPos.z
                        + (double)(rightZ * sideRadius)
                        + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5F)
                        + (double)mediumVariation;
               }

               TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
                  (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), this.level(), 55 + this.random.nextInt(45), randomBlock, true, 2, 2
               );
               flyingBlock.setPos(spawnX, centerPos.y, spawnZ);
               double dx = spawnX - centerPos.x;
               double dz = spawnZ - centerPos.z;
               double distance = Math.sqrt(dx * dx + dz * dz);
               if (distance > 0.0) {
                  double normalX = dx / distance;
                  double normalZ = dz / distance;
                  double horizontalSpeed = 0.5 + this.random.nextDouble() * 0.8;
                  double upwardSpeed = 1.2 + this.random.nextDouble() * 0.8;
                  double vx = normalX * horizontalSpeed;
                  double vz = normalZ * horizontalSpeed;
                  vx += (this.random.nextDouble() - 0.5) * 0.25;
                  vz += (this.random.nextDouble() - 0.5) * 0.25;
                  double vy = upwardSpeed + (this.random.nextDouble() - 0.5) * 0.3;
                  flyingBlock.setDeltaMovement(vx, vy, vz);
                  this.level().addFreshEntity(flyingBlock);
               }
            }
         }
      }
   }

   private void dealDamage() {
      if (!this.level().isClientSide) {
         Vec3 centerPos = this.position();
         float horizontalRadius = this.getHorizontalRadius();
         AABB damageBox = new AABB(
            centerPos.x - (double)horizontalRadius,
            centerPos.y - 10.0,
            centerPos.z - (double)horizontalRadius,
            centerPos.x + (double)horizontalRadius,
            centerPos.y + 24.0,
            centerPos.z + (double)horizontalRadius
         );
         DamageSource damageSource = this.getTreeDamageSource();

         for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, damageBox)) {
            if (target != this.getOwner() && (this.getOwner() == null || !target.isAlliedTo(this.getOwner()))) {
               double dx = target.getX() - centerPos.x;
               double dz = target.getZ() - centerPos.z;
               double horizontalDistSqr = dx * dx + dz * dz;
               double radiusSqr = (double)(horizontalRadius * horizontalRadius);
               if (horizontalDistSqr <= radiusSqr) {
                  Vec3 targetCenter = target.getBoundingBox().getCenter();
                  if (Utils.hasLineOfSight(this.level(), centerPos, targetCenter, true)) {
                     float totalDamage = this.damage;
                     if (this.hpDamage > 0.0F) {
                        float maxHealthDamage = target.getMaxHealth() * this.hpDamage;
                        totalDamage += maxHealthDamage;
                     }

                     boolean hurt = target.hurt(damageSource, totalDamage);
                     if (hurt) {
                        this.applyRadiation(target);
                     }
                  }
               }
            }
         }
      }
   }

   private void dealDissolveTickDamage() {
      Vec3 centerPos = this.position();
      float horizontalRadius = this.getHorizontalRadius();
      AABB damageBox = new AABB(
         centerPos.x - (double)horizontalRadius,
         centerPos.y - 10.0,
         centerPos.z - (double)horizontalRadius,
         centerPos.x + (double)horizontalRadius,
         centerPos.y + 24.0,
         centerPos.z + (double)horizontalRadius
      );
      DamageSource damageSource = this.getTreeDamageSource();
      float tickDamage = this.damage * 0.2F;

      for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, damageBox)) {
         if (target != this.getOwner() && (this.getOwner() == null || !target.isAlliedTo(this.getOwner()))) {
            double dx = target.getX() - centerPos.x;
            double dz = target.getZ() - centerPos.z;
            double horizontalDistSqr = dx * dx + dz * dz;
            double radiusSqr = (double)(horizontalRadius * horizontalRadius);
            if (horizontalDistSqr <= radiusSqr) {
               Vec3 targetCenter = target.getBoundingBox().getCenter();
               if (Utils.hasLineOfSight(this.level(), centerPos, targetCenter, true)) {
                  target.hurt(damageSource, tickDamage);
               }
            }
         }
      }
   }

   private DamageSource getTreeDamageSource() {
      LivingEntity treeOwner = this.getOwner();
      return (DamageSource)(treeOwner instanceof Player
         ? ((AbstractSpell)TravelopticsSpells.DESCENT_OF_DECAY_SPELL.get()).getDamageSource(this, treeOwner)
         : TravelopticsDamageTypes.causeZaevorathMagicDamage(this, treeOwner));
   }

   private void applyRadiation(LivingEntity target) {
      target.addEffect(new MobEffectInstance(TravelopticsEffects.LESSER_IRRADIATED, 200, 9, false, true, true));
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return true;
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

   public boolean ignoreExplosion() {
      return true;
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("Damage", this.damage);
      tag.putFloat("HpDamage", this.hpDamage);
      tag.putFloat("HorizontalRadius", this.getHorizontalRadius());
      tag.putBoolean("HasDamaged", this.hasDamaged);
      tag.putBoolean("HasSpawnedIndicator", this.hasSpawnedIndicator);
      tag.putBoolean("HasSpawnedImpactEffects", this.hasSpawnedImpactEffects);
      tag.putBoolean("HasSpawnedImpactFrame", this.hasSpawnedImpactFrame);
      tag.putBoolean("IsDissolving", this.isDissolving());
      tag.putFloat("ModelScale", this.getModelScale());
      if (this.ownerUuid != null) {
         tag.putUUID("Owner", this.ownerUuid);
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.damage = tag.getFloat("Damage");
      this.hpDamage = tag.getFloat("HpDamage");
      this.setHorizontalRadius(tag.getFloat("HorizontalRadius"));
      this.hasDamaged = tag.getBoolean("HasDamaged");
      this.hasSpawnedIndicator = tag.getBoolean("HasSpawnedIndicator");
      this.hasSpawnedImpactEffects = tag.getBoolean("HasSpawnedImpactEffects");
      this.hasSpawnedImpactFrame = tag.getBoolean("HasSpawnedImpactFrame");
      if (tag.contains("IsDissolving")) {
         this.setDissolving(tag.getBoolean("IsDissolving"));
      }

      if (tag.contains("ModelScale")) {
         this.setModelScale(tag.getFloat("ModelScale"));
      }

      if (tag.hasUUID("Owner")) {
         this.ownerUuid = tag.getUUID("Owner");
      }
   }

   private PlayState animationPredicate(AnimationState<RadioactiveTreeEntity> state) {
      state.getController().setAnimation(FALL_TREE_ANIM);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "tree_controller", 0, this::animationPredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
