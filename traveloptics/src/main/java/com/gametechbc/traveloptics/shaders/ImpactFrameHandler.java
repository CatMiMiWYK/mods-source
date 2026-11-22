package com.gametechbc.traveloptics.shaders;

import com.gametechbc.traveloptics.api.client.shader.DirectPostShaderRenderer;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.network.ImpactFramePacket;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
@OnlyIn(Dist.CLIENT)
public class ImpactFrameHandler {
   private static DirectPostShaderRenderer shaderRenderer;
   private static List<ImpactFramePacket.Frame> frames;
   private static int ticks = 0;

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if ((Boolean)ClientConfig.enableImpactFrame.get() && event.getStage() == Stage.AFTER_LEVEL && shaderRenderer != null && frames != null) {
         Minecraft mc = Minecraft.getInstance();
         Player player = mc.player;
         if (player != null && !mc.isPaused()) {
            ImpactFramePacket.Frame frame = frames.get(ticks);
            shaderRenderer.setUniform("Threshold", frame.threshold());
            shaderRenderer.setUniform("ThresholdLerp", frame.softness());
            shaderRenderer.setUniform("ColorBleed", frame.colorBleed());
            shaderRenderer.setUniform("Aberration", frame.aberration());
            shaderRenderer.setUniform("Streak", frame.streak());
            shaderRenderer.setUniform("EffectMix", frame.effectMix());
            setColor("Highlight", frame.highlight());
            setColor("Shadow", frame.shadow());
            shaderRenderer.renderToScreen();
         }
      }
   }

   private static void setColor(String prefix, int rgb) {
      shaderRenderer.setUniform(prefix + "R", (float)(rgb >> 16 & 0xFF) / 255.0F);
      shaderRenderer.setUniform(prefix + "G", (float)(rgb >> 8 & 0xFF) / 255.0F);
      shaderRenderer.setUniform(prefix + "B", (float)(rgb & 0xFF) / 255.0F);
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      if (!Minecraft.getInstance().isPaused() && frames != null) {
         ticks++;
         if (ticks >= frames.size()) {
            clear();
         }
      }
   }

   public static void trigger(List<ImpactFramePacket.Frame> sequence) {
      if (sequence.isEmpty()) {
         clear();
      } else {
         frames = sequence;
         ticks = 0;
      }
   }

   public static void clear() {
      frames = null;
      ticks = 0;
   }

   public static void initializeShader(ResourceManager resourceManager) throws IOException {
      if (shaderRenderer != null) {
         shaderRenderer.close();
      }

      shaderRenderer = new DirectPostShaderRenderer(ResourceLocation.fromNamespaceAndPath("traveloptics", "shaders/post/impact_frame.json"));
      shaderRenderer.initialize(resourceManager);
   }

   public static void close() {
      if (shaderRenderer != null) {
         shaderRenderer.close();
         shaderRenderer = null;
      }
   }
}
