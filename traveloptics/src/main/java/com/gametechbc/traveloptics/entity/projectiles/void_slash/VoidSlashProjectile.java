package com.gametechbc.traveloptics.entity.projectiles.void_slash;

import com.gametechbc.traveloptics.api.particle.AdvancedSphereParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.LightTrailParticleOptions;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.entity.spells.AbstractShieldEntity;
import io.redspace.ironsspellbooks.entity.spells.ShieldPart;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class VoidSlashProjectile extends Projectile implements AntiMagicSusceptible {
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(VoidSlashProjectile.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> DATA_CROSS = SynchedEntityData.defineId(VoidSlashProjectile.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> MAGIC_DAMAGE_MODE = SynchedEntityData.defineId(VoidSlashProjectile.class, EntityDataSerializers.BOOLEAN);
   private float lifestealPercent = 1.0F;
   private static final double SPEED = 1.0;
   private static final int EXPIRE_TIME = 80;
   private final float maxRadius;
   public AABB oldBB;
   private int age;
   private float damage;
   public int animationTime;
   private List<Entity> victims;

   public VoidSlashProjectile(EntityType<VoidSlashProjectile> entityType, Level level) {
      super(entityType, level);
      this.setRadius(0.6F);
      this.maxRadius = 3.0F;
      this.oldBB = this.getBoundingBox();
      this.victims = new ArrayList<>();
      this.setNoGravity(true);
   }

   public VoidSlashProjectile(EntityType<VoidSlashProjectile> entityType, Level levelIn, LivingEntity shooter) {
      this(entityType, levelIn);
      this.setOwner(shooter);
      this.setYRot(shooter.getYRot());
      this.setXRot(shooter.getXRot());
   }

   public VoidSlashProjectile(Level levelIn, LivingEntity shooter) {
      this(TravelopticsEntities.VOID_SLASH_PROJECTILE.get(), levelIn, shooter);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_RADIUS, 0.5F);
      builder.define(DATA_CROSS, false);
      builder.define(MAGIC_DAMAGE_MODE, false);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("Damage", this.damage);
      tag.putBoolean("Cross", (Boolean)this.getEntityData().get(DATA_CROSS));
      tag.putBoolean("MagicDamageMode", this.isMagicDamageMode());
      tag.putFloat("LifestealPercent", this.lifestealPercent);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.damage = tag.getFloat("Damage");
      if (tag.contains("Cross")) {
         this.getEntityData().set(DATA_CROSS, tag.getBoolean("Cross"));
      }

      if (tag.contains("MagicDamageMode")) {
         this.setMagicDamageMode(tag.getBoolean("MagicDamageMode"));
      }

      if (tag.contains("LifestealPercent")) {
         this.lifestealPercent = tag.getFloat("LifestealPercent");
      }
   }

   public void shoot(Vec3 rotation) {
      this.setDeltaMovement(rotation.scale(1.0));
   }

   public boolean isCross() {
      return (Boolean)this.getEntityData().get(DATA_CROSS);
   }

   public void setCross(boolean value) {
      this.getEntityData().set(DATA_CROSS, value);
   }

   public void setDamage(float damage) {
      this.damage = damage;
   }

   public void setRadius(float newRadius) {
      if (newRadius <= this.maxRadius && !this.level().isClientSide) {
         this.getEntityData().set(DATA_RADIUS, Mth.clamp(newRadius, 0.0F, this.maxRadius));
      }
   }

   public float getRadius() {
      return (Float)this.getEntityData().get(DATA_RADIUS);
   }

   public boolean isMagicDamageMode() {
      return (Boolean)this.entityData.get(MAGIC_DAMAGE_MODE);
   }

   public void setMagicDamageMode(boolean value) {
      this.entityData.set(MAGIC_DAMAGE_MODE, value);
   }

   public void setLifestealPercent(float percent) {
      this.lifestealPercent = percent;
   }

   public float getLifestealPercent() {
      return this.lifestealPercent;
   }

   public void refreshDimensions() {
      double d0 = this.getX();
      double d1 = this.getY();
      double d2 = this.getZ();
      super.refreshDimensions();
      this.setPos(d0, d1, d2);
   }

   public void tick() {
      super.tick();
      if (++this.age > 80) {
         this.discard();
      } else {
         this.oldBB = this.getBoundingBox();
         this.setRadius(this.getRadius() + 0.12F);
         if (!this.level().isClientSide) {
            HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitresult.getType() == Type.BLOCK) {
               this.onHitBlock((BlockHitResult)hitresult);
            }

            for (Entity entity : this.level()
               .getEntities(this, this.getBoundingBox())
               .stream()
               .filter(target -> this.canHitEntity(target) && !this.victims.contains(target))
               .collect(Collectors.toSet())) {
               this.damageEntity(entity);
               if (entity instanceof ShieldPart || entity instanceof AbstractShieldEntity) {
                  this.discard();
                  return;
               }
            }
         }

         if (this.level().isClientSide) {
            float variation = 0.01F;
            float r = 0.6313726F + (this.random.nextFloat() - 0.5F) * variation;
            float g = 0.3254902F + (this.random.nextFloat() - 0.5F) * variation;
            float b = 0.99607843F + (this.random.nextFloat() - 0.5F) * variation;
            this.level()
               .addParticle(
                  new LightTrailParticleOptions(r, g, b, 2.5F, this.getBbHeight() / 2.0F, this.getId()),
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  0.0,
                  0.0,
                  0.0
               );
         }

         this.setPos(this.position().add(this.getDeltaMovement()));
         this.spawnParticles();
      }
   }

   public EntityDimensions getDimensions(Pose p_19721_) {
      this.getBoundingBox();
      return EntityDimensions.scalable(this.getRadius() * 2.0F, 0.5F);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> p_19729_) {
      if (DATA_RADIUS.equals(p_19729_)) {
         this.refreshDimensions();
      }

      super.onSyncedDataUpdated(p_19729_);
   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      if (!this.level().isClientSide && this.isCross()) {
         this.doCrossBehavior(this);
      } else {
         this.discard();
      }
   }

   private void damageEntity(Entity entity) {
      int effectDuration = 60;
      float splashDamage = this.damage * 0.5F;
      if (!this.victims.contains(entity)) {
         DamageSource source;
         if (this.isMagicDamageMode()) {
            if (this.getOwner() instanceof LivingEntity owner) {
               source = this.damageSources().indirectMagic(this, owner);
            } else {
               source = this.damageSources().magic();
            }
         } else {
            source = ((AbstractSpell)TravelopticsSpells.GYRO_SLASH_SPELL.get()).getDamageSource(this, this.getOwner());
         }

         boolean hit = entity.hurt(source, this.damage);
         this.victims.add(entity);
         if (hit && this.getOwner() instanceof NightwardenBossEntity nightwarden) {
            float lifestealAmount = this.damage * this.lifestealPercent;
            if (lifestealAmount > 0.0F) {
               nightwarden.heal(lifestealAmount);
            }
         }

         if (this.isCross()) {
            if (entity instanceof LivingEntity victim) {
               victim.addEffect(new MobEffectInstance(TravelopticsEffects.VOID_COLLAPSE_EFFECT, effectDuration, (int)splashDamage));
            }

            this.doCrossBehavior(entity);
         }
      }
   }

   private void doCrossBehavior(Entity triggerSource) {
      int effectDuration = 60;
      float splashDamage = this.damage * 0.5F;
      AABB explosionArea = triggerSource.getBoundingBox().inflate(4.0);

      for (LivingEntity nearby : this.level().getEntitiesOfClass(LivingEntity.class, explosionArea)) {
         if (nearby != this.getOwner() && !this.victims.contains(nearby)) {
            DamageSource source;
            if (this.isMagicDamageMode()) {
               if (this.getOwner() instanceof LivingEntity owner) {
                  source = this.damageSources().indirectMagic(this, owner);
               } else {
                  source = this.damageSources().magic();
               }
            } else {
               source = ((AbstractSpell)TravelopticsSpells.GYRO_SLASH_SPELL.get()).getDamageSource(this, this.getOwner());
            }

            boolean hit = nearby.hurt(source, splashDamage);
            if (hit) {
               Entity lifestealAmount = this.getOwner();
               if (lifestealAmount instanceof NightwardenBossEntity) {
                  NightwardenBossEntity nightwarden = (NightwardenBossEntity)lifestealAmount;
                  float lifestealAmountx = splashDamage * this.lifestealPercent;
                  if (lifestealAmountx > 0.0F) {
                     nightwarden.heal(lifestealAmountx);
                  }
               }
            }

            nearby.addEffect(new MobEffectInstance(TravelopticsEffects.VOID_COLLAPSE_EFFECT, effectDuration, (int)splashDamage));
            this.victims.add(nearby);
         }
      }

      ScreenShake_Entity.ScreenShake(this.level(), this.position(), 6.0F, 0.04F, 8, 10);
      MagicManager.spawnParticles(
         this.level(),
         new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), 4.0F),
         this.getX(),
         this.getY(),
         this.getZ(),
         1,
         0.0,
         0.0,
         0.0,
         0.0,
         false
      );
      AdvancedSphereParticleManager.spawnParticles(
         this.level(),
         this.getX(),
         this.getY(),
         this.getZ(),
         70,
         (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
         ParticleDirection.OUTWARD,
         6.0,
         false
      );
      this.discard();
   }

   protected boolean canHitEntity(Entity entity) {
      return entity != this.getOwner() && super.canHitEntity(entity);
   }

   public void onAntiMagic(MagicData playerMagicData) {
      this.discard();
   }

   public void spawnParticles() {
      if (this.level().isClientSide) {
         float width = (float)this.getBoundingBox().getXsize();
         float step = 0.25F;
         float radians = (float) (Math.PI / 180.0) * this.getYRot();
         float speed = 0.1F;

         for (int i = 0; (float)i < width / step; i++) {
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            double offset = (double)(step * ((float)i - width / step / 2.0F));
            double rotX = offset * Math.cos((double)radians);
            double rotZ = -offset * Math.sin((double)radians);
            double dx = Math.random() * (double)speed * 2.0 - (double)speed;
            double dy = Math.random() * (double)speed * 2.0 - (double)speed;
            double dz = Math.random() * (double)speed * 2.0 - (double)speed;
            this.level().addParticle(TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, x + rotX + dx, y + dy, z + rotZ + dz, dx, dy, dz);
         }
      }
   }
}
