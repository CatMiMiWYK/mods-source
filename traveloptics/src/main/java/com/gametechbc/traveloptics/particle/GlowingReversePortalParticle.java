package com.gametechbc.traveloptics.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.PortalParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GlowingReversePortalParticle extends PortalParticle {
   GlowingReversePortalParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
      super(level, x, y, z, dx, dy, dz);
      this.quadSize *= 1.5F;
      this.lifetime = (int)(Math.random() * 2.0) + 60;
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
         float progress = (float)this.age / (float)this.lifetime;
         this.x = this.x + this.xd * (double)progress;
         this.y = this.y + this.yd * (double)progress;
         this.z = this.z + this.zd * (double)progress;
         this.setPos(this.x, this.y, this.z);
      }
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   @OnlyIn(Dist.CLIENT)
   public static class GlowingReversePortalProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public GlowingReversePortalProvider(SpriteSet sprite) {
         this.sprite = sprite;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         GlowingReversePortalParticle particle = new GlowingReversePortalParticle(level, x, y, z, dx, dy, dz);
         particle.pickSprite(this.sprite);
         return particle;
      }
   }
}
