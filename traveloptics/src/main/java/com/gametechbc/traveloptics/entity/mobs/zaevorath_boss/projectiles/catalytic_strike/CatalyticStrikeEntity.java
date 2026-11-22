package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_strike;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.UUID;
import javax.annotation.Nonnull;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class CatalyticStrikeEntity extends Entity implements AntiMagicSusceptible, IZaevorathDiscardable {
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticStrikeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> BASE_AMPLIFIER = SynchedEntityData.defineId(CatalyticStrikeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(CatalyticStrikeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(CatalyticStrikeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(CatalyticStrikeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(CatalyticStrikeEntity.class, EntityDataSerializers.FLOAT);
   public static final int WARMUP_TIME = 15;
   @Nullable
   private UUID ownerUUID;
   @Nullable
   private LivingEntity cachedOwner;
   private boolean indicatorSpawned = false;
   private boolean hasDealtDamage = false;

   public CatalyticStrikeEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.noPhysics = true;
      this.blocksBuilding = false;
      this.noCulling = true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(ELEMENT, 0);
      builder.define(BASE_AMPLIFIER, 0);
      builder.define(DAMAGE, 10.0F);
      builder.define(WIDTH, 2.5F);
      builder.define(HEIGHT, 250.0F);
      builder.define(HP_DAMAGE, 0.0F);
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putInt("Element", this.getElement());
      compound.putInt("BaseAmplifier", this.getBaseAmplifier());
      compound.putFloat("Damage", this.getDamage());
      compound.putFloat("Width", this.getWidth());
      compound.putFloat("Height", this.getHeight());
      compound.putFloat("HpDamage", this.getHpDamage());
      compound.putInt("Age", this.tickCount);
      compound.putBoolean("HasDealtDamage", this.hasDealtDamage);
      if (this.ownerUUID != null) {
         compound.putUUID("Owner", this.ownerUUID);
      }
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      if (compound.contains("Element")) {
         this.setElement(compound.getInt("Element"));
      }

      if (compound.contains("BaseAmplifier")) {
         this.setBaseAmplifier(compound.getInt("BaseAmplifier"));
      }

      if (compound.contains("Damage")) {
         this.setDamage(compound.getFloat("Damage"));
      }

      if (compound.contains("Width")) {
         this.setWidth(compound.getFloat("Width"));
      }

      if (compound.contains("Height")) {
         this.setHeight(compound.getFloat("Height"));
      }

      if (compound.contains("HpDamage")) {
         this.setHpDamage(compound.getFloat("HpDamage"));
      }

      if (compound.contains("Age")) {
         this.tickCount = compound.getInt("Age");
      }

      if (compound.contains("HasDealtDamage")) {
         this.hasDealtDamage = compound.getBoolean("HasDealtDamage");
      }

      if (compound.hasUUID("Owner")) {
         this.ownerUUID = compound.getUUID("Owner");
      }
   }

   public void tick() {
      super.tick();
      this.setOldPosAndRot();
      if (this.tickCount == 1 && !this.level().isClientSide && !this.indicatorSpawned) {
         AttackIndicatorRadiusEntity indicatorRadius = AttackIndicatorRadiusEntity.createIndicator(
            this.level(), this.getX(), this.getY(), this.getZ(), this, this.getWidth(), 15, this.getElementHexColor()
         );
         indicatorRadius.setFading(true, true);
         this.indicatorSpawned = true;
      }

      if (this.tickCount == 15 && !this.hasDealtDamage && !this.level().isClientSide) {
         this.checkHits();
         this.spawnImpactEffects();
         this.hasDealtDamage = true;
      }

      if (this.tickCount > 18) {
         this.discard();
      }
   }

   private void checkHits() {
      if (!this.level().isClientSide) {
         float width = this.getWidth();
         float height = this.getHeight();
         AABB hitBox = new AABB(
            this.getX() - (double)width,
            this.getY(),
            this.getZ() - (double)width,
            this.getX() + (double)width,
            this.getY() + (double)height,
            this.getZ() + (double)width
         );

         for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, hitBox)) {
            if (this.canHitEntity(target)) {
               double horizontalDistSqr = Math.pow(target.getX() - this.getX(), 2.0) + Math.pow(target.getZ() - this.getZ(), 2.0);
               double radiusSqr = (double)(width * width);
               double verticalDist = target.getY() - this.getY();
               if (horizontalDistSqr <= radiusSqr && verticalDist >= 0.0 && verticalDist <= (double)height) {
                  this.applyEffect(target);
               }
            }
         }
      }
   }

   protected boolean canHitEntity(LivingEntity target) {
      LivingEntity owner = this.getOwner();
      return owner == null ? true : target != owner && !owner.isAlliedTo(target);
   }

   protected void applyEffect(LivingEntity target) {
      LivingEntity owner = this.getOwner();
      DamageSource damageSource;
      if (owner != null) {
         damageSource = TravelopticsDamageTypes.causeZaevorathMagicDamage(this, owner);
      } else {
         damageSource = this.damageSources().magic();
      }

      DamageSources.applyDamage(target, this.computeDamageFor(target), damageSource);
      this.applyElementEffects(target);
   }

   private void applyElementEffects(LivingEntity target) {
      int baseAmp = this.getBaseAmplifier();
      switch (this.getElement()) {
         case 0:
            MobEffectInstance irradiatedInstance = target.getEffect(TravelopticsEffects.LESSER_IRRADIATED);
            int irradiatedAmp = baseAmp;
            if (irradiatedInstance != null) {
               irradiatedAmp = irradiatedInstance.getAmplifier() + 1 + baseAmp;
               target.removeEffectNoUpdate(TravelopticsEffects.LESSER_IRRADIATED);
            }

            target.addEffect(new MobEffectInstance(TravelopticsEffects.LESSER_IRRADIATED, 600, irradiatedAmp, false, true, true));
            break;
         case 1:
            target.igniteForSeconds(3);
            MobEffectInstance rendInstance = target.getEffect(MobEffectRegistry.REND);
            int rendAmp = baseAmp;
            if (rendInstance != null) {
               rendAmp = rendInstance.getAmplifier() + 1 + baseAmp;
               target.removeEffectNoUpdate(MobEffectRegistry.REND);
            }

            target.addEffect(new MobEffectInstance(MobEffectRegistry.REND, 300, rendAmp, false, true, true));
            break;
         case 2:
            MobEffectInstance manaWitherInstance = target.getEffect(TravelopticsEffects.MANA_WITHER);
            int manaWitherAmp = baseAmp;
            if (manaWitherInstance != null) {
               manaWitherAmp = manaWitherInstance.getAmplifier() + 1 + baseAmp;
               target.removeEffectNoUpdate(TravelopticsEffects.MANA_WITHER);
            }

            target.addEffect(new MobEffectInstance(TravelopticsEffects.MANA_WITHER, 300, manaWitherAmp, false, true, true));
      }
   }

   private void spawnImpactEffects() {
      if (this.level() instanceof ServerLevel serverLevel) {
         float var32 = this.getWidth();
         float[] rgb = this.getElementRGB();
         int splashCount = (int)(6.0F + var32);
         int bubbleCount = Math.round(var32 * 7.0F);
         int foamCount = Math.round(var32 * 4.5F);
         int emberCount = Math.round(var32 * 6.0F);
         int lavaCount = Math.round(var32 * 4.5F);
         int smokeCount = Math.round(var32 * 6.0F);
         int burstCount = Math.round(var32 * 2.5F);
         switch (this.getElement()) {
            case 0:
               for (int i = 0; i < splashCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double spawnDistance = (double)var32 * (0.6 + this.random.nextDouble() * 0.3);
                  double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                  double spawnY = this.getY() + 0.1;
                  double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                  float velocity = 0.8F + this.random.nextFloat() * 0.6F;
                  double extraX = spawnX + (double)velocity * Math.cos(angle);
                  double extraY = spawnY + 0.6F + (double)(this.random.nextFloat() * 0.8F);
                  double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                  serverLevel.sendParticles(
                     new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04F, 0.6F, 0.75F, 0.0, 50 + this.random.nextInt(30)),
                     spawnX,
                     spawnY,
                     spawnZ,
                     0,
                     extraX,
                     extraY,
                     extraZ,
                     1.0
                  );
               }

               for (int i = 0; i < bubbleCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.8;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.18;
                  double motionY = 0.35 + this.random.nextDouble() * 0.5;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.18;
                  serverLevel.sendParticles(
                     (SimpleParticleType)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(),
                     particleX,
                     particleY,
                     particleZ,
                     0,
                     motionX,
                     motionY,
                     motionZ,
                     1.0
                  );
               }

               for (int i = 0; i < foamCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.75;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  int rand = this.random.nextInt(30) - 15;
                  int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
                  int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
                  int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
                  double motionX = (this.random.nextDouble() - 0.5) * 0.35;
                  double motionY = 0.25 + this.random.nextDouble() * 0.35;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.35;
                  serverLevel.sendParticles(new CustomPoofParticleOptions(r, g, b, 0.15F), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }
               break;
            case 1:
               for (int i = 0; i < emberCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.85;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.25;
                  double motionY = 0.4 + this.random.nextDouble() * 0.6;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.25;
                  serverLevel.sendParticles(ParticleHelper.EMBERS, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }

               for (int i = 0; i < lavaCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.85;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.3;
                  double motionY = 0.3 + this.random.nextDouble() * 0.5;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                  serverLevel.sendParticles(ParticleTypes.LAVA, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }

               for (int i = 0; i < smokeCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.95;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.3 + this.random.nextDouble() * 1.0;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.3;
                  double motionY = 0.2 + this.random.nextDouble() * 0.25;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                  serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }

               for (int i = 0; i < burstCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.7;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.45;
                  double motionY = 0.35 + this.random.nextDouble() * 0.3;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.45;
                  serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }
               break;
            case 2:
               for (int i = 0; i < splashCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double spawnDistance = (double)var32 * (0.6 + this.random.nextDouble() * 0.3);
                  double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                  double spawnY = this.getY() + 0.1;
                  double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                  float velocity = 0.8F + this.random.nextFloat() * 0.6F;
                  double extraX = spawnX + (double)velocity * Math.cos(angle);
                  double extraY = spawnY + 0.6F + (double)(this.random.nextFloat() * 0.8F);
                  double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                  serverLevel.sendParticles(
                     new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04F, 0.6F, 0.75F, 0.0, 50 + this.random.nextInt(30)),
                     spawnX,
                     spawnY,
                     spawnZ,
                     0,
                     extraX,
                     extraY,
                     extraZ,
                     1.0
                  );
               }

               for (int i = 0; i < bubbleCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.8;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.18;
                  double motionY = 0.35 + this.random.nextDouble() * 0.5;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.18;
                  serverLevel.sendParticles(
                     (SimpleParticleType)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(),
                     particleX,
                     particleY,
                     particleZ,
                     0,
                     motionX,
                     motionY,
                     motionZ,
                     1.0
                  );
               }

               for (int i = 0; i < foamCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var32 * 0.75;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  int rand = this.random.nextInt(30) - 15;
                  int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
                  int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
                  int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
                  double motionX = (this.random.nextDouble() - 0.5) * 0.35;
                  double motionY = 0.25 + this.random.nextDouble() * 0.35;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.35;
                  serverLevel.sendParticles(new CustomPoofParticleOptions(r, g, b, 0.15F), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }
         }

         this.level()
            .playSound(
               null, this.blockPosition(), (SoundEvent)SoundRegistry.SUNBEAM_IMPACT.get(), SoundSource.NEUTRAL, 1.0F, (float)Utils.random.nextIntBetweenInclusive(9, 11) * 0.1F
            );
      }
   }

   public void setOwner(@Nullable LivingEntity owner) {
      if (owner != null) {
         this.ownerUUID = owner.getUUID();
         this.cachedOwner = owner;
      }
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
         return this.cachedOwner;
      } else if (this.ownerUUID != null
         && this.level() instanceof ServerLevel serverLevel
         && serverLevel.getEntity(this.ownerUUID) instanceof LivingEntity livingEntity) {
         this.cachedOwner = livingEntity;
         return this.cachedOwner;
      } else {
         return null;
      }
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
   }

   public int getBaseAmplifier() {
      return (Integer)this.entityData.get(BASE_AMPLIFIER);
   }

   public void setBaseAmplifier(int amplifier) {
      this.entityData.set(BASE_AMPLIFIER, amplifier);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public float getWidth() {
      return (Float)this.entityData.get(WIDTH);
   }

   public void setWidth(float width) {
      this.entityData.set(WIDTH, width);
   }

   public float getHeight() {
      return (Float)this.entityData.get(HEIGHT);
   }

   public void setHeight(float height) {
      this.entityData.set(HEIGHT, height);
   }

   public float getHpDamage() {
      return (Float)this.entityData.get(HP_DAMAGE);
   }

   public void setHpDamage(float hpDamage) {
      this.entityData.set(HP_DAMAGE, Math.max(0.0F, hpDamage));
   }

   private float computeDamageFor(LivingEntity target) {
      return this.getDamage() + target.getMaxHealth() * this.getHpDamage();
   }

   private int getElementHexColor() {
      float[] rgb = this.getElementRGB();
      int r = (int)(rgb[0] * 255.0F);
      int g = (int)(rgb[1] * 255.0F);
      int b = (int)(rgb[2] * 255.0F);
      return r << 16 | g << 8 | b;
   }

   public float[] getElementRGB() {
      return switch (this.getElement()) {
         case 1 -> new float[]{1.0F, 0.53F, 0.11F};
         case 2 -> new float[]{0.46F, 0.83F, 0.96F};
         default -> new float[]{0.55F, 1.0F, 0.03F};
      };
   }

   public void onAntiMagic(MagicData magicData) {
      this.discard();
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean ignoreExplosion() {
      return true;
   }

   public void push(Entity pEntity) {
   }

}
