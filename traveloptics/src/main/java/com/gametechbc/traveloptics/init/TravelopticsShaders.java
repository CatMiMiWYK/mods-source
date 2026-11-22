package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.shaders.BossBreakHandler;
import com.gametechbc.traveloptics.shaders.ChromaticAberrationHandler;
import com.gametechbc.traveloptics.shaders.GradientCinematicHandler;
import com.gametechbc.traveloptics.shaders.HeatHazeHandler;
import com.gametechbc.traveloptics.shaders.ImpactFrameHandler;
import com.gametechbc.traveloptics.shaders.ParryImpactHandler;
import com.gametechbc.traveloptics.shaders.RadialBlurHandler;
import com.gametechbc.traveloptics.shaders.WaterDistortionHandler;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT},
   bus = EventBusSubscriber.Bus.MOD
)
@OnlyIn(Dist.CLIENT)
public class TravelopticsShaders {
   private static ShaderInstance blackHoleBackdrop;
   private static ShaderInstance lunarTide;
   private static ShaderInstance nodeLattice;
   private static ShaderInstance systemTransition;
   private static ShaderInstance challengeStar;
   private static ShaderInstance challengeBanner;
   private static ShaderInstance explosionBurst;
   private static ShaderInstance implosionBurst;
   private static ShaderInstance voidRiftPath;

   @SubscribeEvent
   public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener(new net.minecraft.server.packs.resources.SimplePreparableReloadListener<Void>() {
         protected Void prepare(net.minecraft.server.packs.resources.ResourceManager resourceManager, net.minecraft.util.profiling.ProfilerFiller profiler) {
            return null;
         }

         protected void apply(Void value, net.minecraft.server.packs.resources.ResourceManager resourceManager, net.minecraft.util.profiling.ProfilerFiller profiler) {
            TravelopticsShaders.reloadPostShaders(resourceManager);
         }
      });
   }

   private static void reloadPostShaders(ResourceManager resourceManager) {
      loadPostShader("radial_blur", resourceManager, RadialBlurHandler::initializeShader);
      loadPostShader("chromatic_aberration", resourceManager, ChromaticAberrationHandler::initializeShader);
      loadPostShader("heat_haze", resourceManager, HeatHazeHandler::initializeShader);
      loadPostShader("impact_frame", resourceManager, ImpactFrameHandler::initializeShader);
      loadPostShader("water_distortion", resourceManager, WaterDistortionHandler::initializeShader);
      loadPostShader("parry_impact", resourceManager, ParryImpactHandler::initializeShader);
      loadPostShader("gradient_cinematic", resourceManager, GradientCinematicHandler::initializeShader);
      loadPostShader("boss_break", resourceManager, BossBreakHandler::initializeShader);
   }

   private static void loadPostShader(String name, ResourceManager resourceManager, TravelopticsShaders.PostShaderInitializer initializer) {
      try {
         initializer.initialize(resourceManager);
      } catch (IOException var4) {
         TravelopticsMod.LOGGER.error("T.O Magic has failed to load post shader {}", name, var4);
      }
   }

   @SubscribeEvent
   public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
      event.registerShader(
         new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("traveloptics", "lunar_tide"), DefaultVertexFormat.POSITION_TEX),
         shader -> lunarTide = shader
      );
      event.registerShader(
         new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("traveloptics", "node_lattice"), DefaultVertexFormat.POSITION_TEX),
         shader -> nodeLattice = shader
      );
      event.registerShader(
         new ShaderInstance(
            event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("traveloptics", "system_transition"), DefaultVertexFormat.POSITION_TEX
         ),
         shader -> systemTransition = shader
      );
      event.registerShader(
         new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("traveloptics", "challenge_star"), DefaultVertexFormat.POSITION_TEX),
         shader -> challengeStar = shader
      );
      event.registerShader(
         new ShaderInstance(
            event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("traveloptics", "challenge_banner"), DefaultVertexFormat.POSITION_TEX
         ),
         shader -> challengeBanner = shader
      );
      event.registerShader(
         new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("traveloptics", "explosion_burst"), DefaultVertexFormat.POSITION_TEX),
         shader -> explosionBurst = shader
      );
      event.registerShader(
         new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("traveloptics", "implosion_burst"), DefaultVertexFormat.POSITION_TEX),
         shader -> implosionBurst = shader
      );
   }

   public static ShaderInstance getBlackHoleBackdrop() {
      return blackHoleBackdrop;
   }

   public static ShaderInstance getLunarTide() {
      return lunarTide;
   }

   public static ShaderInstance getNodeLattice() {
      return nodeLattice;
   }

   public static ShaderInstance getSystemTransition() {
      return systemTransition;
   }

   public static ShaderInstance getChallengeStar() {
      return challengeStar;
   }

   public static ShaderInstance getChallengeBanner() {
      return challengeBanner;
   }

   public static ShaderInstance getExplosionBurst() {
      return explosionBurst;
   }

   public static ShaderInstance getImplosionBurst() {
      return implosionBurst;
   }

   public static ShaderInstance getVoidRiftPath() {
      return voidRiftPath;
   }

   @FunctionalInterface
   private interface PostShaderInitializer {
      void initialize(ResourceManager var1) throws IOException;
   }
}
