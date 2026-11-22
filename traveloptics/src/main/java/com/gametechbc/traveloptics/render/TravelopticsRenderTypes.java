package com.gametechbc.traveloptics.render;

import com.mojang.blaze3d.vertex.BufferUploader;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TravelopticsRenderTypes extends RenderType {
   public static final Function<ResourceLocation, RenderType> GLOWING_BEAM = Util.memoize(
      texture -> {
         CompositeState renderState = CompositeState.builder()
            .setShaderState(RENDERTYPE_EYES_SHADER)
            .setTextureState(new TextureStateShard(texture, false, false))
            .setTransparencyState(ADDITIVE_TRANSPARENCY)
            .setOutputState(ITEM_ENTITY_TARGET)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setWriteMaskState(COLOR_WRITE)
            .setOverlayState(OVERLAY)
            .createCompositeState(true);
         return create("glowing_beam", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 1536, true, true, renderState);
      }
   );
   private static final RenderType CIRCLE_INDICATOR = create(
      "circle_indicator",
      DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
      Mode.TRIANGLES,
      256,
      false,
      true,
      CompositeState.builder()
         .setShaderState(POSITION_COLOR_TEX_LIGHTMAP_SHADER)
         .setTextureState(new TextureStateShard(ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png"), false, false))
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(NO_CULL)
         .setLightmapState(LIGHTMAP)
         .setWriteMaskState(COLOR_WRITE)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .createCompositeState(true)
   );
   public static final Function<ResourceLocation, RenderType> TRAIL_DEPTH = Util.memoize(
      texture -> {
         CompositeState renderState = CompositeState.builder()
            .setShaderState(RENDERTYPE_EYES_SHADER)
            .setTextureState(new TextureStateShard(texture, false, false))
            .setTransparencyState(ADDITIVE_TRANSPARENCY)
            .setOutputState(ITEM_ENTITY_TARGET)
            .setLightmapState(LIGHTMAP)
            .setCullState(NO_CULL)
            .setOverlayState(OVERLAY)
            .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
            .createCompositeState(true);
         return create("trail_depth", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 1536, true, true, renderState);
      }
   );
   private static final ResourceLocation END_SKY_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/end_sky.png");
   private static final ResourceLocation END_PORTAL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_portal.png");
   public static final RenderType END_PORTAL_SKY = create(
      "end_portal_visual_sky",
      DefaultVertexFormat.NEW_ENTITY,
      Mode.TRIANGLES,
      256,
      false,
      false,
      CompositeState.builder()
         .setShaderState(RENDERTYPE_EYES_SHADER)
         .setTextureState(new TextureStateShard(END_SKY_LOCATION, false, false))
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(NO_CULL)
         .setLightmapState(LIGHTMAP)
         .setOverlayState(OVERLAY)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   public static final Function<ResourceLocation, RenderType> END_PORTAL_LAYER = Util.memoize(
      texture -> create(
            "end_portal_visual_layer",
            DefaultVertexFormat.NEW_ENTITY,
            Mode.TRIANGLES,
            256,
            false,
            false,
            CompositeState.builder()
               .setShaderState(RENDERTYPE_EYES_SHADER)
               .setTextureState(new TextureStateShard(texture, false, false))
               .setTransparencyState(ADDITIVE_TRANSPARENCY)
               .setCullState(NO_CULL)
               .setLightmapState(LIGHTMAP)
               .setOverlayState(OVERLAY)
               .setWriteMaskState(COLOR_WRITE)
               .createCompositeState(false)
         )
   );
   private static final RenderType LASER_INDICATOR = create(
      "laser_indicator",
      DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
      Mode.TRIANGLES,
      256,
      false,
      true,
      CompositeState.builder()
         .setShaderState(POSITION_COLOR_TEX_LIGHTMAP_SHADER)
         .setTextureState(new TextureStateShard(ResourceLocation.withDefaultNamespace("textures/misc/white.png"), false, false))
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(NO_CULL)
         .setLightmapState(NO_LIGHTMAP)
         .setWriteMaskState(COLOR_DEPTH_WRITE)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .createCompositeState(false)
   );
   private static final RenderType SWORD_CUT = create(
      "sword_cut",
      DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
      Mode.TRIANGLES,
      2048,
      false,
      false,
      CompositeState.builder()
         .setShaderState(POSITION_COLOR_TEX_LIGHTMAP_SHADER)
         .setTextureState(new TextureStateShard(ResourceLocation.withDefaultNamespace("textures/misc/white.png"), false, false))
         .setTransparencyState(ADDITIVE_TRANSPARENCY)
         .setCullState(NO_CULL)
         .setLightmapState(LIGHTMAP)
         .setWriteMaskState(COLOR_WRITE)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .createCompositeState(false)
   );
   public static final ParticleRenderType PARTICLE_RENDER_TYPE_OVERLAY = new ParticleRenderType() {
      public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
         RenderSystem.depthMask(false);
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(GameRenderer::getParticleShader);
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
         return tesselator.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
      }

      public void end(Tesselator tesselator) {
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
      }

      @Override
      public String toString() {
         return "jump_indicator_overlay";
      }
   };

   public TravelopticsRenderTypes(
      String name, VertexFormat format, Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState
   ) {
      super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
   }

   public static RenderType swordCut() {
      return SWORD_CUT;
   }

   public static RenderType laserIndicator() {
      return LASER_INDICATOR;
   }

   public static RenderType getEndPortalSky() {
      return END_PORTAL_SKY;
   }

   public static RenderType getEndPortalLayer() {
      return END_PORTAL_LAYER.apply(END_PORTAL_LOCATION);
   }

   public static RenderType getTrailDepth(ResourceLocation texture) {
      return TRAIL_DEPTH.apply(texture);
   }

   public static RenderType endPortalEffect(int layer) {
      return RenderType.endPortal();
   }

   public static RenderType circleIndicator() {
      return CIRCLE_INDICATOR;
   }

   public static RenderType getGlowingBeam(ResourceLocation texture) {
      return GLOWING_BEAM.apply(texture);
   }
}
