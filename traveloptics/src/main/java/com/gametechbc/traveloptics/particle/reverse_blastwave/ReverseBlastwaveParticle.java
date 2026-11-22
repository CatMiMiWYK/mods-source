package com.gametechbc.traveloptics.particle.reverse_blastwave;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ReverseBlastwaveParticle extends TextureSheetParticle {
   private static final Vector3f ROTATION_VECTOR = (Vector3f)Util.make(new Vector3f(0.5F, 0.5F, 0.5F), Vector3f::normalize);
   private static final Vector3f TRANSFORM_VECTOR = new Vector3f(-1.0F, -1.0F, 0.0F);
   private static final float DEGREES_90 = (float) (Math.PI / 2);
   private final float targetSize;
   private final SpriteSet sprites;

   ReverseBlastwaveParticle(
      ClientLevel pLevel, double pX, double pY, double pZ, SpriteSet spriteSet, double xd, double yd, double zd, ReverseBlastwaveParticleOptions options
   ) {
      super(pLevel, pX, pY, pZ, 0.0, 0.0, 0.0);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.targetSize = options.getScale();
      this.quadSize = 1.0F;
      this.lifetime = 8;
      this.gravity = 0.1F;
      this.sprites = spriteSet;
      float f = this.random.nextFloat() * 0.14F + 0.85F;
      this.rCol = options.getColor().x() * f;
      this.gCol = options.getColor().y() * f;
      this.bCol = options.getColor().z() * f;
      this.friction = 1.0F;
   }

   public float getQuadSize(float partialTick) {
      float f = (partialTick + (float)this.age) / (float)this.lifetime;
      return this.quadSize * Mth.lerp(1.0F - (1.0F - f) * (1.0F - f), this.targetSize, this.targetSize * 0.75F);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
         this.move(this.xd, this.yd, this.zd);
         this.yd *= 0.85F;
         this.xd *= 0.94F;
         this.zd *= 0.94F;
      }
   }

   public boolean shouldCull() {
      return false;
   }

   public void render(VertexConsumer buffer, Camera camera, float partialticks) {
      this.alpha = 1.0F - Mth.clamp(((float)this.age + partialticks) / (float)this.lifetime, 0.0F, 1.0F);
      this.renderRotatedParticle(buffer, camera, partialticks, p_234005_ -> {
         p_234005_.mul(Axis.YP.rotation(0.0F));
         p_234005_.mul(Axis.XP.rotation((float) (-Math.PI / 2)));
      });
      this.renderRotatedParticle(buffer, camera, partialticks, p_234000_ -> {
         p_234000_.mul(Axis.YP.rotation((float) -Math.PI));
         p_234000_.mul(Axis.XP.rotation((float) (Math.PI / 2)));
      });
   }

   private void renderRotatedParticle(VertexConsumer pConsumer, Camera camera, float partialTick, Consumer<Quaternionf> pQuaternion) {
      Vec3 vec3 = camera.getPosition();
      float f = (float)(Mth.lerp((double)partialTick, this.xo, this.x) - vec3.x());
      float f1 = (float)(Mth.lerp((double)partialTick, this.yo, this.y) - vec3.y());
      float f2 = (float)(Mth.lerp((double)partialTick, this.zo, this.z) - vec3.z());
      Quaternionf quaternion = new Quaternionf().setAngleAxis(0.0F, ROTATION_VECTOR.x(), ROTATION_VECTOR.y(), ROTATION_VECTOR.z());
      pQuaternion.accept(quaternion);
      quaternion.transform(TRANSFORM_VECTOR);
      Vector3f[] avector3f = new Vector3f[]{
         new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
      };
      float f3 = this.getQuadSize(partialTick);

      for (int i = 0; i < 4; i++) {
         Vector3f vector3f = avector3f[i];
         vector3f.rotate(quaternion);
         vector3f.mul(f3);
         vector3f.add(f, f1, f2);
      }

      int j = this.getLightColor(partialTick);
      this.makeCornerVertex(pConsumer, avector3f[0], this.getU1(), this.getV1(), j);
      this.makeCornerVertex(pConsumer, avector3f[1], this.getU1(), this.getV0(), j);
      this.makeCornerVertex(pConsumer, avector3f[2], this.getU0(), this.getV0(), j);
      this.makeCornerVertex(pConsumer, avector3f[3], this.getU0(), this.getV1(), j);
   }

   private void makeCornerVertex(VertexConsumer pConsumer, Vector3f pVec3f, float p_233996_, float p_233997_, int p_233998_) {
      pConsumer.addVertex((float)pVec3f.x(), (float)(pVec3f.y() + 0.08F), (float)pVec3f.z())
         .setUv(p_233996_, p_233997_)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(p_233998_)
         ;
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   protected int getLightColor(float pPartialTick) {
      return 15728880;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<ReverseBlastwaveParticleOptions> {
      private final SpriteSet sprite;

      public Provider(SpriteSet pSprite) {
         this.sprite = pSprite;
      }

      public Particle createParticle(
         @NotNull ReverseBlastwaveParticleOptions options,
         @NotNull ClientLevel pLevel,
         double pX,
         double pY,
         double pZ,
         double pXSpeed,
         double pYSpeed,
         double pZSpeed
      ) {
         ReverseBlastwaveParticle shriekparticle = new ReverseBlastwaveParticle(pLevel, pX, pY, pZ, this.sprite, pXSpeed, pYSpeed, pZSpeed, options);
         shriekparticle.setSpriteFromAge(this.sprite);
         shriekparticle.setAlpha(1.0F);
         return shriekparticle;
      }
   }
}
