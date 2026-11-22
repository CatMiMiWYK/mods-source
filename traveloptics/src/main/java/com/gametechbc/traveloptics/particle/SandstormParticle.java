package com.gametechbc.traveloptics.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SandstormParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   protected SandstormParticle(ClientLevel level, double x, double y, double z, SpriteSet spriteSet, double dx, double dy, double dz) {
      super(level, x, y, z, dx, dy, dz);
      this.sprites = spriteSet;
      this.xd = dx * 2.0;
      this.yd = dy * 2.0;
      this.zd = dz * 2.0;
      this.quadSize *= 2.5F;
      this.lifetime = 60 + this.random.nextInt(3);
      this.setSpriteFromAge(spriteSet);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public float getQuadSize(float partialTicks) {
      float f = 1.0F - ((float)this.age + partialTicks) / ((float)this.lifetime * 1.5F);
      return this.quadSize * f;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
         float f = (float)this.age / (float)this.lifetime;
         this.x = this.x + this.xd * (double)f;
         this.y = this.y + this.yd * (double)f;
         this.z = this.z + this.zd * (double)f;
         this.setPos(this.x, this.y, this.z);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         return new SandstormParticle(level, x, y, z, this.sprites, dx, dy, dz);
      }
   }
}
