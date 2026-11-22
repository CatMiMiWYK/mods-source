package com.gametechbc.traveloptics.entity.visual.cut;

import com.gametechbc.traveloptics.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Arrays;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class SwordCutRenderer extends EntityRenderer<SwordCutEntity> {
   private static final int FULL_BRIGHT = 15728880;
   private static final int TAPER_SUBDIVISIONS = 8;
   private static final float EPSILON = 1.0E-5F;
   private static final float HALO_OFFSET = 0.01F;
   private static final float BLOOM_OFFSET = 0.014F;
   private static final float CORE_OFFSET = 0.018F;
   private static final float BLOOM_WIDTH_FACTOR = 0.4F;
   private static final float HALO_INTENSITY = 0.22F;
   private static final float BLOOM_INTENSITY = 0.55F;
   private static final float HALO_TAPER = 0.3F;
   private static final float BLOOM_TAPER = 0.22F;
   private static final float CORE_TAPER = 0.14F;
   private final float[] cuts = new float[4];

   public SwordCutRenderer(Context context) {
      super(context);
   }

   public void render(SwordCutEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
      SwordCutEntity.CutProfile profile = entity.getSurfaceProfile();
      if (profile != null && profile.count() >= 2) {
         float distance = entity.getDistance();
         float reach = distance * easeOutQuint(entity.getExpandProgress(partialTicks));
         float intensity = entity.getIntensity(partialTicks);
         if (!(reach <= 0.01F) && !(intensity <= 0.01F)) {
            float[] glowColor = entity.getRGBColor();
            float[] coreColor = entity.getCoreRGBColor();
            float core = entity.getWidth();
            float glow = core * entity.getGlowScale();
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getCutYaw()));
            VertexConsumer vc = bufferSource.getBuffer(TravelopticsRenderTypes.swordCut());
            Matrix4f matrix = poseStack.last().pose();
            this.drawRibbon(vc, matrix, profile, distance, reach, glow, 0.01F, glowColor, intensity * 0.22F, 0.3F);
            this.drawRibbon(vc, matrix, profile, distance, reach, glow * 0.4F, 0.014F, glowColor, intensity * 0.55F, 0.22F);
            this.drawRibbon(vc, matrix, profile, distance, reach, core, 0.018F, coreColor, intensity, 0.14F);
            poseStack.popPose();
         }
      }
   }

   private void drawRibbon(
      VertexConsumer vc,
      Matrix4f matrix,
      SwordCutEntity.CutProfile profile,
      float distance,
      float reach,
      float width,
      float offset,
      float[] rgb,
      float intensity,
      float taper
   ) {
      int r = toByte(rgb[0] * intensity);
      int g = toByte(rgb[1] * intensity);
      int b = toByte(rgb[2] * intensity);
      if (r + g + b != 0) {
         float half = width * 0.5F;
         int count = profile.count();

         for (int i = 0; i < count - 1; i++) {
            if (!profile.hidden(i)) {
               float z1 = profile.z(i);
               float y1 = profile.y(i);
               float z2 = profile.z(i + 1);
               float y2 = profile.y(i + 1);
               float dz = z2 - z1;
               float dy = y2 - y1;
               float length = Mth.sqrt(dz * dz + dy * dy);
               if (!(length < 1.0E-5F)) {
                  float offsetZ = -dy / length * offset;
                  float offsetY = dz / length * offset;
                  float tMin = 0.0F;
                  float tMax = 1.0F;
                  if (Math.abs(dz) > 1.0E-5F) {
                     float ta = (-reach - z1) / dz;
                     float tb = (reach - z1) / dz;
                     tMin = Math.max(0.0F, Math.min(ta, tb));
                     tMax = Math.min(1.0F, Math.max(ta, tb));
                     if (tMax <= tMin) {
                        continue;
                     }
                  } else if (Math.abs(z1) > reach) {
                     continue;
                  }

                  this.emitSegment(
                     vc,
                     matrix,
                     Mth.lerp(tMin, z1, z2) + offsetZ,
                     Mth.lerp(tMin, y1, y2) + offsetY,
                     Mth.lerp(tMax, z1, z2) + offsetZ,
                     Mth.lerp(tMax, y1, y2) + offsetY,
                     distance,
                     taper,
                     half,
                     r,
                     g,
                     b
                  );
               }
            }
         }
      }
   }

   private void emitSegment(
      VertexConsumer vc, Matrix4f matrix, float az, float ay, float bz, float by, float distance, float taper, float half, int r, int g, int b
   ) {
      float flatEnd = distance * (1.0F - taper);
      float dz = bz - az;
      int cutCount = 0;
      this.cuts[cutCount++] = 0.0F;
      this.cuts[cutCount++] = 1.0F;
      if (taper > 0.0F && Math.abs(dz) > 1.0E-5F) {
         float lower = (-flatEnd - az) / dz;
         float upper = (flatEnd - az) / dz;
         if (lower > 0.0F && lower < 1.0F) {
            this.cuts[cutCount++] = lower;
         }

         if (upper > 0.0F && upper < 1.0F) {
            this.cuts[cutCount++] = upper;
         }
      }

      Arrays.sort(this.cuts, 0, cutCount);

      for (int i = 0; i < cutCount - 1; i++) {
         float u0 = this.cuts[i];
         float u1 = this.cuts[i + 1];
         if (!(u1 - u0 < 1.0E-5F)) {
            boolean inTaper = taper > 0.0F && Math.abs(Mth.lerp((u0 + u1) * 0.5F, az, bz)) > flatEnd;
            int steps = inTaper ? 8 : 1;

            for (int step = 0; step < steps; step++) {
               float ua = Mth.lerp((float)step / (float)steps, u0, u1);
               float ub = Mth.lerp((float)(step + 1) / (float)steps, u0, u1);
               this.quad(
                  vc,
                  matrix,
                  Mth.lerp(ua, az, bz),
                  Mth.lerp(ua, ay, by),
                  Mth.lerp(ub, az, bz),
                  Mth.lerp(ub, ay, by),
                  distance,
                  taper,
                  half,
                  r,
                  g,
                  b
               );
            }
         }
      }
   }

   private void quad(VertexConsumer vc, Matrix4f matrix, float az, float ay, float bz, float by, float distance, float taper, float half, int r, int g, int b) {
      float ha = halfWidthAt(az, distance, taper, half);
      float hb = halfWidthAt(bz, distance, taper, half);
      if (!(ha <= 0.0F) || !(hb <= 0.0F)) {
         addVertex(vc, matrix, -ha, ay, az, 0.0F, 0.0F, r, g, b);
         addVertex(vc, matrix, -hb, by, bz, 0.0F, 1.0F, r, g, b);
         addVertex(vc, matrix, hb, by, bz, 1.0F, 1.0F, r, g, b);
         addVertex(vc, matrix, -ha, ay, az, 0.0F, 0.0F, r, g, b);
         addVertex(vc, matrix, hb, by, bz, 1.0F, 1.0F, r, g, b);
         addVertex(vc, matrix, ha, ay, az, 1.0F, 0.0F, r, g, b);
      }
   }

   private static float halfWidthAt(float z, float distance, float taper, float half) {
      if (taper <= 0.0F) {
         return half;
      } else {
         float flatEnd = distance * (1.0F - taper);
         float t = Mth.clamp((Math.abs(z) - flatEnd) / (distance * taper), 0.0F, 1.0F);
         return half * (1.0F - t * t);
      }
   }

   private static void addVertex(VertexConsumer vc, Matrix4f matrix, float x, float y, float z, float u, float v, int r, int g, int b) {
      vc.addVertex(matrix, x, y, z).setColor(r, g, b, 255).setUv(u, v).setLight(15728880);
   }

   private static int toByte(float value) {
      return (int)(Mth.clamp(value, 0.0F, 1.0F) * 255.0F);
   }

   private static float easeOutQuint(float t) {
      float inv = 1.0F - t;
      return 1.0F - inv * inv * inv * inv * inv;
   }

   public boolean shouldRender(SwordCutEntity entity, Frustum frustum, double x, double y, double z) {
      return true;
   }

   public ResourceLocation getTextureLocation(SwordCutEntity entity) {
      return ResourceLocation.withDefaultNamespace("textures/misc/white.png");
   }
}
