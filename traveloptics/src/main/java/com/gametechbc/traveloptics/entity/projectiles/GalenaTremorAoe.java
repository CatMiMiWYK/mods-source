package com.gametechbc.traveloptics.entity.projectiles;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GalenaTremorAoe extends AoeEntity {
   private int waveAnim = -1;

   public GalenaTremorAoe(EntityType<GalenaTremorAoe> entityType, Level level) {
      super(entityType, level);
      this.setCircular();
   }

   public GalenaTremorAoe(Level level, float radius) {
      this(TravelopticsEntities.GALENA_TREMOR_AOE.get(), level);
      this.setRadius(radius);
   }

   public void applyEffect(LivingEntity target) {
   }

   public float getParticleCount() {
      return 0.0F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }

   public void ambientParticles() {
   }

   public void tick() {
      float radius = this.getRadius();
      Level level = this.level();
      if ((float)(this.waveAnim++) < radius) {
         if (!level.isClientSide) {
            double currentRadius = (double)this.waveAnim * 1.5;
            double circumference = currentRadius * 2.0 * Math.PI;
            int blockCount = Mth.clamp((int)(circumference / 2.0), 8, 40);
            float anglePerBlock = (float) (Math.PI * 2) / (float)blockCount;

            for (int i = 0; i < blockCount; i++) {
               Vec3 offset = new Vec3(
                  currentRadius * (double)Mth.cos(anglePerBlock * (float)i), 0.0, currentRadius * (double)Mth.sin(anglePerBlock * (float)i)
               );
               BlockPos blockPos = BlockPos.containing(Utils.moveToRelativeGroundLevel(level, this.position().add(offset), 3)).below();
               if (level.getBlockState(blockPos).isFaceSturdy(level, blockPos, Direction.UP)) {
                  Utils.createTremorBlock(level, blockPos, 0.15F + this.random.nextFloat() * 0.15F);
               }
            }
         }
      } else {
         this.discard();
      }
   }

   public boolean shouldBeSaved() {
      return false;
   }
}
