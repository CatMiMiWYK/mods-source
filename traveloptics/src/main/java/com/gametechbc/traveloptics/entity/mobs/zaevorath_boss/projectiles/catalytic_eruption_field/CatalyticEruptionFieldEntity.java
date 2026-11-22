package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_field;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CatalyticEruptionFieldEntity extends Entity implements IZaevorathDiscardable {
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> WARMUP_TIME = SynchedEntityData.defineId(
      CatalyticEruptionFieldEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> PLAY_POST_PROCESS = SynchedEntityData.defineId(
      CatalyticEruptionFieldEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> HAS_LINK = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> LINK_X = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> LINK_Y = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> LINK_Z = SynchedEntityData.defineId(CatalyticEruptionFieldEntity.class, EntityDataSerializers.FLOAT);
   private static final int DAMAGE_INTERVAL = 5;
   private static final double PARTICLE_SPREAD = 0.75;
   private static final float POST_PROCESS_RADIUS = 24.0F;
   private static final int FLASH_LEAD_TICKS = 10;
   private LivingEntity owner;
   private UUID ownerUuid;
   private boolean blasted = false;

   public CatalyticEruptionFieldEntity(EntityType<CatalyticEruptionFieldEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public CatalyticEruptionFieldEntity(
      Level level,
      double x,
      double y,
      double z,
      @Nullable LivingEntity owner,
      float totalDamage,
      float hpDamage,
      int warmupTime,
      int duration,
      int element,
      boolean playPostProcess
   ) {
      this(TravelopticsEntities.CATALYTIC_ERUPTION_FIELD.get(), level);
      this.setPos(x, y, z);
      this.setOwner(owner);
      this.setDamage(totalDamage);
      this.setHpDamage(hpDamage);
      this.setWarmupTime(warmupTime);
      this.setDuration(duration);
      this.setElement(element);
      this.setPlayPostProcess(playPostProcess);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DAMAGE, 10.0F);
      builder.define(HPDAMAGE, 0.0F);
      builder.define(WARMUP_TIME, 20);
      builder.define(DURATION, 20);
      builder.define(ELEMENT, 0);
      builder.define(PLAY_POST_PROCESS, false);
      builder.define(HAS_LINK, false);
      builder.define(LINK_X, 0.0F);
      builder.define(LINK_Y, 0.0F);
      builder.define(LINK_Z, 0.0F);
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

   public void setHpDamage(float hpDamage) {
      this.entityData.set(HPDAMAGE, hpDamage);
   }

   public int getWarmupTime() {
      return (Integer)this.entityData.get(WARMUP_TIME);
   }

   public void setWarmupTime(int ticks) {
      this.entityData.set(WARMUP_TIME, ticks);
   }

   public int getDuration() {
      return (Integer)this.entityData.get(DURATION);
   }

   public void setDuration(int ticks) {
      this.entityData.set(DURATION, ticks);
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
   }

   public boolean shouldPlayPostProcess() {
      return (Boolean)this.entityData.get(PLAY_POST_PROCESS);
   }

   public void setPlayPostProcess(boolean playPostProcess) {
      this.entityData.set(PLAY_POST_PROCESS, playPostProcess);
   }

   public void setOwner(@Nullable LivingEntity owner) {
      this.owner = owner;
      this.ownerUuid = owner == null ? null : owner.getUUID();
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.owner == null
         && this.ownerUuid != null
         && this.level() instanceof ServerLevel serverLevel
         && serverLevel.getEntity(this.ownerUuid) instanceof LivingEntity livingOwner) {
         this.owner = livingOwner;
      }

      return this.owner;
   }

   private int getBlastTick() {
      return this.getWarmupTime() + this.getDuration();
   }

   private int getDamageInstances() {
      return Math.max(1, (this.getDuration() + 5 - 1) / 5);
   }

   public void tick() {
      super.tick();
      int warmup = this.getWarmupTime();
      int blastTick = this.getBlastTick();
      if (this.level().isClientSide) {
         if (this.tickCount < warmup) {
            this.spawnWarmupParticles();
         } else if (this.tickCount < blastTick) {
            this.spawnActiveParticles();
         } else if (this.tickCount == blastTick) {
            this.spawnBlastParticles();
         }
      }

      if (!this.level().isClientSide) {
         if (this.tickCount >= warmup && this.tickCount < blastTick && (this.tickCount - warmup) % 5 == 0) {
            int instances = this.getDamageInstances();
            this.dealDamage(this.getDamage() / (float)instances, this.getHpDamage() / (float)instances, false);
            if (this.shouldPlayPostProcess()) {
               TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 24.0F, 0.005F, 4, 1, 2, false);
            }
         }

         if (this.tickCount >= blastTick && !this.blasted) {
            this.blasted = true;
            this.dealDamage(this.getDamage(), this.getHpDamage(), true);
            this.playBlastPostProcess();
            this.discard();
         }
      }
   }

   private void dealDamage(float damage, float hpDamage, boolean applyEffects) {
      DamageSource source = this.getOwner() != null ? TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()) : this.damageSources().magic();

      for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())) {
         if (target.isAlive()
            && !target.isInvulnerable()
            && target != this.getOwner()
            && (this.getOwner() == null || !this.getOwner().isAlliedTo(target) && !target.isAlliedTo(this.getOwner()))) {
            float bonusDamag = target.getMaxHealth() * hpDamage;
            target.hurt(source, damage + bonusDamag);
            if (applyEffects) {
               this.applyElementEffects(target);
            }
         }
      }
   }

   private void applyElementEffects(LivingEntity target) {
      switch (this.getElement()) {
         case 0:
            target.addEffect(new MobEffectInstance(TravelopticsEffects.LESSER_IRRADIATED, 600, 2, false, true, true));
            break;
         case 1:
            target.igniteForSeconds(4);
            target.addEffect(new MobEffectInstance(MobEffectRegistry.REND, 300, 4, false, true, true));
            break;
         case 2:
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 0, false, true, true));
            target.addEffect(new MobEffectInstance(TravelopticsEffects.MANA_WITHER, 300, 2, false, true, true));
      }
   }

   private void playBlastPostProcess() {
      if (this.shouldPlayPostProcess()) {
         SoundEvent blastSound = switch (this.getElement()) {
            case 0 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_NATURE.get();
            case 1 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_FIRE.get();
            case 2 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_AQUA.get();
            default -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_FIRE.get();
         };
         this.level().playSound(null, this.getX(), this.getY(), this.getZ(), blastSound, SoundSource.HOSTILE, 3.0F, 1.2F);
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 24.0F, 0.045F, 8, 0, 4, false);
      }
   }

   private float[] getElementRGB() {
      return switch (this.getElement()) {
         case 1 -> new float[]{1.0F, 0.53F, 0.11F};
         case 2 -> new float[]{0.46F, 0.83F, 0.96F};
         default -> new float[]{0.55F, 1.0F, 0.03F};
      };
   }

   private double spreadOffset() {
      return (this.random.nextDouble() - 0.5) * 2.0 * 0.75;
   }

   private void spawnEnergyParticle(double x, double y, double z, double mx, double my, double mz) {
      switch (this.getElement()) {
         case 0:
            this.level().addParticle((ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), x, y, z, mx, my, mz);
            break;
         case 1:
            this.level().addParticle(ParticleHelper.EMBERS, x, y, z, mx, my, mz);
            break;
         case 2:
            this.level().addParticle((ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), x, y, z, mx, my, mz);
      }
   }

   private void spawnSmokeParticle(double x, double y, double z, double mx, double my, double mz, float poofSize) {
      float[] rgb = this.getElementRGB();
      switch (this.getElement()) {
         case 0:
            this.level().addParticle((ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(), x, y, z, mx, my, mz);
            break;
         case 1:
            this.level().addParticle(ParticleHelper.FIERY_SMOKE, x, y, z, mx, my, mz);
            break;
         case 2:
            int rand = this.random.nextInt(30) - 15;
            int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
            int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
            int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
            this.level().addParticle(new CustomPoofParticleOptions(r, g, b, poofSize), x, y, z, mx, my, mz);
      }
   }

   private void spawnWarmupParticles() {
      if (this.tickCount % 2 == 0) {
         double px = this.getX() + this.spreadOffset();
         double py = this.getY() + 0.1;
         double pz = this.getZ() + this.spreadOffset();
         double motionY = 0.04 + this.random.nextDouble() * 0.05;
         this.spawnEnergyParticle(px, py, pz, 0.0, motionY, 0.0);
      }
   }

   private void spawnActiveParticles() {
      double px = this.getX() + this.spreadOffset();
      double py = this.getY() + 0.1;
      double pz = this.getZ() + this.spreadOffset();
      double motionY = 0.35 + this.random.nextDouble() * 0.25;
      this.spawnEnergyParticle(px, py, pz, 0.0, motionY, 0.0);
      if (this.tickCount % 3 == 0) {
         double sx = this.getX() + this.spreadOffset();
         double sy = this.getY() + 0.3 + this.random.nextDouble() * 0.4;
         double sz = this.getZ() + this.spreadOffset();
         double smokeY = 0.18 + this.random.nextDouble() * 0.12;
         this.spawnSmokeParticle(sx, sy, sz, 0.0, smokeY, 0.0, 0.1F);
      }
   }

   private void spawnBlastParticles() {
      float[] rgb = this.getElementRGB();

      for (int i = 0; i < 18; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double dist = this.random.nextDouble() * 0.75;
         double px = this.getX() + Math.cos(angle) * dist;
         double py = this.getY() + 0.1 + this.random.nextDouble() * 0.3;
         double pz = this.getZ() + Math.sin(angle) * dist;
         double mx = Math.cos(angle) * (0.35 + this.random.nextDouble() * 0.45);
         double my = 0.9 + this.random.nextDouble() * 0.9;
         double mz = Math.sin(angle) * (0.35 + this.random.nextDouble() * 0.45);
         this.spawnEnergyParticle(px, py, pz, mx, my, mz);
      }

      for (int i = 0; i < 14; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double dist = this.random.nextDouble() * 0.75 * 1.2;
         double sx = this.getX() + Math.cos(angle) * dist;
         double sy = this.getY() + 0.2 + this.random.nextDouble() * 0.8;
         double sz = this.getZ() + Math.sin(angle) * dist;
         double mx = Math.cos(angle) * (0.45 + this.random.nextDouble() * 0.5);
         double my = 0.5 + this.random.nextDouble() * 0.6;
         double mz = Math.sin(angle) * (0.45 + this.random.nextDouble() * 0.5);
         this.spawnSmokeParticle(sx, sy, sz, mx, my, mz, 0.22F);
      }

      for (int i = 0; i < 8; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double px = this.getX() + Math.cos(angle) * 0.75;
         double py = this.getY() + 0.15;
         double pz = this.getZ() + Math.sin(angle) * 0.75;
         double mx = Math.cos(angle) * (0.7 + this.random.nextDouble() * 0.5);
         double mz = Math.sin(angle) * (0.7 + this.random.nextDouble() * 0.5);
         this.spawnEnergyParticle(px, py, pz, mx, 0.15 + this.random.nextDouble() * 0.2, mz);
      }

      if (this.getElement() == 1) {
         for (int i = 0; i < 5; i++) {
            double px = this.getX() + this.spreadOffset();
            double pz = this.getZ() + this.spreadOffset();
            this.level().addParticle(ParticleTypes.LAVA, px, this.getY() + 0.05, pz, 0.0, 0.6 + this.random.nextDouble() * 0.6, 0.0);
         }
      } else {
         for (int i = 0; i < 2; i++) {
            float angle = (float)((double)(this.random.nextFloat() * 2.0F) * Math.PI);
            float velocity = 1.0F + this.random.nextFloat() * 0.9F;
            double d0 = this.getX();
            double d1 = this.getY() + 0.1;
            double d2 = this.getZ();
            double extraX = d0 + (double)velocity * Math.cos((double)angle);
            double extraY = d1 + 1.0 + (double)(this.random.nextFloat() * 1.2F);
            double extraZ = d2 + (double)velocity * Math.sin((double)angle);
            this.level()
               .addParticle(
                  new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.038F, 0.6F, 0.75F, 0.0, 50 + this.random.nextInt(30)),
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

   public boolean hasLink() {
      return (Boolean)this.entityData.get(HAS_LINK);
   }

   public Vec3 getLinkPosition() {
      return new Vec3(
         (double)((Float)this.entityData.get(LINK_X)).floatValue(),
         (double)((Float)this.entityData.get(LINK_Y)).floatValue(),
         (double)((Float)this.entityData.get(LINK_Z)).floatValue()
      );
   }

   public void setLinkPosition(Vec3 pos) {
      this.entityData.set(HAS_LINK, true);
      this.entityData.set(LINK_X, (float)pos.x);
      this.entityData.set(LINK_Y, (float)pos.y);
      this.entityData.set(LINK_Z, (float)pos.z);
   }

   public float[] getElementRGBPublic() {
      return this.getElementRGB();
   }

   public float getLinkIntensity(float partialTicks) {
      float age = (float)this.tickCount + partialTicks;
      int warmup = this.getWarmupTime();
      int blastTick = this.getBlastTick();
      if (age >= (float)blastTick) {
         return 0.0F;
      } else if (age < (float)warmup) {
         return Mth.clamp(age / Math.max(1.0F, (float)warmup), 0.0F, 1.0F) * 0.45F;
      } else {
         float activeProgress = (age - (float)warmup) / Math.max(1.0F, (float)this.getDuration());
         return 0.45F + 0.55F * Mth.clamp(activeProgress * 2.0F, 0.0F, 1.0F);
      }
   }

   public float getFlashPulse(float partialTicks) {
      float age = (float)this.tickCount + partialTicks;
      int blastTick = this.getBlastTick();
      float flashStart = (float)(blastTick - 10);
      if (!(age < flashStart) && !(age >= (float)blastTick)) {
         float flashProgress = (age - flashStart) / 10.0F;
         return (float)Math.abs(Math.sin((double)flashProgress * Math.PI * 4.0));
      } else {
         return 0.0F;
      }
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 16384.0;
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean ignoreExplosion() {
      return true;
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("Damage", this.getDamage());
      tag.putFloat("HpDamage", this.getHpDamage());
      tag.putInt("WarmupTime", this.getWarmupTime());
      tag.putInt("Duration", this.getDuration());
      tag.putInt("Element", this.getElement());
      tag.putBoolean("PlayPostProcess", this.shouldPlayPostProcess());
      tag.putBoolean("Blasted", this.blasted);
      if (this.ownerUuid != null) {
         tag.putUUID("Owner", this.ownerUuid);
      }

      tag.putBoolean("HasLink", this.hasLink());
      if (this.hasLink()) {
         Vec3 linkPos = this.getLinkPosition();
         tag.putDouble("LinkX", linkPos.x);
         tag.putDouble("LinkY", linkPos.y);
         tag.putDouble("LinkZ", linkPos.z);
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setDamage(tag.getFloat("Damage"));
      this.setHpDamage(tag.getFloat("HpDamage"));
      this.setWarmupTime(tag.getInt("WarmupTime"));
      this.setDuration(tag.getInt("Duration"));
      this.setElement(tag.getInt("Element"));
      this.setPlayPostProcess(tag.getBoolean("PlayPostProcess"));
      this.blasted = tag.getBoolean("Blasted");
      if (tag.hasUUID("Owner")) {
         this.ownerUuid = tag.getUUID("Owner");
      }

      if (tag.getBoolean("HasLink")) {
         this.setLinkPosition(new Vec3(tag.getDouble("LinkX"), tag.getDouble("LinkY"), tag.getDouble("LinkZ")));
      }
   }
}
