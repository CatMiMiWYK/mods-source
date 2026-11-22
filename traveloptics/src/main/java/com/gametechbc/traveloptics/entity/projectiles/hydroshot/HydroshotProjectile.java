package com.gametechbc.traveloptics.entity.projectiles.hydroshot;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class HydroshotProjectile extends AbstractMagicProjectile {
   private int slownessAmplifier = 0;

   public HydroshotProjectile(EntityType<HydroshotProjectile> entityType, Level level) {
      super(entityType, level);
      this.setNoGravity(true);
   }

   public HydroshotProjectile(Level levelIn, LivingEntity shooter) {
      this(TravelopticsEntities.HYDROSHOT_PROJECTILE.get(), levelIn);
      this.setOwner(shooter);
   }

   public int getSlownessAmplifier() {
      return this.slownessAmplifier;
   }

   public void setSlownessAmplifier(int slownessAmplifier) {
      this.slownessAmplifier = slownessAmplifier;
   }

   public float getSpeed() {
      return 1.75F;
   }

   public Optional<Holder<SoundEvent>> getImpactSound() {
      return Optional.of(TravelopticsSounds.HYDROSHOT_IMPACT);
   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      this.discard();
   }

   protected void onHitEntity(EntityHitResult entityHitResult) {
      super.onHitEntity(entityHitResult);
      Entity target = entityHitResult.getEntity();
      DamageSources.applyDamage(target, this.getDamage(), ((AbstractSpell)TravelopticsSpells.HYDROSHOT_SPELL.get()).getDamageSource(this, this.getOwner()));
      if (target instanceof LivingEntity livingTarget) {
         livingTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, this.getSlownessAmplifier()));
         livingTarget.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 40, 0));
      }

      this.discard();
   }

   public void impactParticles(double x, double y, double z) {
      MagicManager.spawnParticles(this.level(), TravelopticsParticleHelper.WATER_SPARKS, x, y, z, 15, 0.1, 0.1, 0.1, 0.25, true);
   }

   public void trailParticles() {
      for (int i = 0; i < 1; i++) {
         float yHeading = -((float)(Mth.atan2(this.getDeltaMovement().z, this.getDeltaMovement().x) * 180.0F / (float)Math.PI) + 90.0F);
         float radius = 0.25F;
         int steps = 6;

         for (int j = 0; j < steps; j++) {
            float offset = 1.0F / (float)steps * (float)i;
            double radians = (double)(((float)this.tickCount + offset) / 7.5F * 360.0F * (float) (Math.PI / 180.0));
            Vec3 swirl = new Vec3(Math.cos(radians) * (double)radius, Math.sin(radians) * (double)radius, 0.0).yRot(yHeading * (float) (Math.PI / 180.0));
            double x = this.getX() + swirl.x;
            double y = this.getY() + swirl.y + (double)(this.getBbHeight() / 2.0F);
            double z = this.getZ() + swirl.z;
            Vec3 jitter = Utils.getRandomVec3(0.05F);
            this.level().addAlwaysVisibleParticle(TravelopticsParticleHelper.WATER_BUBBLE, true, x, y, z, jitter.x, jitter.y, jitter.z);
         }
      }
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("SlownessAmplifier", this.slownessAmplifier);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("SlownessAmplifier", 3)) {
         this.slownessAmplifier = compound.getInt("SlownessAmplifier");
      }
   }
}
