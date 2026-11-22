package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_beam;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_field.CatalyticFieldEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.github.L_Ender.cataclysm.client.tool.ControlledAnimation;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class CatalyticBeamEntity extends Entity implements IZaevorathDiscardable {
   public static final double RADIUS = 50.0;
   public LivingEntity caster;
   public double endPosX;
   public double endPosY;
   public double endPosZ;
   public double collidePosX;
   public double collidePosY;
   public double collidePosZ;
   public double prevCollidePosX;
   public double prevCollidePosY;
   public double prevCollidePosZ;
   public float renderYaw;
   public float renderPitch;
   public ControlledAnimation appear = new ControlledAnimation(3);
   public boolean on = true;
   private boolean fieldSpawned = false;
   public Direction blockSide = null;
   private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> PITCH = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> CASTER = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> BEAMDIRECTION = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HIT_COUNT = SynchedEntityData.defineId(CatalyticBeamEntity.class, EntityDataSerializers.INT);
   public float prevYaw;
   public float prevPitch;
   @OnlyIn(Dist.CLIENT)
   private Vec3[] attractorPos;

   public CatalyticBeamEntity(EntityType<CatalyticBeamEntity> type, Level world) {
      super(type, world);
      this.noCulling = true;
      if (world.isClientSide) {
         this.attractorPos = new Vec3[]{new Vec3(0.0, 0.0, 0.0)};
      }
   }

   public CatalyticBeamEntity(
      EntityType<? extends CatalyticBeamEntity> type,
      Level world,
      LivingEntity caster,
      double x,
      double y,
      double z,
      float yaw,
      float pitch,
      int duration,
      float direction,
      float damage,
      float Hpdamage,
      int element
   ) {
      this((EntityType<CatalyticBeamEntity>)(EntityType<?>)type, world);
      this.caster = caster;
      this.setYaw(yaw);
      this.setPitch(pitch);
      this.setDuration(duration);
      this.setBeamDirection(direction);
      this.setDamage(damage);
      this.setHpDamage(Hpdamage);
      this.setElement(element);
      this.setPos(x, y, z);
      this.calculateEndPos();
      if (!world.isClientSide) {
         this.setCasterID(caster.getId());
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(YAW, 0.0F);
      builder.define(PITCH, 0.0F);
      builder.define(DURATION, 0);
      builder.define(CASTER, -1);
      builder.define(BEAMDIRECTION, 90.0F);
      builder.define(DAMAGE, 0.0F);
      builder.define(HPDAMAGE, 0.0F);
      builder.define(ELEMENT, 0);
      builder.define(HIT_COUNT, 0);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.setYaw(compound.getFloat("Yaw"));
      this.setPitch(compound.getFloat("Pitch"));
      this.setDuration(compound.getInt("Duration"));
      this.setBeamDirection(compound.getFloat("BeamDirection"));
      this.setDamage(compound.getFloat("damage"));
      this.setHpDamage(compound.getFloat("Hpdamage"));
      this.setElement(compound.getInt("element"));
      this.setHitCount(compound.getInt("HitCount"));
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putFloat("Yaw", this.getYaw());
      compound.putFloat("Pitch", this.getPitch());
      compound.putInt("Duration", this.getDuration());
      compound.putFloat("BeamDirection", this.getBeamDirection());
      compound.putFloat("damage", this.getDamage());
      compound.putFloat("Hpdamage", this.getHpDamage());
      compound.putInt("element", this.getElement());
      compound.putInt("HitCount", this.getHitCount());
   }

   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   public void tick() {
      super.tick();
      this.prevCollidePosX = this.collidePosX;
      this.prevCollidePosY = this.collidePosY;
      this.prevCollidePosZ = this.collidePosZ;
      this.prevYaw = this.renderYaw;
      this.prevPitch = this.renderPitch;
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (this.tickCount == 1 && this.level().isClientSide) {
         this.caster = (LivingEntity)this.level().getEntity(this.getCasterID());
      }

      if (!this.level().isClientSide && (this.caster instanceof ZaevorathBossEntity || this.caster instanceof Player)) {
         this.updateWithCaster();
      }

      if (this.caster != null) {
         this.renderYaw = (float)((double)(this.caster.yHeadRot + this.getBeamDirection()) * Math.PI / 180.0);
         this.renderPitch = (float)((double)(-this.caster.getXRot()) * Math.PI / 180.0);
      }

      if (!this.on && this.appear.getTimer() == 0) {
         this.discard();
      }

      if (this.on && this.tickCount > 20) {
         this.appear.increaseTimer();
      } else {
         this.appear.decreaseTimer();
      }

      if (this.caster != null && !this.caster.isAlive()) {
         this.discard();
      }

      if (this.tickCount > 10) {
         this.calculateEndPos();
         this.raytraceEntities(this.level(), new Vec3(this.getX(), this.getY(), this.getZ()), new Vec3(this.endPosX, this.endPosY, this.endPosZ));
         if (this.level().isClientSide) {
            this.spawnChargingTrailParticles(5);
         }
      }

      if (this.tickCount > 20) {
         if (this.tickCount == 21 && this.caster instanceof Player) {
            SoundEvent castSound = switch (this.getElement()) {
               case 1 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BEAM_NOROAR_FIRE.get();
               case 2 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BEAM_NOROAR_AQUA.get();
               default -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BEAM_NOROAR_NATURE.get();
            };
            this.level().playSound(null, this, castSound, SoundSource.PLAYERS, 1.0F, 1.0F);
         }

         List<LivingEntity> hit = this.raytraceEntities(
               this.level(), new Vec3(this.getX(), this.getY(), this.getZ()), new Vec3(this.endPosX, this.endPosY, this.endPosZ)
            )
            .entities;
         if (this.blockSide != null) {
            this.spawnExplosionParticles();
         }

         if (!this.level().isClientSide) {
            for (LivingEntity target : hit) {
               if (this.caster != null && !this.caster.isAlliedTo(target) && target != this.caster) {
                  float baseDamage = this.getDamage();
                  float hpDamage = target.getMaxHealth() * this.getHpDamage();
                  float totalDamage = baseDamage + hpDamage;
                  boolean flag = target.hurt(this.getBeamDamageSource(), totalDamage);
                  if (flag) {
                     this.setHitCount(this.getHitCount() + 1);
                     switch (this.getElement()) {
                        case 0:
                           MobEffectInstance irradiatedInstance = target.getEffect(TravelopticsEffects.LESSER_IRRADIATED);
                           int irradiatedAmp = 0;
                           if (irradiatedInstance != null) {
                              irradiatedAmp = Math.min(irradiatedInstance.getAmplifier() + 1, 4);
                              target.removeEffectNoUpdate(TravelopticsEffects.LESSER_IRRADIATED);
                           }

                           target.addEffect(new MobEffectInstance(TravelopticsEffects.LESSER_IRRADIATED, 600, irradiatedAmp, false, true, true));
                           break;
                        case 1:
                           target.igniteForSeconds(3);
                           MobEffectInstance rendInstance = target.getEffect(MobEffectRegistry.REND);
                           int rendAmp = 0;
                           if (rendInstance != null) {
                              rendAmp = Math.min(rendInstance.getAmplifier() + 1, 9);
                              target.removeEffectNoUpdate(MobEffectRegistry.REND);
                           }

                           target.addEffect(new MobEffectInstance(MobEffectRegistry.REND, 300, rendAmp, false, true, true));
                           break;
                        case 2:
                           target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true, true));
                           if (this.caster instanceof Player) {
                              MobEffectInstance wetInstance = target.getEffect(TravelopticsEffects.WET);
                              int wetAmp = 0;
                              if (wetInstance != null) {
                                 wetAmp = Math.min(wetInstance.getAmplifier() + 1, 4);
                                 target.removeEffectNoUpdate(TravelopticsEffects.WET);
                              }

                              target.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 200, wetAmp, false, true, true));
                           } else {
                              MobEffectInstance manaWitherInstance = target.getEffect(TravelopticsEffects.MANA_WITHER);
                              int manaWitherAmp = 0;
                              if (manaWitherInstance != null) {
                                 manaWitherAmp = Math.min(manaWitherInstance.getAmplifier() + 1, 9);
                                 target.removeEffectNoUpdate(TravelopticsEffects.MANA_WITHER);
                              }

                              target.addEffect(new MobEffectInstance(TravelopticsEffects.MANA_WITHER, 300, manaWitherAmp, false, true, true));
                           }
                     }
                  }
               }
            }
         }
      }

      if (this.tickCount - 20 > this.getDuration()) {
         if (!this.level().isClientSide && !this.fieldSpawned) {
            this.spawnCatalyticField();
            this.fieldSpawned = true;
         }

         this.on = false;
      }
   }

   private DamageSource getBeamDamageSource() {
      if (this.caster instanceof Player) {
         return switch (this.getElement()) {
            case 1 -> ((AbstractSpell)TravelopticsSpells.CATALYTIC_BLAST_FIRE.get()).getDamageSource(this, this.caster);
            case 2 -> ((AbstractSpell)TravelopticsSpells.CATALYTIC_BLAST_AQUA.get()).getDamageSource(this, this.caster);
            default -> ((AbstractSpell)TravelopticsSpells.CATALYTIC_BLAST_NATURE.get()).getDamageSource(this, this.caster);
         };
      } else {
         return TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.caster);
      }
   }

   private void spawnCatalyticField() {
      if (!this.level().isClientSide) {
         Vec3 spawnPos = new Vec3(this.collidePosX, this.collidePosY, this.collidePosZ);
         CatalyticFieldEntity field = new CatalyticFieldEntity(this.level());
         field.setOwner(this.caster);
         field.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
         boolean playerOwned = this.caster instanceof Player;
         float hitMultiplier = playerOwned ? 1.0F + (float)this.getHitCount() * 0.25F : 3.0F * (float)Math.max(1, this.getHitCount());
         field.setDamage(this.getDamage() * hitMultiplier);
         field.setHpDamage(this.getHpDamage() * hitMultiplier);
         field.setRadius(playerOwned ? 7.5F : 12.0F);
         field.setElement(this.getElement());
         this.level().addFreshEntity(field);
      }
   }

   private void spawnChargingTrailParticles(int amount) {
      if (this.level().isClientSide) {
         float[] color = this.getElementColor();
         Vec3 beamStart = new Vec3(this.getX(), this.getY(), this.getZ());
         Vec3 beamEnd = new Vec3(this.collidePosX, this.collidePosY, this.collidePosZ);
         Vec3 beamDirection = beamEnd.subtract(beamStart).normalize();
         double beamLength = beamStart.distanceTo(beamEnd);
         Vec3 perpendicular1;
         if (Math.abs(beamDirection.y) < 0.9) {
            perpendicular1 = beamDirection.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
         } else {
            perpendicular1 = beamDirection.cross(new Vec3(1.0, 0.0, 0.0)).normalize();
         }

         Vec3 perpendicular2 = beamDirection.cross(perpendicular1).normalize();

         for (int i = 0; i < amount; i++) {
            double cylinderRadius = 1.65;
            double angle = (double)(this.random.nextFloat() * 2.0F) * Math.PI;
            double radiusOffset = Math.sqrt((double)this.random.nextFloat()) * cylinderRadius;
            double offsetX = Math.cos(angle) * radiusOffset;
            double offsetZ = Math.sin(angle) * radiusOffset;
            Vec3 cylinderOffset = perpendicular1.scale(offsetX).add(perpendicular2.scale(offsetZ));
            double distanceAlongBeam = this.random.nextDouble() * beamLength * 0.3;
            Vec3 spawnPos = beamStart.add(beamDirection.scale(distanceAlongBeam)).add(cylinderOffset);
            double endCylinderRadius = 1.65;
            double endAngle = (double)(this.random.nextFloat() * 2.0F) * Math.PI;
            double endRadiusOffset = Math.sqrt((double)this.random.nextFloat()) * endCylinderRadius;
            double endOffsetX = Math.cos(endAngle) * endRadiusOffset;
            double endOffsetZ = Math.sin(endAngle) * endRadiusOffset;
            Vec3 endCylinderOffset = perpendicular1.scale(endOffsetX).add(perpendicular2.scale(endOffsetZ));
            Vec3 targetPos = beamEnd.add(endCylinderOffset);
            Vec3 offsetBack = beamDirection.scale(-0.5);
            targetPos = targetPos.add(offsetBack);
            this.level()
               .addParticle(
                  new ChargingTrailParticleOptions(color[0], color[1], color[2], 10, true, false),
                  spawnPos.x,
                  spawnPos.y,
                  spawnPos.z,
                  targetPos.x,
                  targetPos.y,
                  targetPos.z
               );
         }
      }
   }

   private void spawnExplosionParticles() {
      float[] color = this.getElementColor();
      int[] rgbInt = new int[]{(int)(color[0] * 255.0F), (int)(color[1] * 255.0F), (int)(color[2] * 255.0F)};
      int splashCount = 1 + this.random.nextInt(1);
      switch (this.getElement()) {
         case 0:
            for (int i = 0; i < 6; i++) {
               double spread = 0.6;
               double px = this.collidePosX + (this.random.nextDouble() - 0.5) * spread;
               double py = this.collidePosY + this.random.nextDouble() * 0.2;
               double pz = this.collidePosZ + (this.random.nextDouble() - 0.5) * spread;
               double vx = (this.random.nextDouble() - 0.5) * 0.2;
               double vy = this.random.nextDouble() * 0.25 + 0.1;
               double vz = (this.random.nextDouble() - 0.5) * 0.2;
               this.level().addParticle((ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), px, py, pz, vx, vy, vz);
            }

            for (int i = 0; i < 8; i++) {
               float angle = (float)((double)i * Math.PI / 2.0 + (double)this.random.nextFloat() * 0.5);
               double vx = Math.cos((double)angle) * 0.3;
               double vz = Math.sin((double)angle) * 0.3;
               this.level()
                  .addParticle(
                     (ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(),
                     this.collidePosX,
                     this.collidePosY + 0.1,
                     this.collidePosZ,
                     vx,
                     0.15,
                     vz
                  );
            }

            for (int i = 0; i < splashCount; i++) {
               float angle = (float)((double)(this.random.nextFloat() * 2.0F) * Math.PI);
               float velocity = 0.8F + this.random.nextFloat() * 0.6F;
               double d0 = this.collidePosX;
               double d1 = this.collidePosY + 0.1;
               double d2 = this.collidePosZ;
               double extraX = d0 + (double)(velocity * Mth.cos(angle));
               double extraY = d1 + 0.6F + (double)(this.random.nextFloat() * 0.75F);
               double extraZ = d2 + (double)(velocity * Mth.sin(angle));
               this.level()
                  .addParticle(
                     new NotSpinTrailParticleOptions(color[0], color[1], color[2], 0.032F, 0.5F, 0.75F, 0.0, 60 + this.random.nextInt(30)),
                     d0,
                     d1,
                     d2,
                     extraX,
                     extraY,
                     extraZ
                  );
            }
            break;
         case 1:
            for (int i = 0; i < 6; i++) {
               double spread = 0.6;
               double px = this.collidePosX + (this.random.nextDouble() - 0.5) * spread;
               double py = this.collidePosY + this.random.nextDouble() * 0.2;
               double pz = this.collidePosZ + (this.random.nextDouble() - 0.5) * spread;
               double vx = (this.random.nextDouble() - 0.5) * 0.2;
               double vy = this.random.nextDouble() * 0.25 + 0.1;
               double vz = (this.random.nextDouble() - 0.5) * 0.2;
               this.level().addParticle(ParticleHelper.EMBERS, px, py, pz, vx, vy, vz);
            }

            for (int i = 0; i < 8; i++) {
               float angle = (float)((double)i * Math.PI / 2.0 + (double)this.random.nextFloat() * 0.5);
               double vx = Math.cos((double)angle) * 0.3;
               double vz = Math.sin((double)angle) * 0.3;
               this.level().addParticle(ParticleHelper.EMBERS, this.collidePosX, this.collidePosY + 0.1, this.collidePosZ, vx, 0.15, vz);
            }

            for (int i = 0; i < 3; i++) {
               float velocity = 1.5F;
               float yaw = (float)((double)(this.random.nextFloat() * 2.0F) * Math.PI);
               float motionY = this.random.nextFloat() * 0.15F;
               float motionX = 1.5F * Mth.cos(yaw);
               float motionZ = 1.5F * Mth.sin(yaw);
               this.level()
                  .addParticle(
                     new LightningParticleOptions(rgbInt[0], rgbInt[1], rgbInt[2]),
                     this.collidePosX,
                     this.collidePosY + 0.1,
                     this.collidePosZ,
                     (double)motionX,
                     (double)motionY,
                     (double)motionZ
                  );
            }
            break;
         case 2:
            for (int i = 0; i < 6; i++) {
               double spread = 0.6;
               double px = this.collidePosX + (this.random.nextDouble() - 0.5) * spread;
               double py = this.collidePosY + this.random.nextDouble() * 0.2;
               double pz = this.collidePosZ + (this.random.nextDouble() - 0.5) * spread;
               double vx = (this.random.nextDouble() - 0.5) * 0.2;
               double vy = this.random.nextDouble() * 0.25 + 0.1;
               double vz = (this.random.nextDouble() - 0.5) * 0.2;
               this.level().addParticle((ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), px, py, pz, vx, vy, vz);
            }

            for (int i = 0; i < 8; i++) {
               float angle = (float)((double)i * Math.PI / 2.0 + (double)this.random.nextFloat() * 0.5);
               double vx = Math.cos((double)angle) * 0.3;
               double vz = Math.sin((double)angle) * 0.3;
               this.level()
                  .addParticle(
                     (ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(),
                     this.collidePosX,
                     this.collidePosY + 0.1,
                     this.collidePosZ,
                     vx,
                     0.15,
                     vz
                  );
            }

            for (int i = 0; i < splashCount; i++) {
               float angle = (float)((double)(this.random.nextFloat() * 2.0F) * Math.PI);
               float velocity = 0.8F + this.random.nextFloat() * 0.6F;
               double d0 = this.collidePosX;
               double d1 = this.collidePosY + 0.1;
               double d2 = this.collidePosZ;
               double extraX = d0 + (double)(velocity * Mth.cos(angle));
               double extraY = d1 + 0.6F + (double)(this.random.nextFloat() * 0.75F);
               double extraZ = d2 + (double)(velocity * Mth.sin(angle));
               this.level()
                  .addParticle(
                     new NotSpinTrailParticleOptions(color[0], color[1], color[2], 0.032F, 0.5F, 0.75F, 0.0, 60 + this.random.nextInt(30)),
                     d0,
                     d1,
                     d2,
                     extraX,
                     extraY,
                     extraZ
                  );
            }
      }
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public float getHpDamage() {
      return (Float)this.entityData.get(HPDAMAGE);
   }

   public void setHpDamage(float damage) {
      this.entityData.set(HPDAMAGE, damage);
   }

   public float getYaw() {
      return (Float)this.entityData.get(YAW);
   }

   public void setYaw(float yaw) {
      this.entityData.set(YAW, yaw);
   }

   public float getPitch() {
      return (Float)this.entityData.get(PITCH);
   }

   public void setPitch(float pitch) {
      this.entityData.set(PITCH, pitch);
   }

   public int getDuration() {
      return (Integer)this.entityData.get(DURATION);
   }

   public void setDuration(int duration) {
      this.entityData.set(DURATION, duration);
   }

   public float getBeamDirection() {
      return (Float)this.entityData.get(BEAMDIRECTION);
   }

   public void setBeamDirection(float beamDirection) {
      this.entityData.set(BEAMDIRECTION, beamDirection);
   }

   public int getCasterID() {
      return (Integer)this.entityData.get(CASTER);
   }

   public void setCasterID(int id) {
      this.entityData.set(CASTER, id);
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
   }

   public int getHitCount() {
      return (Integer)this.entityData.get(HIT_COUNT);
   }

   public void setHitCount(int count) {
      this.entityData.set(HIT_COUNT, count);
   }

   private void calculateEndPos() {
      if (this.level().isClientSide()) {
         this.endPosX = this.getX() + 50.0 * Math.cos((double)this.renderYaw) * Math.cos((double)this.renderPitch);
         this.endPosZ = this.getZ() + 50.0 * Math.sin((double)this.renderYaw) * Math.cos((double)this.renderPitch);
         this.endPosY = this.getY() + 50.0 * Math.sin((double)this.renderPitch);
      } else {
         this.endPosX = this.getX() + 50.0 * Math.cos((double)this.getYaw()) * Math.cos((double)this.getPitch());
         this.endPosZ = this.getZ() + 50.0 * Math.sin((double)this.getYaw()) * Math.cos((double)this.getPitch());
         this.endPosY = this.getY() + 50.0 * Math.sin((double)this.getPitch());
      }
   }

   public CatalyticBeamEntity.LaserbeamHitResult raytraceEntities(Level world, Vec3 from, Vec3 to) {
      CatalyticBeamEntity.LaserbeamHitResult result = new CatalyticBeamEntity.LaserbeamHitResult();
      result.setBlockHit(world.clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, this)));
      if (result.blockHit != null) {
         Vec3 hitVec = result.blockHit.getLocation();
         this.collidePosX = hitVec.x;
         this.collidePosY = hitVec.y;
         this.collidePosZ = hitVec.z;
         this.blockSide = result.blockHit.getDirection();
      } else {
         this.collidePosX = this.endPosX;
         this.collidePosY = this.endPosY;
         this.collidePosZ = this.endPosZ;
         this.blockSide = null;
      }

      for (LivingEntity entity : world.getEntitiesOfClass(
         LivingEntity.class,
         new AABB(
               Math.min(this.getX(), this.collidePosX),
               Math.min(this.getY(), this.collidePosY),
               Math.min(this.getZ(), this.collidePosZ),
               Math.max(this.getX(), this.collidePosX),
               Math.max(this.getY(), this.collidePosY),
               Math.max(this.getZ(), this.collidePosZ)
            )
            .inflate(2.0, 2.0, 2.0)
      )) {
         if (entity != this.caster) {
            float pad = entity.getPickRadius() + 0.5F;
            AABB aabb = entity.getBoundingBox().inflate((double)pad, (double)pad, (double)pad);
            Optional<Vec3> hit = aabb.clip(from, to);
            if (aabb.contains(from)) {
               result.addEntityHit(entity);
            } else if (hit.isPresent()) {
               result.addEntityHit(entity);
            }
         }
      }

      return result;
   }

   public void push(Entity entityIn) {
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean shouldRender(double p_37588_, double p_37589_, double p_37590_) {
      return true;
   }

   public boolean shouldRenderAtSqrDistance(double p_36837_) {
      double d0 = this.getBoundingBox().getSize() * 10.0;
      if (Double.isNaN(d0)) {
         d0 = 4.0;
      }

      d0 *= 64.0;
      return p_36837_ < d0 * d0;
   }

   private void updateWithCaster() {
      this.setYaw((float)((double)(this.caster.yHeadRot + 90.0F) * Math.PI / 180.0));
      this.setPitch((float)((double)(-this.caster.getXRot()) * Math.PI / 180.0));
      double eyeOffset = 0.06;
      this.setPos(this.caster.getX(), this.caster.getY() + (double)this.caster.getEyeHeight() - eyeOffset, this.caster.getZ());
   }

   private float[] getElementColor() {
      return switch (this.getElement()) {
         case 1 -> new float[]{1.0F, 0.53F, 0.11F};
         case 2 -> new float[]{0.46F, 0.83F, 0.96F};
         default -> new float[]{0.55F, 1.0F, 0.03F};
      };
   }

   public static class LaserbeamHitResult {
      private BlockHitResult blockHit;
      private final List<LivingEntity> entities = new ArrayList<>();

      public BlockHitResult getBlockHit() {
         return this.blockHit;
      }

      public void setBlockHit(HitResult rayTraceResult) {
         if (rayTraceResult.getType() == Type.BLOCK) {
            this.blockHit = (BlockHitResult)rayTraceResult;
         }
      }

      public void addEntityHit(LivingEntity entity) {
         this.entities.add(entity);
      }
   }
}
