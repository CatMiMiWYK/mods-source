package com.gametechbc.traveloptics.api.client.shader;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DirectPostShaderRenderer {
   private PostChain postChain;
   private RenderTarget tempTarget;
   private final ResourceLocation postShaderLocation;
   private int lastWidth = -1;
   private int lastHeight = -1;

   public DirectPostShaderRenderer(ResourceLocation postShaderLocation) {
      this.postShaderLocation = postShaderLocation;
   }

   public void initialize(ResourceManager resourceManager) throws IOException {
      if (this.postChain != null) {
         this.postChain.close();
      }

      if (this.tempTarget != null) {
         this.tempTarget.destroyBuffers();
      }

      Minecraft mc = Minecraft.getInstance();
      this.postChain = new PostChain(mc.getTextureManager(), resourceManager, mc.getMainRenderTarget(), this.postShaderLocation);
      this.lastWidth = mc.getWindow().getWidth();
      this.lastHeight = mc.getWindow().getHeight();
      this.postChain.resize(this.lastWidth, this.lastHeight);
      this.tempTarget = new RenderTarget(true) {
      };
      this.tempTarget.createBuffers(this.lastWidth, this.lastHeight, Minecraft.ON_OSX);
   }

   public void renderToScreen() {
      if (this.postChain != null) {
         Minecraft mc = Minecraft.getInstance();
         if (this.lastWidth != mc.getWindow().getWidth() || this.lastHeight != mc.getWindow().getHeight()) {
            this.resize(mc.getWindow().getWidth(), mc.getWindow().getHeight());
         }

         RenderTarget mainTarget = mc.getMainRenderTarget();
         mainTarget.bindRead();
         this.tempTarget.bindWrite(false);
         GlStateManager._glBlitFrameBuffer(0, 0, mainTarget.width, mainTarget.height, 0, 0, this.tempTarget.width, this.tempTarget.height, 256, 9728);
         mainTarget.bindWrite(false);
         this.postChain.process(mc.getTimer().getGameTimeDeltaPartialTick(false));
         mainTarget.unbindWrite();
         mc.getMainRenderTarget().bindWrite(true);
      }
   }

   private void resize(int width, int height) {
      if (this.postChain != null) {
         this.postChain.resize(width, height);
      }

      if (this.tempTarget != null) {
         this.tempTarget.resize(width, height, Minecraft.ON_OSX);
      }

      this.lastWidth = width;
      this.lastHeight = height;
   }

   public void setUniform(String name, float value) {
      if (this.postChain != null) {
         this.postChain.setUniform(name, value);
      }
   }

   public void setUniform(String name, float value1, float value2) {
      if (this.postChain != null) {
         this.postChain.setUniform(name, value1);
      }
   }

   public void close() {
      if (this.postChain != null) {
         this.postChain.close();
         this.postChain = null;
      }

      if (this.tempTarget != null) {
         this.tempTarget.destroyBuffers();
         this.tempTarget = null;
      }
   }
}
