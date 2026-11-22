package com.gametechbc.traveloptics.entity.projectiles.asteroid;

import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class AsteroidImpactCraterEntity extends AoeEntity {
   private DamageSource damageSource;

   public AsteroidImpactCraterEntity(EntityType<AsteroidImpactCraterEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public AsteroidImpactCraterEntity(Level level) {
      this(TravelopticsEntities.ASTEROID_IMPACT_CRATER.get(), level);
   }

   public void applyEffect(LivingEntity target) {
      if (this.damageSource == null) {
         this.damageSource = new DamageSource(
            DamageSources.getHolderFromResource(target, TravelopticsDamageTypes.ASTEROID_IMPACT_CRATER), this, this.getOwner()
         );
      }

      DamageSources.ignoreNextKnockback(target);
      target.hurt(this.damageSource, this.getDamage());
      target.igniteForSeconds(7);
   }

   public EntityDimensions getDimensions(Pose pPose) {
      return EntityDimensions.scalable(this.getRadius() * 1.5F, this.getRadius() * 1.5F);
   }

   public void tick() {
      super.tick();
      if (this.tickCount == 1 && !this.level().isClientSide) {
         this.playSound((SoundEvent)TravelopticsSounds.TECTONIC_RIFT_ERUPTION.get(), 4.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 32.0F, 0.02F, 180, 15, 20, true);
      }

      if (!this.level().isClientSide && this.tickCount >= 200) {
         this.discard();
      }

      if (this.level().isClientSide) {
         double radius = (double)this.getRadius();
         double innerRadius = 5.0;

         for (int i = 0; i < 15; i++) {
            double angle = this.level().random.nextDouble() * 2.0 * Math.PI;
            double distance = innerRadius + this.level().random.nextDouble() * (radius - innerRadius);
            double xOffset = Math.cos(angle) * distance;
            double zOffset = Math.sin(angle) * distance;
            double x = this.getX() + xOffset;
            double y = this.getY() + this.level().random.nextDouble();
            double z = this.getZ() + zOffset;
            double motionX = (this.level().random.nextDouble() - 0.5) * 0.4;
            double motionY = 0.3 + this.level().random.nextDouble() * 0.4;
            double motionZ = (this.level().random.nextDouble() - 0.5) * 0.4;

            ParticleOptions particle = switch (this.level().random.nextInt(3)) {
               case 0 -> (SimpleParticleType)ACParticleRegistry.TEPHRA_FLAME.get();
               case 1 -> (SimpleParticleType)ACParticleRegistry.TEPHRA.get();
               case 2 -> (SimpleParticleType)ACParticleRegistry.TEPHRA_SMALL.get();
               default -> (SimpleParticleType)ACParticleRegistry.TEPHRA_FLAME.get();
            };
            this.level().addAlwaysVisibleParticle(particle, true, x, y, z, motionX, motionY, motionZ);
         }
      }
   }

   private BlockState getBestReplacementBlock(BlockPos pos) {
      List<BlockState> nearbyBlocks = new ArrayList<>();

      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -2; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
               BlockPos nearbyPos = pos.offset(dx, dy, dz);
               BlockState nearbyState = this.level().getBlockState(nearbyPos);
               if (!nearbyState.isAir() && !nearbyState.is((Block)ACBlockRegistry.PRIMAL_MAGMA.get())) {
                  nearbyBlocks.add(nearbyState);
               }
            }
         }
      }

      return this.getMostCommonBlock(nearbyBlocks);
   }

   private BlockState getMostCommonBlock(List<BlockState> blockStates) {
      if (blockStates.isEmpty()) {
         return Blocks.STONE.defaultBlockState();
      } else {
         Map<BlockState, Integer> frequencyMap = new HashMap<>();

         for (BlockState state : blockStates) {
            frequencyMap.put(state, frequencyMap.getOrDefault(state, 0) + 1);
         }

         return Collections.max(frequencyMap.entrySet(), Entry.comparingByValue()).getKey();
      }
   }

   public float getParticleCount() {
      return 0.15F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }
}
