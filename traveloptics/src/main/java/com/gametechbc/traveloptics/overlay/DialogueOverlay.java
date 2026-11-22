package com.gametechbc.traveloptics.overlay;

import com.gametechbc.traveloptics.api.dialogue.DialogueCharacterDefinition;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.init.TravelopticsDialogueCharacters;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class DialogueOverlay {
   public static final String CHARACTER_PLAYER = "player";
   private static final ResourceLocation FRAME_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/frames/base_frame.png");
   private static boolean rightAligned() {
      return (Boolean)ClientConfig.inCombatDialogueRightAligned.get();
   }

   private static int verticalOffset() {
      return 50 + (Integer)ClientConfig.inCombatDialogueVerticalOffset.get();
   }
   private static final int FRAME_SIZE = 38;
   private static final int FRAME_SHEET_W = 32;
   private static final int FRAME_SHEET_H = 32;
   private static final float ICON_FILL_RATIO = 0.5F;
   private static final float FRAME_SCALE = 1.1875F;
   private static final int BUBBLE_CORNER_CLIP = 5;
   private static final int BUBBLE_PADDING_X = 8;
   private static final int BUBBLE_PADDING_Y = 7;
   private static final int BUBBLE_MIN_WIDTH = 90;
   private static final int BUBBLE_MAX_WIDTH = 200;
   private static final int MARGIN_X = 8;
   private static final int MARGIN_Y = 8;
   private static final int ICON_TO_BUBBLE_GAP = 4;
   private static final int ENTRY_SPACING = 10;
   private static final int MAX_VISIBLE_ENTRIES = 2;
   private static final int PILL_PADDING_X = 4;
   private static final int PILL_HEIGHT = 13;
   private static final int SKIN_FACE_U = 8;
   private static final int SKIN_FACE_V = 8;
   private static final int SKIN_FACE_SIZE = 8;
   private static final int SKIN_HAT_U = 40;
   private static final int SKIN_HAT_V = 8;
   private static final int SKIN_SHEET = 64;
   private static final int PLAYER_NAME_COLOR = -6020;
   private static final int BUBBLE_BG_TOP = -266199531;
   private static final int BUBBLE_BG_BOTTOM = -267251704;
   private static final int BUBBLE_BORDER_LIGHT = -6020;
   private static final int BUBBLE_BORDER_DARK = -4684277;
   private static final int TEXT_COLOR_MSG = -4404;
   private static final Map<String, DialogueOverlay.ResolvedBubbleColors> COLOR_CACHE = new HashMap<>();
   private static final DialogueOverlay.ResolvedBubbleColors DEFAULT_COLORS = new DialogueOverlay.ResolvedBubbleColors(-266199531, -267251704, -6020, -4684277);
   private static final long INTRO_ANIM_MS = 300L;
   private static final long OUTRO_ANIM_MS = 250L;
   private static final long FADE_OUT_START_RATIO_NUMER = 4L;
   private static final long FADE_OUT_START_RATIO_DENOM = 5L;
   private static final Map<ResourceLocation, Integer> TEX_SIZE_CACHE = new HashMap<>();
   private static final LinkedList<DialogueOverlay.DialogueEntry> QUEUE = new LinkedList<>();

   public static void showDialogue(String characterId, Component message, int durationTicks) {
      long durationMs = (long)durationTicks * 50L;
      if (QUEUE.size() >= 2) {
         QUEUE.removeFirst();
      }

      QUEUE.addLast(new DialogueOverlay.DialogueEntry(characterId, message, durationMs));
   }

   public static void showPlayerDialogue(Component message, int durationTicks) {
      showDialogue("player", message, durationTicks);
   }

   @SubscribeEvent
   public static void onRenderOverlay(Post event) {
      if (event.getName() == VanillaGuiLayers.CROSSHAIR) {
         if (!QUEUE.isEmpty()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
               QUEUE.removeIf(DialogueOverlay.DialogueEntry::isExpired);
               if (!QUEUE.isEmpty()) {
                  GuiGraphics graphics = event.getGuiGraphics();
                  int currentY = 8 + verticalOffset();

                  for (int i = QUEUE.size() - 1; i >= 0; i--) {
                     currentY = renderEntry(graphics, mc, QUEUE.get(i), currentY);
                     currentY += 10;
                  }
               }
            }
         }
      }
   }

   private static int renderEntry(GuiGraphics graphics, Minecraft mc, DialogueOverlay.DialogueEntry entry, int startY) {
      float scale = Math.min(entry.getIntroScale(), entry.getOutroScale());
      if (scale <= 0.01F) {
         return startY;
      } else {
         boolean isPlayer = "player".equals(entry.characterId);
         DialogueCharacterDefinition character = isPlayer ? null : TravelopticsDialogueCharacters.get(entry.characterId);
         int totalH = entry.totalH;
         int pillOverlap = 13;
         int screenW = mc.getWindow().getGuiScaledWidth();
         int iconX;
         int bubbleX;
         if (rightAligned()) {
            iconX = screenW - 8 - 38;
            bubbleX = iconX - 4 - entry.bubbleW;
         } else {
            iconX = 8;
            bubbleX = 50;
         }

         int bubbleY = startY + pillOverlap + (totalH - pillOverlap - entry.bubbleH) / 2;
         int iconY = bubbleY + entry.bubbleH / 2 - 19;
         float pivotX = rightAligned() ? (float)(screenW - 8) : 8.0F;
         graphics.pose().pushPose();
         if (scale != 1.0F) {
            graphics.pose().translate(pivotX, (float)startY + (float)totalH * 0.5F, 0.0F);
            graphics.pose().scale(scale, scale, 1.0F);
            graphics.pose().translate(-pivotX, -((float)startY + (float)totalH * 0.5F), 0.0F);
         }

         DialogueOverlay.ResolvedBubbleColors col = isPlayer ? DEFAULT_COLORS : resolveColors(character);
         if (isPlayer) {
            renderPlayerFrame(graphics, mc, iconX, iconY);
         } else {
            renderIconFrame(graphics, mc, character, iconX, iconY);
         }

         if (isPlayer) {
            renderPlayerBubble(graphics, mc, entry.lines, bubbleX, bubbleY, entry.bubbleW, entry.bubbleH, col);
         } else {
            renderBubble(graphics, mc, character, entry.lines, bubbleX, bubbleY, entry.bubbleW, entry.bubbleH, col);
         }

         String pillName = isPlayer
            ? (mc.player != null ? mc.player.getName().getString() : null)
            : (character != null ? character.getDisplayName().getString() : null);
         int pillColor = isPlayer ? -6020 : (character != null ? character.getNameColor() : -6020);
         if (pillName != null) {
            int pillX = rightAligned() ? bubbleX + entry.bubbleW - 5 - (mc.font.width(pillName) + 8) : bubbleX + 5;
            drawNamePill(graphics, mc, pillName, pillColor, pillX, bubbleY - pillOverlap, col);
         }

         graphics.pose().popPose();
         return startY + totalH;
      }
   }

   private static void renderPlayerFrame(GuiGraphics graphics, Minecraft mc, int x, int y) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      if (mc.player != null) {
         ResourceLocation skin = mc.player.getSkin().texture();
         float cx = (float)x + 19.0F;
         float cy = (float)y + 19.0F;
         int renderSize = 19;
         int half = renderSize / 2;
         graphics.pose().pushPose();
         graphics.pose().translate(cx - (float)half, cy - (float)half, 0.0F);
         graphics.blit(skin, 0, 0, renderSize, renderSize, 8.0F, 8.0F, 8, 8, 64, 64);
         graphics.blit(skin, 0, 0, renderSize, renderSize, 40.0F, 8.0F, 8, 8, 64, 64);
         graphics.pose().popPose();
      }

      graphics.pose().pushPose();
      graphics.pose().translate((float)x, (float)y, 0.0F);
      graphics.pose().scale(1.1875F, 1.1875F, 1.0F);
      graphics.blit(FRAME_TEXTURE, 0, 0, 0.0F, 0.0F, 32, 32, 32, 32);
      graphics.pose().popPose();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   private static void renderIconFrame(GuiGraphics graphics, Minecraft mc, DialogueCharacterDefinition character, int x, int y) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      if (character != null && character.getIconTexture() != null) {
         ResourceLocation icon = character.getIconTexture();
         int texSize = TEX_SIZE_CACHE.computeIfAbsent(icon, loc -> {
            try {
               Optional<Resource> res = mc.getResourceManager().getResource(loc);
               if (res.isEmpty()) {
                  return -1;
               } else {
                  Integer var5x;
                  try (InputStream s = res.get().open()) {
                     BufferedImage img = ImageIO.read(s);
                     var5x = img != null ? img.getWidth() : -1;
                  }

                  return var5x;
               }
            } catch (Exception var8x) {
               return -1;
            }
         });
         if (texSize > 0) {
            float cx = (float)x + 19.0F;
            float cy = (float)y + 19.0F;
            float iconScale = 19.0F / (float)texSize;
            int half = texSize / 2;
            graphics.pose().pushPose();
            graphics.pose().translate(cx, cy, 0.0F);
            graphics.pose().scale(iconScale, iconScale, 1.0F);
            graphics.blit(icon, -half, -half, 0.0F, 0.0F, texSize, texSize, texSize, texSize);
            graphics.pose().popPose();
         }
      }

      if (character != null && character.hasCustomFrame()) {
         int sw = character.getCustomFrameSheetW();
         int sh = character.getCustomFrameSheetH();
         float fscale = 38.0F / (float)sw;
         graphics.pose().pushPose();
         graphics.pose().translate((float)x, (float)y, 0.0F);
         graphics.pose().scale(fscale, fscale, 1.0F);
         graphics.blit(character.getCustomFrameTexture(), 0, 0, 0.0F, 0.0F, sw, sh, sw, sh);
         graphics.pose().popPose();
      } else {
         graphics.pose().pushPose();
         graphics.pose().translate((float)x, (float)y, 0.0F);
         graphics.pose().scale(1.1875F, 1.1875F, 1.0F);
         graphics.blit(FRAME_TEXTURE, 0, 0, 0.0F, 0.0F, 32, 32, 32, 32);
         graphics.pose().popPose();
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   private static void renderPlayerBubble(
      GuiGraphics graphics, Minecraft mc, List<String> lines, int x, int y, int w, int h, DialogueOverlay.ResolvedBubbleColors col
   ) {
      drawBubbleGeometry(graphics, x, y, w, h, col);
      int textX = x + 8;
      int textY = y + 7;

      for (String line : lines) {
         graphics.drawString(mc.font, line, textX, textY, -4404, false);
         textY += 9 + 1;
      }
   }

   private static void renderBubble(
      GuiGraphics graphics,
      Minecraft mc,
      DialogueCharacterDefinition character,
      List<String> lines,
      int x,
      int y,
      int w,
      int h,
      DialogueOverlay.ResolvedBubbleColors col
   ) {
      drawBubbleGeometry(graphics, x, y, w, h, col);
      int textX = x + 8;
      int textY = y + 7;

      for (String line : lines) {
         graphics.drawString(mc.font, line, textX, textY, -4404, false);
         textY += 9 + 1;
      }
   }

   private static void drawNamePill(GuiGraphics graphics, Minecraft mc, String name, int nameColor, int x, int y, DialogueOverlay.ResolvedBubbleColors col) {
      int textW = mc.font.width(name);
      int pillW = textW + 8;
      float bgR = col.bgTopR;
      float bgG = col.bgTopG;
      float bgB = col.bgTopB;
      float bgA = 1.0F;
      float brR = col.bdrLtR;
      float brG = col.bdrLtG;
      float brB = col.bdrLtB;
      float brA = col.bdrLtA;
      float bdR = col.bdrDkR;
      float bdG = col.bdrDkG;
      float bdB = col.bdrDkB;
      float bdA = col.bdrDkA;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Matrix4f m = graphics.pose().last().pose();
      BufferBuilder buf = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buf.addVertex(m, (float)x, (float)y, 0.0F).setColor(bgR, bgG, bgB, bgA);
      buf.addVertex(m, (float)x, (float)(y + 13), 0.0F).setColor(bgR, bgG, bgB, bgA);
      buf.addVertex(m, (float)(x + pillW), (float)(y + 13), 0.0F).setColor(bgR, bgG, bgB, bgA);
      buf.addVertex(m, (float)(x + pillW), (float)y, 0.0F).setColor(bgR, bgG, bgB, bgA);
      buf.addVertex(m, (float)x, (float)y, 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)x, (float)(y + 1), 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)(x + pillW), (float)(y + 1), 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)(x + pillW), (float)y, 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)x, (float)(y + 13 - 1), 0.0F).setColor(bdR, bdG, bdB, bdA);
      buf.addVertex(m, (float)x, (float)(y + 13), 0.0F).setColor(bdR, bdG, bdB, bdA);
      buf.addVertex(m, (float)(x + pillW), (float)(y + 13), 0.0F).setColor(bdR, bdG, bdB, bdA);
      buf.addVertex(m, (float)(x + pillW), (float)(y + 13 - 1), 0.0F).setColor(bdR, bdG, bdB, bdA);
      buf.addVertex(m, (float)x, (float)y, 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)x, (float)(y + 13), 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)(x + 1), (float)(y + 13), 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)(x + 1), (float)y, 0.0F).setColor(brR, brG, brB, brA);
      buf.addVertex(m, (float)(x + pillW - 1), (float)y, 0.0F).setColor(bdR, bdG, bdB, bdA);
      buf.addVertex(m, (float)(x + pillW - 1), (float)(y + 13), 0.0F).setColor(bdR, bdG, bdB, bdA);
      buf.addVertex(m, (float)(x + pillW), (float)(y + 13), 0.0F).setColor(bdR, bdG, bdB, bdA);
      buf.addVertex(m, (float)(x + pillW), (float)y, 0.0F).setColor(bdR, bdG, bdB, bdA);
      BufferUploader.drawWithShader(buf.build());
      RenderSystem.disableBlend();
      int textY = y + (13 - 9) / 2;
      graphics.drawString(mc.font, name, x + 4, textY, nameColor, false);
   }

   private static void drawBubbleGeometry(GuiGraphics graphics, int x, int y, int w, int h, DialogueOverlay.ResolvedBubbleColors col) {
      int c = 5;
      int ic = c - 1;
      int ix = x + 2;
      int iy = y + 2;
      int iw = w - 4;
      int ih = h - 4;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Matrix4f m = graphics.pose().last().pose();
      BufferBuilder buf = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buf.addVertex(m, (float)(x + c), (float)y, 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + c), (float)(y + h), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + w - c), (float)y, 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)x, (float)(y + c), 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)x, (float)(y + h - c), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + c), (float)(y + h - c), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + c), (float)(y + c), 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + c), 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h - c), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + w), (float)(y + h - c), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + w), (float)(y + c), 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + c), (float)y, 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + c), (float)(y + c), 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + c), 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + w - c), (float)y, 0.0F).setColor(col.bgTopR, col.bgTopG, col.bgTopB, col.bgTopA);
      buf.addVertex(m, (float)(x + c), (float)(y + h - c), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + c), (float)(y + h), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h - c), 0.0F).setColor(col.bgBotR, col.bgBotG, col.bgBotB, col.bgBotA);
      emitBorder(buf, m, x, y, w, h, c, col.bdrLtR, col.bdrLtG, col.bdrLtB, col.bdrLtA, col.bdrDkR, col.bdrDkG, col.bdrDkB, col.bdrDkA);
      emitBorder(buf, m, ix, iy, iw, ih, ic, col.bdrLtR, col.bdrLtG, col.bdrLtB, col.bdrIltA, col.bdrDkR, col.bdrDkG, col.bdrDkB, col.bdrIdkA);
      BufferUploader.drawWithShader(buf.build());
      RenderSystem.disableBlend();
   }

   private static void emitBorder(
      BufferBuilder buf, Matrix4f m, int x, int y, int w, int h, int c, float ltR, float ltG, float ltB, float ltA, float dkR, float dkG, float dkB, float dkA
   ) {
      buf.addVertex(m, (float)(x + c), (float)y, 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + c), (float)(y + 1), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + 1), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c), (float)y, 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c), (float)(y + h - 1), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c), (float)(y + h), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h - 1), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)x, (float)(y + c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)x, (float)(y + h - c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + 1), (float)(y + h - c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + 1), (float)(y + c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - 1), (float)(y + c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - 1), (float)(y + h - c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w), (float)(y + h - c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w), (float)(y + c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)x, (float)(y + c - 1), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)x, (float)(y + c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + c), (float)(y + c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + c), (float)(y + c - 1), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + c - 1), (float)y, 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + c - 1), (float)(y + c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + c), (float)(y + c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + c), (float)y, 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + c - 1), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w), (float)(y + c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w), (float)(y + c - 1), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c), (float)y, 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c + 1), (float)(y + c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c + 1), (float)y, 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)x, (float)(y + h - c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)x, (float)(y + h - c + 1), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c), (float)(y + h - c + 1), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c), (float)(y + h - c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c - 1), (float)(y + h - c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c - 1), (float)(y + h), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c), (float)(y + h), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + c), (float)(y + h - c), 0.0F).setColor(dkR, dkG, dkB, dkA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h - c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h - c + 1), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w), (float)(y + h - c + 1), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w), (float)(y + h - c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h - c), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c), (float)(y + h), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c + 1), (float)(y + h), 0.0F).setColor(ltR, ltG, ltB, ltA);
      buf.addVertex(m, (float)(x + w - c + 1), (float)(y + h - c), 0.0F).setColor(ltR, ltG, ltB, ltA);
   }

   private static float easeOutBack(float t) {
      float c1 = 1.70158F;
      float c3 = 2.70158F;
      return 1.0F + 2.70158F * (float)Math.pow((double)(t - 1.0F), 3.0) + 1.70158F * (float)Math.pow((double)(t - 1.0F), 2.0);
   }

   private static List<String> wrapText(String text, Font font, int maxWidth) {
      List<String> result = new ArrayList<>();
      String[] words = text.split(" ");
      StringBuilder current = new StringBuilder();

      for (String word : words) {
         String test = current.isEmpty() ? word : current + " " + word;
         if (font.width(test) <= maxWidth) {
            if (!current.isEmpty()) {
               current.append(" ");
            }

            current.append(word);
         } else {
            if (!current.isEmpty()) {
               result.add(current.toString());
            }

            current = new StringBuilder(word);
         }
      }

      if (!current.isEmpty()) {
         result.add(current.toString());
      }

      return result;
   }

   private static DialogueOverlay.ResolvedBubbleColors resolveColors(DialogueCharacterDefinition character) {
      return character != null && character.hasCustomBubbleColors() ? COLOR_CACHE.computeIfAbsent(character.getId(), k -> {
         DialogueCharacterDefinition.BubbleColors bc = character.getBubbleColors();
         return new DialogueOverlay.ResolvedBubbleColors(bc.bgTop, bc.bgBottom, bc.borderLight, bc.borderDark);
      }) : DEFAULT_COLORS;
   }

   private static int computeMaxLineWidth(List<String> lines, Minecraft mc) {
      int max = 0;

      for (String l : lines) {
         max = Math.max(max, mc.font.width(l));
      }

      return max;
   }

   public static int applyAlpha(int color, float alpha) {
      int a = (int)(alpha * 255.0F) & 0xFF;
      return color & 16777215 | a << 24;
   }

   public static class DialogueEntry {
      public final String characterId;
      public final Component message;
      public final long durationMs;
      public final long startTime;
      final List<String> lines;
      final int bubbleW;
      final int bubbleH;
      final int totalH;
      final int nameLineHeight;

      public DialogueEntry(String characterId, Component message, long durationMs) {
         this.characterId = characterId;
         this.message = message;
         this.durationMs = durationMs;
         this.startTime = System.currentTimeMillis();
         Minecraft mc = Minecraft.getInstance();
         boolean isPlayer = "player".equals(characterId);
         DialogueCharacterDefinition character = isPlayer ? null : TravelopticsDialogueCharacters.get(characterId);
         this.lines = DialogueOverlay.wrapText(message.getString(), mc.font, 184);
         this.nameLineHeight = 0;
         int textH = this.lines.size() * (9 + 1);
         this.bubbleH = textH + 14;
         int bw = Math.max(90, DialogueOverlay.computeMaxLineWidth(this.lines, mc) + 16);
         if (isPlayer && mc.player != null) {
            bw = Math.max(bw, mc.font.width(mc.player.getName()) + 16);
         } else if (character != null) {
            bw = Math.max(bw, mc.font.width(character.getDisplayName()) + 16);
         }

         this.bubbleW = bw;
         this.totalH = Math.max(38, this.bubbleH + 13);
      }

      public float getAlpha() {
         long elapsed = System.currentTimeMillis() - this.startTime;
         if (elapsed >= this.durationMs) {
            return 0.0F;
         } else {
            long fadeStart = this.durationMs * 4L / 5L;
            return elapsed < fadeStart ? 1.0F : Math.max(0.0F, 1.0F - (float)(elapsed - fadeStart) / (float)(this.durationMs - fadeStart));
         }
      }

      public float getIntroScale() {
         long elapsed = System.currentTimeMillis() - this.startTime;
         return elapsed >= 300L ? 1.0F : DialogueOverlay.easeOutBack((float)elapsed / 300.0F);
      }

      public float getOutroScale() {
         long elapsed = System.currentTimeMillis() - this.startTime;
         long outroStart = this.durationMs - 250L;
         if (elapsed < outroStart) {
            return 1.0F;
         } else {
            return elapsed >= this.durationMs ? 0.0F : DialogueOverlay.easeOutBack(1.0F - (float)(elapsed - outroStart) / 250.0F);
         }
      }

      public boolean isExpired() {
         return System.currentTimeMillis() - this.startTime >= this.durationMs;
      }
   }

   private static class ResolvedBubbleColors {
      final float bgTopR;
      final float bgTopG;
      final float bgTopB;
      final float bgTopA;
      final float bgBotR;
      final float bgBotG;
      final float bgBotB;
      final float bgBotA;
      final float bdrLtR;
      final float bdrLtG;
      final float bdrLtB;
      final float bdrLtA;
      final float bdrDkR;
      final float bdrDkG;
      final float bdrDkB;
      final float bdrDkA;
      final float bdrIltA;
      final float bdrIdkA;

      ResolvedBubbleColors(int bgTop, int bgBottom, int borderLight, int borderDark) {
         this.bgTopR = (float)(bgTop >> 16 & 0xFF) / 255.0F;
         this.bgTopG = (float)(bgTop >> 8 & 0xFF) / 255.0F;
         this.bgTopB = (float)(bgTop & 0xFF) / 255.0F;
         this.bgTopA = (float)(bgTop >> 24 & 0xFF) / 255.0F;
         this.bgBotR = (float)(bgBottom >> 16 & 0xFF) / 255.0F;
         this.bgBotG = (float)(bgBottom >> 8 & 0xFF) / 255.0F;
         this.bgBotB = (float)(bgBottom & 0xFF) / 255.0F;
         this.bgBotA = (float)(bgBottom >> 24 & 0xFF) / 255.0F;
         this.bdrLtR = (float)(borderLight >> 16 & 0xFF) / 255.0F;
         this.bdrLtG = (float)(borderLight >> 8 & 0xFF) / 255.0F;
         this.bdrLtB = (float)(borderLight & 0xFF) / 255.0F;
         this.bdrLtA = (float)(borderLight >> 24 & 0xFF) / 255.0F;
         this.bdrDkR = (float)(borderDark >> 16 & 0xFF) / 255.0F;
         this.bdrDkG = (float)(borderDark >> 8 & 0xFF) / 255.0F;
         this.bdrDkB = (float)(borderDark & 0xFF) / 255.0F;
         this.bdrDkA = (float)(borderDark >> 24 & 0xFF) / 255.0F;
         this.bdrIltA = this.bdrLtA * 0.25F;
         this.bdrIdkA = this.bdrDkA * 0.15F;
      }
   }
}
