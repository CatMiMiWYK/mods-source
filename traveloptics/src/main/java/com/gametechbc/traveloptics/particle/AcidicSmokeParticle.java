package com.gametechbc.traveloptics.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class AcidicSmokeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;
   private final boolean mirrored;

   public AcidicSmokeParticle(ClientLevel level, double xCoord, double yCoord, double zCoord, SpriteSet spriteSet, double xd, double yd, double zd) {
      super(level, xCoord, yCoord, zCoord, xd, yd, zd);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.scale(this.random.nextFloat() * 2.5F + 1.5F);
      this.lifetime = 10 + (int)(Math.random() * 30.0);
      this.sprites = spriteSet;
      this.setSpriteFromAge(spriteSet);
      this.gravity = -0.0025F;
      this.mirrored = this.random.nextBoolean();
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.alpha = Mth.clampedLerp(1.0F, 0.0F, (float)(this.age - this.lifetime + 8) / 8.0F);
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.move(this.xd, this.yd, this.zd);
         this.xd = this.xd + (double)(this.random.nextFloat() / 500.0F * (float)(this.random.nextBoolean() ? 1 : -1));
         this.yd = this.yd + (double)(this.random.nextFloat() / 100.0F - this.gravity);
         this.zd = this.zd + (double)(this.random.nextFloat() / 500.0F * (float)(this.random.nextBoolean() ? 1 : -1));
         this.setSpriteFromAge(this.sprites);
         this.scale(1.023F);
      }
   }

   protected float getU0() {
      return this.mirrored ? super.getU1() : super.getU0();
   }

   protected float getU1() {
      return this.mirrored ? super.getU0() : super.getU1();
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public int getLightColor(float p_107564_) {
      return 15728880;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(SimpleParticleType particleType, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         return new AcidicSmokeParticle(level, x, y, z, this.sprites, dx, dy, dz);
      }
   }
}
