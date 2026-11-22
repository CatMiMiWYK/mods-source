package com.gametechbc.traveloptics.entity.projectiles.flood_slash;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.entity.spells.AbstractShieldEntity;
import io.redspace.ironsspellbooks.entity.spells.ShieldPart;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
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

public class FloodSlashProjectile extends Projectile implements AntiMagicSusceptible {
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(FloodSlashProjectile.class, EntityDataSerializers.FLOAT);
   private static final double SPEED = 1.0;
   private static final int EXPIRE_TIME = 80;
   private final float maxRadius;
   public AABB oldBB;
   private int age;
   private float damage;
   private int startingEffectAmplifier = 1;
   private int effectDuration = 60;
   private float manaGain = 15.0F;
   public int animationTime;
   private List<Entity> victims;

   public FloodSlashProjectile(EntityType<FloodSlashProjectile> entityType, Level level) {
      super(entityType, level);
      this.setRadius(0.6F);
      this.maxRadius = 3.0F;
      this.oldBB = this.getBoundingBox();
      this.victims = new ArrayList<>();
      this.setNoGravity(true);
   }

   public FloodSlashProjectile(EntityType<FloodSlashProjectile> entityType, Level levelIn, LivingEntity shooter) {
      this(entityType, levelIn);
      this.setOwner(shooter);
      this.setYRot(shooter.getYRot());
      this.setXRot(shooter.getXRot());
   }

   public FloodSlashProjectile(Level levelIn, LivingEntity shooter) {
      this(TravelopticsEntities.FLOOD_SLASH_PROJECTILE.get(), levelIn, shooter);
   }

   public void shoot(Vec3 rotation) {
      this.setDeltaMovement(rotation.scale(1.0));
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_RADIUS, 0.5F);
   }

   public void setRadius(float newRadius) {
      if (newRadius <= this.maxRadius && !this.level().isClientSide) {
         this.getEntityData().set(DATA_RADIUS, Mth.clamp(newRadius, 0.0F, this.maxRadius));
      }
   }

   public float getRadius() {
      return (Float)this.getEntityData().get(DATA_RADIUS);
   }

   public void refreshDimensions() {
      double d0 = this.getX();
      double d1 = this.getY();
      double d2 = this.getZ();
      super.refreshDimensions();
      this.setPos(d0, d1, d2);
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

   public void setDamage(float damage) {
      this.damage = damage;
   }

   public int getStartingEffectAmplifier() {
      return this.startingEffectAmplifier;
   }

   public void setStartingEffectAmplifier(int startingEffectAmplifier) {
      this.startingEffectAmplifier = startingEffectAmplifier;
   }

   public int getEffectDuration() {
      return this.effectDuration;
   }

   public void setEffectDuration(int effectDuration) {
      this.effectDuration = effectDuration;
   }

   public float getManaGain() {
      return this.manaGain;
   }

   public void setManaGain(float manaGain) {
      this.manaGain = manaGain;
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

         this.setPos(this.position().add(this.getDeltaMovement()));
         this.spawnParticles();
      }
   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      this.discard();
   }

   private void damageEntity(Entity entity) {
      if (!this.victims.contains(entity)) {
         DamageSources.applyDamage(entity, this.damage, ((AbstractSpell)TravelopticsSpells.FLOOD_SLASH_SPELL.get()).getDamageSource(this, this.getOwner()));
         if (entity instanceof LivingEntity livingEntity) {
            livingEntity.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 100, 1, false, false, false));
         }

         if (this.getOwner() instanceof LivingEntity owner) {
            MagicData magicData = MagicData.getPlayerMagicData(owner);
            magicData.addMana(this.getManaGain());
         }

         if (this.getOwner() instanceof LivingEntity owner) {
            int currentAmplifier = owner.hasEffect(TravelopticsEffects.REPLENISH_EFFECT)
               ? owner.getEffect(TravelopticsEffects.REPLENISH_EFFECT).getAmplifier() + 1
               : this.getStartingEffectAmplifier();
            owner.addEffect(
               new MobEffectInstance(TravelopticsEffects.REPLENISH_EFFECT, this.getEffectDuration(), currentAmplifier, false, false, false)
            );
         }

         this.victims.add(entity);
      }
   }

   protected boolean canHitEntity(Entity entity) {
      return entity != this.getOwner() && super.canHitEntity(entity);
   }

   public void onAntiMagic(MagicData playerMagicData) {
      this.discard();
   }

   protected void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putFloat("Damage", this.damage);
      pCompound.putInt("StartingEffectAmplifier", this.startingEffectAmplifier);
      pCompound.putInt("EffectDuration", this.effectDuration);
      pCompound.putFloat("ManaGain", this.manaGain);
   }

   protected void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.damage = pCompound.getFloat("Damage");
      this.startingEffectAmplifier = pCompound.getInt("StartingEffectAmplifier");
      this.effectDuration = pCompound.getInt("EffectDuration");
      this.manaGain = pCompound.getFloat("ManaGain");
   }

   public void spawnParticles() {
      if (this.level().isClientSide) {
         float width = (float)this.getBoundingBox().getXsize();
         float step = 0.25F;
         float radians = (float) (Math.PI / 180.0) * this.getYRot();
         float speed = 0.1F;
         double particleTypeOneChance = 0.4;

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
            if (Math.random() < particleTypeOneChance) {
               this.level().addParticle(TravelopticsParticleHelper.WATER_BUBBLE, true, x + rotX + dx, y + dy, z + rotZ + dz, dx, dy, dz);
            } else {
               this.level().addParticle((ParticleOptions)ACParticleRegistry.WATER_FOAM.get(), true, x + rotX + dx, y + dy, z + rotZ + dz, dx, dy, dz);
            }
         }
      }
   }
}
