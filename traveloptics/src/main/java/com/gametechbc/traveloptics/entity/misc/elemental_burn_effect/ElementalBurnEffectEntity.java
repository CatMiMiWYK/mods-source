package com.gametechbc.traveloptics.entity.misc.elemental_burn_effect;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public class ElementalBurnEffectEntity extends Entity {
   private static final int DAMAGE_INTERVAL_TICKS = 20;
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> MAX_AGE = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData.defineId(
      ElementalBurnEffectEntity.class, EntityDataSerializers.OPTIONAL_UUID
   );
   private static final EntityDataAccessor<Optional<UUID>> CASTER_UUID = SynchedEntityData.defineId(
      ElementalBurnEffectEntity.class, EntityDataSerializers.OPTIONAL_UUID
   );
   private static final EntityDataAccessor<Integer> ELEMENT_TYPE = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, EntityDataSerializers.INT);
   private Entity cachedTarget;
   private Entity cachedCaster;
   private float damagePerSecond;
   private DamageSource damageSource;
   public static final int ELEMENT_NATURE = 0;
   public static final int ELEMENT_FIRE = 1;
   public static final int ELEMENT_AQUA = 2;
   public static final int ELEMENT_LUNA = 4;

   public ElementalBurnEffectEntity(EntityType<ElementalBurnEffectEntity> entityType, Level level) {
      super(entityType, level);
      this.noCulling = true;
      this.noPhysics = true;
   }

   public ElementalBurnEffectEntity(Level level, Entity target, Entity caster, float totalDamage, int durationTicks, int elementType) {
      this(TravelopticsEntities.ELEMENTAL_BURN_EFFECT.get(), level);
      this.setTarget(target);
      this.setCaster(caster);
      this.setMaxAge(durationTicks);
      this.setElementType(elementType);
      int damageTicks = durationTicks / 20;
      this.damagePerSecond = damageTicks > 0 ? totalDamage / (float)damageTicks : totalDamage;
      this.setDamage(this.damagePerSecond);
      this.updatePosition();
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DAMAGE, 0.0F);
      builder.define(MAX_AGE, 200);
      builder.define(TARGET_UUID, Optional.empty());
      builder.define(CASTER_UUID, Optional.empty());
      builder.define(ELEMENT_TYPE, 0);
   }

   public void tick() {
      super.tick();
      Entity target = this.getTarget();
      if (target != null && target.isAlive()) {
         this.updatePosition();
         if (this.level().isClientSide) {
            this.spawnElementalParticles(target);
         }

         if (!this.level().isClientSide) {
            if (this.tickCount >= this.getMaxAge()) {
               this.discard();
               return;
            }

            if (this.tickCount % 20 == 0 && target instanceof LivingEntity livingTarget) {
               Entity caster = this.getCaster();
               if (this.damageSource == null) {
                  this.damageSource = this.buildDamageSource(livingTarget, caster);
               }

               DamageSources.ignoreNextKnockback(livingTarget);
               livingTarget.hurt(this.damageSource, this.damagePerSecond);
               livingTarget.invulnerableTime = 0;
            }
         }
      } else {
         this.discard();
      }
   }

   private DamageSource buildDamageSource(LivingEntity target, @Nullable Entity caster) {
      int element = this.getElementType();
      if (element == 4) {
         return ((AbstractSpell)TravelopticsSpells.RIFT_OF_WANING_MOON_SPELL.get()).getDamageSource(this, caster);
      } else {
         Holder<DamageType> holder;
         if (element == 1) {
            holder = DamageSources.getHolderFromResource(target, ISSDamageTypes.FIRE_MAGIC);
         } else if (element == 0) {
            holder = DamageSources.getHolderFromResource(target, ISSDamageTypes.NATURE_MAGIC);
         } else {
            holder = DamageSources.getHolderFromResource(target, TravelopticsDamageTypes.AQUA_MAGIC);
         }

         return caster != null ? new DamageSource(holder, this, caster) : new DamageSource(holder);
      }
   }

   private void updatePosition() {
      Entity target = this.getTarget();
      if (target != null) {
         this.setPos(target.getX(), target.getY() + (double)target.getBbHeight() / 2.0, target.getZ());
      }
   }

   private void spawnElementalParticles(Entity target) {
      AABB bb = target.getBoundingBox();
      double bbW = bb.getXsize();
      double bbH = bb.getYsize();
      double cx = target.getX();
      double cy = target.getY();
      double cz = target.getZ();
      switch (this.getElementType()) {
         case 0:
            for (int i = 0; i < 1; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               double motionX = (this.random.nextDouble() - 0.5) * 0.04;
               double motionY = 0.05 + this.random.nextDouble() * 0.07;
               double motionZ = (this.random.nextDouble() - 0.5) * 0.04;
               this.level().addParticle((ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(), x, y, z, motionX, motionY, motionZ);
            }
            break;
         case 1:
            for (int i = 0; i < 1; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               double motionX = (this.random.nextDouble() - 0.5) * 0.05;
               double motionY = 0.08 + this.random.nextDouble() * 0.1;
               double motionZ = (this.random.nextDouble() - 0.5) * 0.05;
               this.level().addParticle(ParticleHelper.FIERY_SMOKE, x, y, z, motionX, motionY, motionZ);
            }
            break;
         case 2:
            for (int i = 0; i < 2; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               int rand = this.random.nextInt(20) - 10;
               int r = Math.max(0, Math.min(255, 117 + rand));
               int g = Math.max(0, Math.min(255, 212 + rand));
               int b = Math.max(0, Math.min(255, 255 + rand));
               this.level().addParticle(new CustomPoofParticleOptions(r, g, b, 0.08F), x, y, z, 0.0, -0.01, 0.0);
            }

            for (int i = 0; i < 4; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH * 0.5;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               double motionY = 0.08 + this.random.nextDouble() * 0.1;
               this.level().addParticle((ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), x, y, z, 0.0, motionY, 0.0);
            }
         case 3:
         default:
            break;
         case 4:
            for (int i = 0; i < 3; i++) {
               double x = cx + (this.random.nextDouble() - 0.5) * bbW;
               double y = cy + this.random.nextDouble() * bbH;
               double z = cz + (this.random.nextDouble() - 0.5) * bbW;
               this.level()
                  .addParticle(new GlowingEnchantmentParticleOptions(new Vector3f(0.72549F, 0.741176F, 0.894118F), 0.06F, false, 10), x, y, z, 0.0, 0.02, 0.0);
            }
      }
   }

   @Nullable
   public Entity getTarget() {
      if (this.cachedTarget != null && !this.cachedTarget.isRemoved()) {
         return this.cachedTarget;
      } else {
         Optional<UUID> targetUUID = (Optional<UUID>)this.entityData.get(TARGET_UUID);
         if (targetUUID.isPresent()) {
            if (this.level() instanceof ServerLevel serverLevel) {
               Entity entity = serverLevel.getEntity(targetUUID.get());
               if (entity != null) {
                  this.cachedTarget = entity;
                  return entity;
               }
            } else {
               for (Entity entity : this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(32.0))) {
                  if (entity.getUUID().equals(targetUUID.get())) {
                     this.cachedTarget = entity;
                     return entity;
                  }
               }
            }
         }

         this.cachedTarget = null;
         return null;
      }
   }

   public void setTarget(Entity target) {
      if (target != null) {
         this.entityData.set(TARGET_UUID, Optional.of(target.getUUID()));
         this.cachedTarget = target;
      } else {
         this.entityData.set(TARGET_UUID, Optional.empty());
         this.cachedTarget = null;
      }
   }

   @Nullable
   public Entity getCaster() {
      if (this.cachedCaster != null && this.cachedCaster.isAlive()) {
         return this.cachedCaster;
      } else {
         Optional<UUID> casterUUID = (Optional<UUID>)this.entityData.get(CASTER_UUID);
         if (casterUUID.isPresent() && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(casterUUID.get());
            if (entity != null && entity.isAlive()) {
               this.cachedCaster = entity;
               return this.cachedCaster;
            }
         }

         return null;
      }
   }

   public void setCaster(Entity caster) {
      if (caster != null) {
         this.entityData.set(CASTER_UUID, Optional.of(caster.getUUID()));
         this.cachedCaster = caster;
      } else {
         this.entityData.set(CASTER_UUID, Optional.empty());
         this.cachedCaster = null;
      }
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public int getMaxAge() {
      return (Integer)this.entityData.get(MAX_AGE);
   }

   public void setMaxAge(int maxAge) {
      this.entityData.set(MAX_AGE, maxAge);
   }

   public int getElementType() {
      return (Integer)this.entityData.get(ELEMENT_TYPE);
   }

   public void setElementType(int elementType) {
      this.entityData.set(ELEMENT_TYPE, elementType);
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

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 4096.0;
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putFloat("Damage", this.getDamage());
      compound.putInt("MaxAge", this.getMaxAge());
      compound.putInt("ElementType", this.getElementType());
      Optional<UUID> targetUUID = (Optional<UUID>)this.entityData.get(TARGET_UUID);
      if (targetUUID.isPresent()) {
         compound.putUUID("TargetUUID", targetUUID.get());
      }

      Optional<UUID> casterUUID = (Optional<UUID>)this.entityData.get(CASTER_UUID);
      if (casterUUID.isPresent()) {
         compound.putUUID("CasterUUID", casterUUID.get());
      }
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.setDamage(compound.getFloat("Damage"));
      this.setMaxAge(compound.getInt("MaxAge"));
      this.setElementType(compound.getInt("ElementType"));
      if (compound.hasUUID("TargetUUID")) {
         this.entityData.set(TARGET_UUID, Optional.of(compound.getUUID("TargetUUID")));
      }

      if (compound.hasUUID("CasterUUID")) {
         this.entityData.set(CASTER_UUID, Optional.of(compound.getUUID("CasterUUID")));
      }

      this.damagePerSecond = this.getDamage();
   }

   public static void applyBurnEffect(Entity target, Entity caster, float damagePerSecond, int durationTicks, int elementType) {
      if (target != null && !target.level().isClientSide) {
         removeBurnEffect(target);
         ElementalBurnEffectEntity effect = new ElementalBurnEffectEntity(target.level(), target, caster, damagePerSecond, durationTicks, elementType);
         target.level().addFreshEntity(effect);
      }
   }

   public static void removeBurnEffect(Entity target) {
      if (target != null) {
         AABB searchArea = new AABB(
            target.getX() - 0.5,
            target.getY() - 0.5,
            target.getZ() - 0.5,
            target.getX() + 0.5,
            target.getY() + (double)target.getBbHeight() + 0.5,
            target.getZ() + 0.5
         );

         for (ElementalBurnEffectEntity effect : target.level().getEntitiesOfClass(ElementalBurnEffectEntity.class, searchArea)) {
            Entity effectTarget = effect.getTarget();
            if (effectTarget != null && effectTarget.equals(target)) {
               effect.discard();
            }
         }
      }
   }

   public static boolean hasBurnEffect(Entity target) {
      if (target == null) {
         return false;
      } else {
         AABB searchArea = new AABB(
            target.getX() - 0.5,
            target.getY() - 0.5,
            target.getZ() - 0.5,
            target.getX() + 0.5,
            target.getY() + (double)target.getBbHeight() + 0.5,
            target.getZ() + 0.5
         );

         for (ElementalBurnEffectEntity effect : target.level().getEntitiesOfClass(ElementalBurnEffectEntity.class, searchArea)) {
            Entity effectTarget = effect.getTarget();
            if (effectTarget != null && effectTarget.equals(target)) {
               return true;
            }
         }

         return false;
      }
   }
}
