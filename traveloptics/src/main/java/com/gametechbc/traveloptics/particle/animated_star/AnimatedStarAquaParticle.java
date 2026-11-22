package com.gametechbc.traveloptics.particle.animated_star;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class AnimatedStarAquaParticle extends TextureSheetParticle {
   private final SpriteSet sprites;
   private static final int TOTAL_FRAMES = 7;

   public AnimatedStarAquaParticle(
      ClientLevel level,
      double xCoord,
      double yCoord,
      double zCoord,
      SpriteSet spriteSet,
      double xd,
      double yd,
      double zd,
      AnimatedStarAquaParticleOptions options
   ) {
      super(level, xCoord, yCoord, zCoord, xd, yd, zd);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.quadSize = options.getSize();
      this.lifetime = options.getLifetime();
      this.sprites = spriteSet;
      this.gravity = 0.0F;
      this.setSprite(this.sprites.get(0, 6));
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.move(this.xd, this.yd, this.zd);
      if (this.age++ >= this.lifetime) {
         this.remove();
      }
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float progress = ((float)this.age + partialTicks) / (float)this.lifetime;
      progress = Math.min(progress, 1.0F);
      int frameIndex = (int)(progress * 7.0F);
      frameIndex = Math.min(frameIndex, 6);
      this.setSprite(this.sprites.get(frameIndex, 6));
      Vector3f[] avector3f = new Vector3f[]{
         new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
      };
      float f = this.getQuadSize(partialTicks);

      for (int i = 0; i < 4; i++) {
         Vector3f vector3f = avector3f[i];
         vector3f.rotate(camera.rotation());
         vector3f.mul(f);
         vector3f.add(
            (float)(this.xo + (this.x - this.xo) * (double)partialTicks - camera.getPosition().x),
            (float)(this.yo + (this.y - this.yo) * (double)partialTicks - camera.getPosition().y),
            (float)(this.zo + (this.z - this.zo) * (double)partialTicks - camera.getPosition().z)
         );
      }

      float minU = this.getU0();
      float maxU = this.getU1();
      float minV = this.getV0();
      float maxV = this.getV1();
      int light = this.getLightColor(partialTicks);
      buffer.addVertex((float)avector3f[0].x(), (float)avector3f[0].y(), (float)avector3f[0].z())
         .setUv(minU, maxV)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(light)
         ;
      buffer.addVertex((float)avector3f[1].x(), (float)avector3f[1].y(), (float)avector3f[1].z())
         .setUv(minU, minV)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(light)
         ;
      buffer.addVertex((float)avector3f[2].x(), (float)avector3f[2].y(), (float)avector3f[2].z())
         .setUv(maxU, minV)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(light)
         ;
      buffer.addVertex((float)avector3f[3].x(), (float)avector3f[3].y(), (float)avector3f[3].z())
         .setUv(maxU, maxV)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(light)
         ;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<AnimatedStarAquaParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(AnimatedStarAquaParticleOptions options, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         return new AnimatedStarAquaParticle(level, x, y, z, this.sprites, dx, dy, dz, options);
      }
   }
}
