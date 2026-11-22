package com.gametechbc.traveloptics.entity.projectiles;

import net.minecraft.core.Holder;

import com.github.L_Ender.cataclysm.entity.projectile.Phantom_Arrow_Entity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CursedVolleyEntity extends AbstractMagicProjectile {
   int rows;
   int arrowsPerRow;
   int delay = 5;

   public CursedVolleyEntity(EntityType<CursedVolleyEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
      this.noPhysics = true;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.tickCount % this.delay == 0) {
            int arrows = this.arrowsPerRow;
            float speed = 0.85F;
            Vec3 motion = Vec3.directionFromRotation(this.getXRot() - (float)this.tickCount / 5.0F * 7.0F, this.getYRot()).normalize().scale((double)speed);
            Vec3 orth = new Vec3(
               (double)(-Mth.cos(-this.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI)),
               0.0,
               (double)Mth.sin(-this.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI)
            );

            for (int i = 0; i < arrows; i++) {
               float distance = ((float)i - (float)arrows * 0.5F) * 0.7F;
               Phantom_Arrow_Entity phantomArrow = new Phantom_Arrow_Entity(this.level(), (LivingEntity)this.getOwner());
               Vec3 spawn = this.position().add(orth.scale((double)distance));
               phantomArrow.setPos(spawn);
               phantomArrow.shoot(
                  motion.add(Utils.getRandomVec3(0.04F)).x(),
                  motion.add(Utils.getRandomVec3(0.04F)).y(),
                  motion.add(Utils.getRandomVec3(0.04F)).z(),
                  1.5F,
                  0.0F
               );
               phantomArrow.setOwner(this.getOwner());
               this.level().addFreshEntity(phantomArrow);
               MagicManager.spawnParticles(
                  this.level(), ParticleTypes.FIREWORK, spawn.x, spawn.y, spawn.z, 2, 0.1, 0.1, 0.1, 0.05, false
               );
            }

            this.level()
               .playSound(
                  null,
                  this.position().x,
                  this.position().y,
                  this.position().z,
                  SoundEvents.FIREWORK_ROCKET_LAUNCH,
                  SoundSource.NEUTRAL,
                  3.0F,
                  1.1F + Utils.random.nextFloat() * 0.3F
               );
            this.level()
               .playSound(
                  null,
                  this.position().x,
                  this.position().y,
                  this.position().z,
                  (SoundEvent)SoundRegistry.BOW_SHOOT.get(),
                  SoundSource.NEUTRAL,
                  2.0F,
                  (float)Utils.random.nextIntBetweenInclusive(16, 20) * 0.1F
               );
         } else if (this.tickCount > this.rows * this.delay) {
            this.discard();
         }
      }
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("rows", this.rows);
      tag.putInt("arrowsPerRow", this.arrowsPerRow);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.rows = tag.getInt("rows");
      this.arrowsPerRow = tag.getInt("arrowsPerRow");
   }

   public void setRows(int rows) {
      this.rows = rows;
   }

   public void setArrowsPerRow(int arrowsPerRow) {
      this.arrowsPerRow = arrowsPerRow;
   }

   public void trailParticles() {
   }

   public void impactParticles(double x, double y, double z) {
   }

   public float getSpeed() {
      return 0.0F;
   }

   public Optional<Holder<SoundEvent>> getImpactSound() {
      return Optional.empty();
   }
}
