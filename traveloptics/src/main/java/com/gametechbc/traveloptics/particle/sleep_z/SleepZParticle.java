package com.gametechbc.traveloptics.particle.sleep_z;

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
public class SleepZParticle extends TextureSheetParticle {
   private final float baseRise;

   public SleepZParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, SleepZParticleOptions options) {
      super(level, x, y, z);
      int col = options.getColor();
      this.rCol = (float)(col >> 16 & 0xFF) / 255.0F;
      this.gCol = (float)(col >> 8 & 0xFF) / 255.0F;
      this.bCol = (float)(col & 0xFF) / 255.0F;
      this.quadSize = options.getSize();
      this.lifetime = options.getLifetime();
      this.baseRise = options.getRiseSpeed();
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.yd = (double)(this.baseRise + this.random.nextFloat() * this.baseRise * 0.4F);
      this.xd = (double)((this.random.nextFloat() - 0.5F) * this.baseRise * 0.5F);
      this.zd = (double)((this.random.nextFloat() - 0.5F) * this.baseRise * 0.5F);
      this.alpha = 1.0F;
      this.pickSprite(sprites);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.xd = this.xd + (double)((this.random.nextFloat() - 0.5F) * this.baseRise * 0.06F);
         this.zd = this.zd + (double)((this.random.nextFloat() - 0.5F) * this.baseRise * 0.06F);
         this.xd *= 0.96F;
         this.zd *= 0.96F;
         this.yd *= 0.98F;
         this.move(this.xd, this.yd, this.zd);
         float progress = (float)this.age / (float)this.lifetime;
         if (progress > 0.7F) {
            this.alpha = Math.max(0.0F, 1.0F - (progress - 0.7F) / 0.3F);
         }
      }
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      Vector3f[] corners = new Vector3f[]{
         new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
      };
      float size = this.getQuadSize(partialTicks);
      float ipX = (float)(this.xo + (this.x - this.xo) * (double)partialTicks - camera.getPosition().x);
      float ipY = (float)(this.yo + (this.y - this.yo) * (double)partialTicks - camera.getPosition().y);
      float ipZ = (float)(this.zo + (this.z - this.zo) * (double)partialTicks - camera.getPosition().z);

      for (Vector3f c : corners) {
         c.rotate(camera.rotation());
         c.mul(size);
         c.add(ipX, ipY, ipZ);
      }

      float u0 = this.getU0();
      float u1 = this.getU1();
      float v0 = this.getV0();
      float v1 = this.getV1();
      int light = this.getLightColor(partialTicks);
      buffer.addVertex((float)corners[0].x(), (float)corners[0].y(), (float)corners[0].z())
         .setUv(u1, v1)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(light)
         ;
      buffer.addVertex((float)corners[1].x(), (float)corners[1].y(), (float)corners[1].z())
         .setUv(u1, v0)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(light)
         ;
      buffer.addVertex((float)corners[2].x(), (float)corners[2].y(), (float)corners[2].z())
         .setUv(u0, v0)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(light)
         ;
      buffer.addVertex((float)corners[3].x(), (float)corners[3].y(), (float)corners[3].z())
         .setUv(u0, v1)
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
   public static class Provider implements ParticleProvider<SleepZParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SleepZParticleOptions options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
         return new SleepZParticle(level, x, y, z, this.sprites, options);
      }
   }
}
