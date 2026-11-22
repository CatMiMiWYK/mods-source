package com.gametechbc.traveloptics.particle.custom_cozy_smoke;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class CustomCozySmokeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   protected CustomCozySmokeParticle(
      ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet spriteSet, CustomCozySmokeParticleOptions options
   ) {
      super(level, x, y, z, xd, yd, zd);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.quadSize = options.getSize();
      this.lifetime = options.getAge();
      this.gravity = options.getGravity();
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.sprites = spriteSet;
      this.setSpriteFromAge(spriteSet);
      this.friction = 0.96F;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
         float fadeProgress = (float)this.age / (float)this.lifetime;
         this.alpha = 1.0F - fadeProgress;
         this.xd = this.xd * (double)this.friction;
         this.yd = this.yd * (double)this.friction;
         this.zd = this.zd * (double)this.friction;
         this.yd = this.yd - (double)this.gravity;
         this.move(this.xd, this.yd, this.zd);
         if (this.onGround) {
            this.xd *= 0.7;
            this.zd *= 0.7;
         }
      }
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public float getQuadSize(float partialTick) {
      float ageProgress = ((float)this.age + partialTick) / (float)this.lifetime;
      return this.quadSize * (1.0F + ageProgress * 0.5F);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<CustomCozySmokeParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(CustomCozySmokeParticleOptions options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
         return new CustomCozySmokeParticle(level, x, y, z, xd, yd, zd, this.sprites, options);
      }
   }
}
