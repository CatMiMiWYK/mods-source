package com.gametechbc.traveloptics.particle.energy_dust;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EnergyDustParticle extends TextureSheetParticle {
   public EnergyDustParticle(
      ClientLevel level, double x, double y, double z, SpriteSet sprites, double xd, double yd, double zd, EnergyDustParticleOptions options
   ) {
      super(level, x, y, z, 0.0, 0.0, 0.0);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.rCol = options.getColor().x();
      this.gCol = options.getColor().y();
      this.bCol = options.getColor().z();
      this.quadSize = this.quadSize * 0.75F * options.getScale();
      this.lifetime = options.getLifetime();
      this.gravity = 0.0F;
      this.hasPhysics = false;
      this.friction = 0.96F;
      this.pickSprite(sprites);
   }

   public void tick() {
      super.tick();
      float progress = (float)this.age / (float)this.lifetime;
      if (progress > 0.5F) {
         this.alpha = 1.0F - (progress - 0.5F) * 2.0F;
      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<EnergyDustParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(EnergyDustParticleOptions options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
         return new EnergyDustParticle(level, x, y, z, this.sprites, xd, yd, zd, options);
      }
   }
}
