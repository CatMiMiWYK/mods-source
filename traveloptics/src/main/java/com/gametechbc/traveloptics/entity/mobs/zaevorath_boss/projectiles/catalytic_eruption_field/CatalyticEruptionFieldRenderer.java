package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_field;

import com.gametechbc.traveloptics.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class CatalyticEruptionFieldRenderer extends EntityRenderer<CatalyticEruptionFieldEntity> {
   private static final int FULL_BRIGHT = 15728880;
   private static final int SEGMENTS = 10;
   private static final float MAX_LINK_DISTANCE = 8.0F;
   private static final float MIN_LINK_DISTANCE = 0.15F;
   private static final float GROUND_OFFSET = 0.06F;
   private static final float CORE_WIDTH = 0.16F;
   private static final float GLOW_WIDTH = 0.55F;
   private static final float SHEET_HEIGHT = 0.75F;
   private static final float GLOW_INTENSITY = 0.3F;
   private static final int SHEET_LAYERS = 5;
   private static final float SHEET_TOP_FADE = 0.0F;

   public CatalyticEruptionFieldRenderer(Context context) {
      super(context);
   }

   public void render(
      CatalyticEruptionFieldEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
      if (entity.hasLink()) {
         float intensity = entity.getLinkIntensity(partialTicks);
         if (!(intensity <= 0.01F)) {
            Vec3 linkPos = entity.getLinkPosition();
            float dx = (float)(linkPos.x - entity.getX());
            float dy = (float)(linkPos.y - entity.getY());
            float dz = (float)(linkPos.z - entity.getZ());
            float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            if (!(length < 0.15F) && !(length > 8.0F)) {
               float sideX = -dz / length;
               float sideZ = dx / length;
               float[] rgb = entity.getElementRGBPublic();
               float pulse = entity.getFlashPulse(partialTicks);
               if (pulse > 0.0F) {
                  rgb = new float[]{
                     Mth.lerp(pulse, rgb[0], Math.min(1.0F, rgb[0] + 0.5F)),
                     Mth.lerp(pulse, rgb[1], Math.min(1.0F, rgb[1] + 0.5F)),
                     Mth.lerp(pulse, rgb[2], Math.min(1.0F, rgb[2] + 0.5F))
                  };
                  intensity = Mth.lerp(pulse, intensity, 1.0F);
               }

               poseStack.pushPose();
               VertexConsumer vc = bufferSource.getBuffer(TravelopticsRenderTypes.swordCut());
               Matrix4f matrix = poseStack.last().pose();
               this.drawGroundRibbon(vc, matrix, dx, dy, dz, sideX, sideZ, 0.55F, rgb, intensity * 0.3F);
               this.drawSheet(vc, matrix, dx, dy, dz, rgb, intensity * 0.3F);
               this.drawGroundRibbon(vc, matrix, dx, dy, dz, sideX, sideZ, 0.16F, rgb, intensity);
               poseStack.popPose();
            }
         }
      }
   }

   private void drawGroundRibbon(
      VertexConsumer vc, Matrix4f matrix, float dx, float dy, float dz, float sideX, float sideZ, float width, float[] rgb, float intensity
   ) {
      int r = toByte(rgb[0] * intensity);
      int g = toByte(rgb[1] * intensity);
      int b = toByte(rgb[2] * intensity);
      if (r + g + b != 0) {
         float half = width * 0.5F;

         for (int i = 0; i < 10; i++) {
            float t0 = (float)i / 10.0F;
            float t1 = (float)(i + 1) / 10.0F;
            float x0 = dx * t0;
            float y0 = dy * t0 + 0.06F;
            float z0 = dz * t0;
            float x1 = dx * t1;
            float y1 = dy * t1 + 0.06F;
            float z1 = dz * t1;
            addVertex(vc, matrix, x0 - sideX * half, y0, z0 - sideZ * half, 0.0F, 0.0F, r, g, b);
            addVertex(vc, matrix, x1 - sideX * half, y1, z1 - sideZ * half, 0.0F, 1.0F, r, g, b);
            addVertex(vc, matrix, x1 + sideX * half, y1, z1 + sideZ * half, 1.0F, 1.0F, r, g, b);
            addVertex(vc, matrix, x0 - sideX * half, y0, z0 - sideZ * half, 0.0F, 0.0F, r, g, b);
            addVertex(vc, matrix, x1 + sideX * half, y1, z1 + sideZ * half, 1.0F, 1.0F, r, g, b);
            addVertex(vc, matrix, x0 + sideX * half, y0, z0 + sideZ * half, 1.0F, 0.0F, r, g, b);
         }
      }
   }

   private void drawSheet(VertexConsumer vc, Matrix4f matrix, float dx, float dy, float dz, float[] rgb, float intensity) {
      int rb = toByte(rgb[0] * intensity);
      int gb = toByte(rgb[1] * intensity);
      int bb = toByte(rgb[2] * intensity);
      if (rb + gb + bb != 0) {
         int rt = toByte(rgb[0] * intensity * 0.0F);
         int gt = toByte(rgb[1] * intensity * 0.0F);
         int bt = toByte(rgb[2] * intensity * 0.0F);

         for (int i = 0; i < 10; i++) {
            float t0 = (float)i / 10.0F;
            float t1 = (float)(i + 1) / 10.0F;
            float x0 = dx * t0;
            float y0 = dy * t0 + 0.06F;
            float z0 = dz * t0;
            float x1 = dx * t1;
            float y1 = dy * t1 + 0.06F;
            float z1 = dz * t1;

            for (int layer = 0; layer < 5; layer++) {
               float f0 = (float)layer / 5.0F;
               float f1 = (float)(layer + 1) / 5.0F;
               float h0 = 0.75F * f0;
               float h1 = 0.75F * f1;
               int r0 = lerpByte(rb, rt, f0);
               int g0 = lerpByte(gb, gt, f0);
               int b0 = lerpByte(bb, bt, f0);
               int r1 = lerpByte(rb, rt, f1);
               int g1 = lerpByte(gb, gt, f1);
               int b1 = lerpByte(bb, bt, f1);
               addVertex(vc, matrix, x0, y0 + h0, z0, 0.0F, 0.0F, r0, g0, b0);
               addVertex(vc, matrix, x1, y1 + h0, z1, 0.0F, 1.0F, r0, g0, b0);
               addVertex(vc, matrix, x1, y1 + h1, z1, 1.0F, 1.0F, r1, g1, b1);
               addVertex(vc, matrix, x0, y0 + h0, z0, 0.0F, 0.0F, r0, g0, b0);
               addVertex(vc, matrix, x1, y1 + h1, z1, 1.0F, 1.0F, r1, g1, b1);
               addVertex(vc, matrix, x0, y0 + h1, z0, 1.0F, 0.0F, r1, g1, b1);
            }
         }
      }
   }

   private static int lerpByte(int from, int to, float t) {
      return (int)Mth.lerp(t, (float)from, (float)to);
   }

   private static void addVertex(VertexConsumer vc, Matrix4f matrix, float x, float y, float z, float u, float v, int r, int g, int b) {
      vc.addVertex(matrix, x, y, z).setColor(r, g, b, 255).setUv(u, v).setLight(15728880);
   }

   private static int toByte(float value) {
      return (int)(Mth.clamp(value, 0.0F, 1.0F) * 255.0F);
   }

   public boolean shouldRender(CatalyticEruptionFieldEntity entity, Frustum frustum, double x, double y, double z) {
      return true;
   }

   public ResourceLocation getTextureLocation(CatalyticEruptionFieldEntity entity) {
      return ResourceLocation.withDefaultNamespace("textures/misc/white.png");
   }
}
