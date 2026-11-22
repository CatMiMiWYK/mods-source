package com.gametechbc.traveloptics.overlay.weapon_overlay;

import com.gametechbc.traveloptics.data_manager.PlasmaCoreManager;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.bossweapon.mechanized_wraithblade.MechanizedWraithbladeItem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class MechanizedWraithbladeOverlay {
   private static final ResourceLocation WEAPON_SILHOUETTE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/weapon/mechanized_wraithblade_silhouette.png");
   private static final int HUD_WIDTH = 200;
   private static final int HUD_HEIGHT = 70;
   private static final int MARGIN = 20;

   public static void render(GuiGraphics guiGraphics, Player player, int screenWidth, int screenHeight) {
      if (player != null) {
         ItemStack mainHand = player.getMainHandItem();
         if (isMechanizedWraithblade(mainHand)) {
            int currentPlasma = PlasmaCoreManager.getPlasmaCore(mainHand);
            int maxPlasma = 250;
            float currentDamage = MechanizedWraithbladeItem.getLaserBaseDamage(mainHand);
            int startX = screenWidth - 200 - 20;
            int startY = screenHeight - 70 - 20;
            PoseStack poseStack = guiGraphics.pose();
            poseStack.pushPose();
            renderTacticalHUD(guiGraphics, startX, startY, currentPlasma, maxPlasma, currentDamage);
            poseStack.popPose();
         }
      }
   }

   private static boolean isMechanizedWraithblade(ItemStack stack) {
      return stack.is((Item)TravelopticsItems.MECHANIZED_WRAITHBLADE.get())
         || stack.is((Item)TravelopticsItems.MECHANIZED_WRAITHBLADE_LEVEL_ONE.get())
         || stack.is((Item)TravelopticsItems.MECHANIZED_WRAITHBLADE_LEVEL_TWO.get())
         || stack.is((Item)TravelopticsItems.MECHANIZED_WRAITHBLADE_LEVEL_THREE.get());
   }

   private static void renderTacticalHUD(GuiGraphics guiGraphics, int x, int y, int plasma, int maxPlasma, float damage) {
      renderFrame(guiGraphics, x, y, 200, 70, plasma, maxPlasma);
      renderPlasmaBar(guiGraphics, x + 8, y + 25, 120, plasma, maxPlasma);
      renderChargingIndicator(guiGraphics, x + 8, y + 35, 120);
      renderLabels(guiGraphics, x, y, plasma, maxPlasma, damage);
      renderWeaponSilhouette(guiGraphics, x + 200 - 72, y + 42);
   }

   private static void renderFrame(GuiGraphics guiGraphics, int x, int y, int width, int height, int plasma, int maxPlasma) {
      float plasmaRatio = (float)plasma / (float)maxPlasma;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Matrix4f matrix = guiGraphics.pose().last().pose();
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int frameTop = lerpColor(-268435456, -14407630, plasmaRatio * 0.3F);
      int frameBottom = lerpColor(-535159260, -14011846, plasmaRatio * 0.3F);
      addVerticalGradientQuad(buffer, matrix, x, y, x + width, y + height, frameTop, frameBottom);
      addVerticalGradientQuad(buffer, matrix, x + 1, y + 1, x + width - 1, y + height - 1, -401599978, -802936784);
      BufferUploader.drawWithShader(buffer.build());
      buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int borderColor = getPlasmaBorderColor(plasmaRatio);
      addColoredQuad(buffer, matrix, x, y, x + width, y + 1, borderColor);
      addColoredQuad(buffer, matrix, x, y + height - 1, x + width, y + height, borderColor);
      addColoredQuad(buffer, matrix, x, y, x + 1, y + height, borderColor);
      addColoredQuad(buffer, matrix, x + width - 1, y, x + width, y + height, borderColor);
      int accentColor = lerpColor(-1557701, -300259, plasmaRatio);
      int cornerSize = 6;
      addColoredQuad(buffer, matrix, x, y, x + cornerSize, y + 1, accentColor);
      addColoredQuad(buffer, matrix, x, y, x + 1, y + cornerSize, accentColor);
      addColoredQuad(buffer, matrix, x + width - cornerSize, y, x + width, y + 1, accentColor);
      addColoredQuad(buffer, matrix, x + width - 1, y, x + width, y + cornerSize, accentColor);
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
   }

   private static void renderPlasmaBar(GuiGraphics guiGraphics, int x, int y, int width, int plasma, int maxPlasma) {
      int barHeight = 6;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Matrix4f matrix = guiGraphics.pose().last().pose();
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      addColoredQuad(buffer, matrix, x, y, x + width, y + barHeight, -15065564);
      addColoredQuad(buffer, matrix, x + 1, y + 1, x + width - 1, y + barHeight - 1, -16777216);
      if (plasma > 0) {
         float fillRatio = (float)plasma / (float)maxPlasma;
         int fillWidth = (int)((float)(width - 2) * fillRatio);
         int fillColor = getPlasmaBarColor(fillRatio);
         addColoredQuad(buffer, matrix, x + 1, y + 1, x + 1 + fillWidth, y + barHeight - 1, fillColor);
         addColoredQuad(buffer, matrix, x + 1, y + 1, x + 1 + fillWidth, y + 2, addAlpha(fillColor, 0.8F));
         if (fillWidth > 3) {
            int edgeGlow = lerpColor(fillColor, -1, 0.6F);
            addColoredQuad(buffer, matrix, x + fillWidth - 1, y + 1, x + fillWidth + 1, y + barHeight - 1, edgeGlow);
         }

         if (plasma < 20 && plasma > 0 && System.currentTimeMillis() / 400L % 2L == 0L) {
            addColoredQuad(buffer, matrix, x, y, x + width, y + barHeight, 1085154100);
         }
      }

      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
   }

   private static void renderChargingIndicator(GuiGraphics guiGraphics, int x, int y, int width) {
      int barHeight = 3;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Matrix4f matrix = guiGraphics.pose().last().pose();
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      addColoredQuad(buffer, matrix, x, y, x + width, y + barHeight, -15065564);
      addColoredQuad(buffer, matrix, x + 1, y + 1, x + width - 1, y + barHeight - 1, -16777216);
      int readyColor = -11919585;
      addColoredQuad(buffer, matrix, x + 1, y + 1, x + width - 1, y + barHeight - 1, readyColor);
      long time = System.currentTimeMillis();
      float pulse = 0.15F + 0.08F * (float)Math.sin((double)time * 0.006);
      int borderGlow = (int)(pulse * 255.0F) << 24 | 15219515;
      addColoredQuad(buffer, matrix, x - 1, y - 1, x + width + 1, y + barHeight + 1, borderGlow);
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
   }

   private static void renderLabels(GuiGraphics guiGraphics, int x, int y, int plasma, int maxPlasma, float damage) {
      Minecraft mc = Minecraft.getInstance();
      Font font = mc.font;
      guiGraphics.drawString(font, "⚡ PLASMA", x + 12, y + 8, -4473925, true);
      String count = String.format("%d/%d", plasma, maxPlasma);
      int countColor = getPlasmaColor((float)plasma / (float)maxPlasma);
      int countWidth = font.width(count);
      guiGraphics.drawString(font, count, x + 200 - 8 - countWidth, y + 8, countColor, true);
      String damageText = String.format("DMG: %.1f", damage);
      int damageColor = getDamageColor(damage);
      guiGraphics.drawString(font, damageText, x + 8, y + 48, damageColor, true);
   }

   private static void renderWeaponSilhouette(GuiGraphics guiGraphics, int x, int y) {
      try {
         guiGraphics.blit(WEAPON_SILHOUETTE, x, y, 0.0F, 0.0F, 64, 23, 64, 23);
      } catch (Exception var4) {
         guiGraphics.drawString(Minecraft.getInstance().font, "\ud83d\udd2b", x, y, -1557701, true);
      }
   }

   private static void addColoredQuad(BufferBuilder buffer, Matrix4f matrix, int x1, int y1, int x2, int y2, int color) {
      float a = (float)(color >> 24 & 0xFF) / 255.0F;
      float r = (float)(color >> 16 & 0xFF) / 255.0F;
      float g = (float)(color >> 8 & 0xFF) / 255.0F;
      float b = (float)(color & 0xFF) / 255.0F;
      buffer.addVertex(matrix, (float)x1, (float)y1, 0.0F).setColor(r, g, b, a);
      buffer.addVertex(matrix, (float)x1, (float)y2, 0.0F).setColor(r, g, b, a);
      buffer.addVertex(matrix, (float)x2, (float)y2, 0.0F).setColor(r, g, b, a);
      buffer.addVertex(matrix, (float)x2, (float)y1, 0.0F).setColor(r, g, b, a);
   }

   private static void addVerticalGradientQuad(BufferBuilder buffer, Matrix4f matrix, int x1, int y1, int x2, int y2, int colorTop, int colorBottom) {
      float aTop = (float)(colorTop >> 24 & 0xFF) / 255.0F;
      float rTop = (float)(colorTop >> 16 & 0xFF) / 255.0F;
      float gTop = (float)(colorTop >> 8 & 0xFF) / 255.0F;
      float bTop = (float)(colorTop & 0xFF) / 255.0F;
      float aBottom = (float)(colorBottom >> 24 & 0xFF) / 255.0F;
      float rBottom = (float)(colorBottom >> 16 & 0xFF) / 255.0F;
      float gBottom = (float)(colorBottom >> 8 & 0xFF) / 255.0F;
      float bBottom = (float)(colorBottom & 0xFF) / 255.0F;
      buffer.addVertex(matrix, (float)x1, (float)y1, 0.0F).setColor(rTop, gTop, bTop, aTop);
      buffer.addVertex(matrix, (float)x1, (float)y2, 0.0F).setColor(rBottom, gBottom, bBottom, aBottom);
      buffer.addVertex(matrix, (float)x2, (float)y2, 0.0F).setColor(rBottom, gBottom, bBottom, aBottom);
      buffer.addVertex(matrix, (float)x2, (float)y1, 0.0F).setColor(rTop, gTop, bTop, aTop);
   }

   private static int lerpColor(int color1, int color2, float ratio) {
      ratio = Math.max(0.0F, Math.min(1.0F, ratio));
      int a1 = color1 >> 24 & 0xFF;
      int r1 = color1 >> 16 & 0xFF;
      int g1 = color1 >> 8 & 0xFF;
      int b1 = color1 & 0xFF;
      int a2 = color2 >> 24 & 0xFF;
      int r2 = color2 >> 16 & 0xFF;
      int g2 = color2 >> 8 & 0xFF;
      int b2 = color2 & 0xFF;
      int a = (int)((float)a1 + (float)(a2 - a1) * ratio);
      int r = (int)((float)r1 + (float)(r2 - r1) * ratio);
      int g = (int)((float)g1 + (float)(g2 - g1) * ratio);
      int b = (int)((float)b1 + (float)(b2 - b1) * ratio);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private static int addAlpha(int color, float alpha) {
      int a = (int)(alpha * 255.0F) << 24;
      return a | color & 16777215;
   }

   private static int getPlasmaBorderColor(float ratio) {
      if (ratio >= 1.0F) {
         return -300259;
      } else {
         return ratio > 0.7F ? -1557701 : -5364940;
      }
   }

   private static int getPlasmaBarColor(float ratio) {
      if (ratio >= 1.0F) {
         return -300259;
      } else if (ratio > 0.6F) {
         return -1557701;
      } else {
         return ratio > 0.2F ? -39373 : -5364940;
      }
   }

   private static int getPlasmaColor(float ratio) {
      if (ratio >= 1.0F) {
         return -300259;
      } else if (ratio > 0.6F) {
         return -1557701;
      } else {
         return ratio > 0.2F ? -300259 : -5364940;
      }
   }

   private static int getDamageColor(float damage) {
      if (damage >= 14.0F) {
         return -300259;
      } else if (damage >= 12.0F) {
         return -1557701;
      } else {
         return damage >= 10.0F ? -5364940 : -3355444;
      }
   }
}
