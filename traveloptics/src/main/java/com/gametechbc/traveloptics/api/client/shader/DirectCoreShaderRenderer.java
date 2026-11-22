package com.gametechbc.traveloptics.api.client.shader;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
@OnlyIn(Dist.CLIENT)
public class DirectCoreShaderRenderer {
   private static TextureTarget sceneCopy;
   private static final Matrix4f viewMatrix = new Matrix4f();
   private static final Matrix4f projMatrix = new Matrix4f();
   private static boolean capturePending;
   private static boolean captured;
   private static boolean depthRestored;
   private final Supplier<ShaderInstance> shaderSupplier;
   private Matrix4f prevProj;
   private VertexSorting prevSorting;

   public DirectCoreShaderRenderer(Supplier<ShaderInstance> shaderSupplier) {
      this.shaderSupplier = shaderSupplier;
   }

   public static void requestCapture() {
      capturePending = true;
   }

   private static void checkTargetSize(RenderTarget main) {
      if (sceneCopy == null || sceneCopy.width != main.width || sceneCopy.height != main.height) {
         if (sceneCopy != null) {
            sceneCopy.destroyBuffers();
         }

         sceneCopy = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onCaptureStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_PARTICLES) {
         depthRestored = false;
         if (!capturePending) {
            captured = false;
         } else {
            viewMatrix.set(event.getPoseStack().last().pose());
            projMatrix.set(event.getProjectionMatrix());
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            checkTargetSize(main);
            int boundDrawFbo = GL11.glGetInteger(36006);
            int boundReadFbo = GL11.glGetInteger(36010);
            GlStateManager._glBindFramebuffer(36008, boundDrawFbo);
            GlStateManager._bindTexture(sceneCopy.getDepthTextureId());
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, main.width, main.height);
            GlStateManager._bindTexture(0);
            GlStateManager._glBindFramebuffer(36009, boundDrawFbo);
            GlStateManager._glBindFramebuffer(36008, boundReadFbo);
            captured = true;
            capturePending = false;
         }
      }
   }

   public PoseStack begin(boolean depthTest, boolean depthWrite) {
      if (!captured) {
         return null;
      } else {
         ShaderInstance shader = this.shaderSupplier.get();
         if (shader == null) {
            return null;
         } else {
            Minecraft mc = Minecraft.getInstance();
            RenderTarget main = mc.getMainRenderTarget();
            if (depthTest && !depthRestored && sceneCopy != null) {
               GlStateManager._glBindFramebuffer(36008, sceneCopy.frameBufferId);
               GlStateManager._glBindFramebuffer(36009, main.frameBufferId);
               GL30.glBlitFramebuffer(0, 0, sceneCopy.width, sceneCopy.height, 0, 0, main.width, main.height, 256, 9728);
               depthRestored = true;
            }

            main.bindWrite(false);
            Window window = mc.getWindow();
            shader.safeGetUniform("ScreenSize").set((float)window.getWidth(), (float)window.getHeight());
            shader.safeGetUniform("NearFar").set(0.05F, mc.gameRenderer.getDepthFar());
            shader.safeGetUniform("GameTime").set(RenderSystem.getShaderGameTime());
            this.prevProj = new Matrix4f(RenderSystem.getProjectionMatrix());
            this.prevSorting = RenderSystem.getVertexSorting();
            org.joml.Matrix4fStack mvStack = RenderSystem.getModelViewStack();
            mvStack.pushMatrix();
            mvStack.identity();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projMatrix, VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.setShader(this.shaderSupplier);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            if (depthTest) {
               RenderSystem.enableDepthTest();
               RenderSystem.depthFunc(515);
            } else {
               RenderSystem.disableDepthTest();
            }

            RenderSystem.depthMask(depthWrite);
            PoseStack poseStack = new PoseStack();
            poseStack.mulPose(viewMatrix);
            return poseStack;
         }
      }
   }

   public void end() {
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      RenderSystem.depthFunc(515);
      RenderSystem.enableCull();
      RenderSystem.getModelViewStack().popMatrix();
      RenderSystem.applyModelViewMatrix();
      if (this.prevProj != null) {
         RenderSystem.setProjectionMatrix(this.prevProj, this.prevSorting != null ? this.prevSorting : VertexSorting.DISTANCE_TO_ORIGIN);
         this.prevProj = null;
         this.prevSorting = null;
      }
   }

   public void copySceneColor() {
      RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
      checkTargetSize(main);
      GlStateManager._glBindFramebuffer(36008, main.frameBufferId);
      GlStateManager._glBindFramebuffer(36009, sceneCopy.frameBufferId);
      GL30.glBlitFramebuffer(0, 0, main.width, main.height, 0, 0, sceneCopy.width, sceneCopy.height, 16384, 9728);
      GlStateManager._glBindFramebuffer(36160, main.frameBufferId);
   }

   public void bindSceneSamplers() {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null && sceneCopy != null) {
         shader.setSampler("SceneSampler", sceneCopy.getColorTextureId());
         shader.setSampler("DepthSampler", sceneCopy.getDepthTextureId());
      }
   }

   public void setSampler(String name, int textureId) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.setSampler(name, textureId);
      }
   }

   public void setSampler(String name, ResourceLocation location) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.setSampler(name, Minecraft.getInstance().getTextureManager().getTexture(location).getId());
      }
   }

   public void setUniform(String name, int value) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.safeGetUniform(name).set(value);
      }
   }

   public void setUniform(String name, float value) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.safeGetUniform(name).set(value);
      }
   }

   public void setUniform(String name, float v1, float v2) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.safeGetUniform(name).set(v1, v2);
      }
   }

   public void setUniform(String name, float v1, float v2, float v3) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.safeGetUniform(name).set(v1, v2, v3);
      }
   }

   public void setUniform(String name, float v1, float v2, float v3, float v4) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.safeGetUniform(name).set(v1, v2, v3, v4);
      }
   }

   public void setUniform(String name, Matrix4f matrix) {
      ShaderInstance shader = this.shaderSupplier.get();
      if (shader != null) {
         shader.safeGetUniform(name).set(matrix);
      }
   }

   public void setColorUniform(String name, int rgb) {
      this.setUniform(name, (float)(rgb >> 16 & 0xFF) / 255.0F, (float)(rgb >> 8 & 0xFF) / 255.0F, (float)(rgb & 0xFF) / 255.0F);
   }

   public static Matrix4f getViewMatrix() {
      return new Matrix4f(viewMatrix);
   }

   public static Matrix4f getProjMatrix() {
      return new Matrix4f(projMatrix);
   }

   public static void close() {
      if (sceneCopy != null) {
         sceneCopy.destroyBuffers();
         sceneCopy = null;
      }

      captured = false;
      capturePending = false;
      depthRestored = false;
   }
}
