package com.gametechbc.traveloptics.particle.colorful_bubble;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ColorfulBubbleParticle extends TextureSheetParticle {
   private final SpriteSet sprites;
   private final boolean shouldGlow;

   public ColorfulBubbleParticle(
      ClientLevel level,
      double xCoord,
      double yCoord,
      double zCoord,
      SpriteSet spriteSet,
      double xd,
      double yd,
      double zd,
      ColorfulBubbleParticleOptions options
   ) {
      super(level, xCoord, yCoord, zCoord, xd, yd, zd);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.quadSize = this.quadSize * options.getQuadSize() * 3.0F;
      this.lifetime = options.getLifetime();
      this.rCol = options.getColor().x();
      this.gCol = options.getColor().y();
      this.bCol = options.getColor().z();
      this.shouldGlow = options.shouldGlow();
      this.sprites = spriteSet;
      this.gravity = 0.35F;
      this.setSpriteFromAge(spriteSet);
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public int getLightColor(float partialTick) {
      return this.shouldGlow ? 15728880 : super.getLightColor(partialTick);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<ColorfulBubbleParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(ColorfulBubbleParticleOptions options, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         return new ColorfulBubbleParticle(level, x, y, z, this.sprites, dx, dy, dz, options);
      }
   }
}
