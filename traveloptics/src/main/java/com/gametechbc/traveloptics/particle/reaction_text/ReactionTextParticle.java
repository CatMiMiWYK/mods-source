package com.gametechbc.traveloptics.particle.reaction_text;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ReactionTextParticle extends Particle {
   private final String text;
   private final int colorStart;
   private final int colorEnd;
   private final float size;
   private final int[] charWidths;
   private final int textWidth;
   private final float startScale;
   private final float settleTicks;
   private final float staggerTicks;

   protected ReactionTextParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, ReactionTextParticleOptions options) {
      super(level, x, y, z);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.friction = 1.0F;
      this.lifetime = options.getDuration();
      this.text = Component.translatable(options.getText()).getString();
      this.colorStart = options.getColorStart();
      this.colorEnd = options.getColorEnd();
      this.size = options.getSize();
      Font font = Minecraft.getInstance().font;
      this.charWidths = new int[this.text.length()];
      int total = 0;

      for (int i = 0; i < this.charWidths.length; i++) {
         this.charWidths[i] = font.width(String.valueOf(this.text.charAt(i)));
         total += this.charWidths[i];
      }

      this.textWidth = total;
      this.startScale = options.getStartScale();
      this.settleTicks = (float)options.getIntroTicks() * 0.4F;
      this.staggerTicks = this.charWidths.length > 1 ? ((float)options.getIntroTicks() - this.settleTicks) / (float)(this.charWidths.length - 1) : 0.0F;
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTick) {
      float time = (float)this.age + partialTick;
      float fade = Mth.clamp(((float)this.lifetime - time) / 5.0F, 0.0F, 1.0F);
      if (fade > 0.02F) {
         Minecraft mc = Minecraft.getInstance();
         Font font = mc.font;
         double px = Mth.lerp((double)partialTick, this.xo, this.x) - camera.getPosition().x;
         double py = Mth.lerp((double)partialTick, this.yo, this.y) - camera.getPosition().y;
         double pz = Mth.lerp((double)partialTick, this.zo, this.z) - camera.getPosition().z;
         float scale = 0.025F * this.size;
         PoseStack pose = new PoseStack();
         pose.translate(px, py, pz);
         pose.mulPose(camera.rotation());
         pose.scale(-scale, -scale, scale);
         BufferSource bufferSource = mc.renderBuffers().bufferSource();
         float baseline = (float)(-9) / 2.0F;
         float cursor = (float)(-this.textWidth) / 2.0F;

         for (int i = 0; i < this.charWidths.length; i++) {
            float charTime = Mth.clamp((time - (float)i * this.staggerTicks) / this.settleTicks, 0.0F, 1.0F);
            if (charTime > 0.0F) {
               float eased = 1.0F - (1.0F - charTime) * (1.0F - charTime) * (1.0F - charTime);
               float charScale = Mth.lerp(eased, this.startScale, 1.0F);
               float alpha = fade * Mth.clamp(charTime * 2.5F, 0.0F, 1.0F);
               int packed = (int)(alpha * 255.0F) << 24 | this.gradientColor(i, time);
               pose.pushPose();
               pose.translate(cursor + (float)this.charWidths[i] / 2.0F, 0.0F, 0.0F);
               pose.scale(charScale, charScale, 1.0F);
               font.drawInBatch(
                  String.valueOf(this.text.charAt(i)),
                  (float)(-this.charWidths[i]) / 2.0F,
                  baseline,
                  packed,
                  true,
                  pose.last().pose(),
                  bufferSource,
                  DisplayMode.NORMAL,
                  0,
                  15728880
               );
               pose.popPose();
            }

            cursor += (float)this.charWidths[i];
         }

         bufferSource.endBatch();
      }
   }

   private int gradientColor(int index, float time) {
      int length = this.charWidths.length;
      float charPosition = length > 1 ? (float)index / (float)(length - 1) : 0.0F;
      float wave = time % 80.0F / 80.0F;
      float phase = (charPosition - wave + charPosition * 0.3F) % 1.0F;
      if (phase < 0.0F) {
         phase++;
      }

      float ratio = (float)(Math.sin((double)phase * Math.PI * 2.0 - (Math.PI / 2)) * 0.5 + 0.5);
      int r = (int)((float)(this.colorStart >> 16 & 0xFF) + (float)((this.colorEnd >> 16 & 0xFF) - (this.colorStart >> 16 & 0xFF)) * ratio);
      int g = (int)((float)(this.colorStart >> 8 & 0xFF) + (float)((this.colorEnd >> 8 & 0xFF) - (this.colorStart >> 8 & 0xFF)) * ratio);
      int b = (int)((float)(this.colorStart & 0xFF) + (float)((this.colorEnd & 0xFF) - (this.colorStart & 0xFF)) * ratio);
      return r << 16 | g << 8 | b;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.CUSTOM;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<ReactionTextParticleOptions> {
      public Particle createParticle(ReactionTextParticleOptions options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
         return new ReactionTextParticle(level, x, y, z, xd, yd, zd, options);
      }
   }
}
