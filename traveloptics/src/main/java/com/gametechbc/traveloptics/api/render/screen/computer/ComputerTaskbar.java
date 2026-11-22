package com.gametechbc.traveloptics.api.render.screen.computer;

import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ComputerTaskbar {
   private static final int HEIGHT = 32;
   private static final int BTN_H = 22;
   private static final int CORNER_CLIP = 3;
   private static final int EDGE_PADDING = 5;
   private static final int START_BTN_W = 40;
   private static final int POWER_BTN_W = 30;
   private static final int ICON_RENDER = 14;
   private static final int ENTRY_PADDING = 6;
   private static final int ENTRY_WIDTH = 26;
   private static final int ENTRY_GAP = 4;
   private static final int DIVIDER_MARGIN = 7;
   private static final int ACTIVE_DASH_H = 2;
   private static final int SCALE_BTN_W = 14;
   private static final int SCALE_LABEL_W = 46;
   private static final int POWER_HOVER_TOP = -530181871;
   private static final int POWER_HOVER_BOT = -532410095;
   private static final int POWER_HOVER_ICON = -39322;
   private int screenWidth;
   private int screenHeight;

   public ComputerTaskbar(int screenWidth, int screenHeight) {
      this.screenWidth = screenWidth;
      this.screenHeight = screenHeight;
   }

   public void resize(int screenWidth, int screenHeight) {
      this.screenWidth = screenWidth;
      this.screenHeight = screenHeight;
   }

   public int getHeight() {
      return 32;
   }

   public int getY() {
      return this.screenHeight - 32;
   }

   public void render(GuiGraphics graphics, List<ComputerWindow> windows, int mouseX, int mouseY, float alpha, boolean startMenuOpen, int uiScale) {
      int y = this.getY();
      int alphaI = (int)(alpha * 255.0F);
      int bgTop = TORenderUtils.applyAlpha(-266857976, alphaI);
      int bgBottom = TORenderUtils.applyAlpha(-267514874, alphaI);
      TORenderUtils.drawVerticalGradient(graphics, 0, y + 1, this.screenWidth, 31, bgTop, bgBottom);
      TORenderUtils.drawFadedRule(graphics, 0, y, this.screenWidth, TORenderUtils.applyAlpha(-6020, alphaI * 180 / 255));
      TORenderUtils.drawSolidRect(graphics, 0, y + 1, this.screenWidth, 1, TORenderUtils.applyAlpha(-4684277, alphaI * 120 / 255));
      this.renderStartButton(graphics, mouseX, mouseY, alphaI, startMenuOpen);
      this.drawDivider(graphics, 52, alphaI);
      this.drawDivider(graphics, this.scaleControlX() - 7, alphaI);
      this.renderScaleControl(graphics, mouseX, mouseY, alphaI, uiScale);
      this.renderWindowEntries(graphics, windows, mouseX, mouseY, alphaI);
      this.renderPowerButton(graphics, mouseX, mouseY, alphaI);
   }

   private void renderStartButton(GuiGraphics graphics, int mouseX, int mouseY, int alphaI, boolean menuOpen) {
      boolean lit = this.isStartButtonHovered(mouseX, mouseY) || menuOpen;
      int buttonY = this.buttonY();
      drawButtonFrame(graphics, 5, buttonY, 40, lit ? -533516763 : -534634987, lit ? -534634984 : -535687160, lit ? -86 : -6020, alphaI);
      int iconColor = TORenderUtils.applyAlpha(lit ? -1 : -6020, alphaI);
      this.drawMenuIcon(graphics, 20, buttonY + 7, iconColor);
   }

   private void renderScaleControl(GuiGraphics graphics, int mouseX, int mouseY, int alphaI, int uiScale) {
      Font font = Minecraft.getInstance().font;
      int labelX = this.scaleControlX() + 14;
      this.drawSignButton(graphics, this.scaleControlX(), this.isScaleDownHovered(mouseX, mouseY), false, alphaI);
      this.drawSignButton(graphics, labelX + 46, this.isScaleUpHovered(mouseX, mouseY), true, alphaI);
      Component label = Component.translatable("gui.traveloptics.computer.taskbar.scale", new Object[]{uiScale});
      graphics.drawString(font, label, labelX + (46 - font.width(label)) / 2, this.buttonY() + 7, TORenderUtils.applyAlpha(-6020, alphaI), false);
   }

   private void drawSignButton(GuiGraphics graphics, int x, boolean hovered, boolean plus, int alphaI) {
      int y = this.buttonY();
      drawButtonFrame(graphics, x, y, 14, hovered ? -533516763 : -534634987, hovered ? -534634984 : -535687160, hovered ? -86 : -6020, alphaI);
      int glyphSize = 8;
      int stroke = 2;
      int glyphX = x + (14 - glyphSize) / 2;
      int glyphY = y + (22 - glyphSize) / 2;
      int color = TORenderUtils.applyAlpha(hovered ? -1 : -6020, alphaI);
      TORenderUtils.drawSolidRect(graphics, glyphX, glyphY + (glyphSize - stroke) / 2, glyphSize, stroke, color);
      if (plus) {
         TORenderUtils.drawSolidRect(graphics, glyphX + (glyphSize - stroke) / 2, glyphY, stroke, glyphSize, color);
      }
   }

   private void renderWindowEntries(GuiGraphics graphics, List<ComputerWindow> windows, int mouseX, int mouseY, int alphaI) {
      int entryX = this.entriesStartX();
      int limit = this.entriesLimitX();
      int buttonY = this.buttonY();

      for (ComputerWindow window : windows) {
         if (!window.isClosed()) {
            if (entryX + 26 > limit) {
               break;
            }

            boolean active = !window.isMinimized();
            boolean hovered = isInside(mouseX, mouseY, entryX, buttonY, 26, 22);
            if (hovered || active) {
               drawButtonFrame(
                  graphics, entryX, buttonY, 26, active ? -533516763 : -870705648, active ? -534634984 : -871494648, active ? -6020 : -4684277, alphaI
               );
            }

            ResourceLocation icon = window.getIcon();
            if (icon != null) {
               TORenderUtils.drawTexturedRect(graphics, icon, entryX + 6, buttonY + 4, 14, 14, alphaI);
            }

            if (active) {
               int dashColor = TORenderUtils.applyAlpha(-6020, alphaI * 230 / 255);
               TORenderUtils.drawSolidRect(graphics, entryX + 4, this.getY() + 32 - 2 - 2, 18, 2, dashColor);
            }

            entryX += 30;
         }
      }
   }

   private void renderPowerButton(GuiGraphics graphics, int mouseX, int mouseY, int alphaI) {
      boolean hovered = this.isPowerButtonHovered(mouseX, mouseY);
      int buttonX = this.powerButtonX();
      int buttonY = this.buttonY();
      drawButtonFrame(graphics, buttonX, buttonY, 30, hovered ? -530181871 : -534634987, hovered ? -532410095 : -535687160, hovered ? -86 : -6020, alphaI);
      int iconColor = TORenderUtils.applyAlpha(hovered ? -39322 : -6020, alphaI);
      this.drawPowerIcon(graphics, buttonX + 11, buttonY + 7, iconColor);
   }

   private static void drawButtonFrame(GuiGraphics graphics, int x, int y, int buttonWidth, int topColor, int bottomColor, int borderLight, int alphaI) {
      TORenderUtils.drawClippedGradientRect(
         graphics, x, y, buttonWidth, 22, 3, TORenderUtils.applyAlpha(topColor, alphaI), TORenderUtils.applyAlpha(bottomColor, alphaI)
      );
      TORenderUtils.drawClippedBorder(
         graphics, x, y, buttonWidth, 22, 3, TORenderUtils.applyAlpha(borderLight, alphaI), TORenderUtils.applyAlpha(-4684277, alphaI)
      );
   }

   private void drawDivider(GuiGraphics graphics, int x, int alphaI) {
      TORenderUtils.drawVerticalGradient(
         graphics, x, this.getY() + 7, 1, 18, TORenderUtils.applyAlpha(-6020, alphaI * 90 / 255), TORenderUtils.applyAlpha(-4684277, alphaI * 60 / 255)
      );
   }

   private void drawMenuIcon(GuiGraphics graphics, int x, int y, int color) {
      TORenderUtils.drawSolidRect(graphics, x, y, 9, 1, color);
      TORenderUtils.drawSolidRect(graphics, x, y + 3, 9, 1, color);
      TORenderUtils.drawSolidRect(graphics, x, y + 6, 9, 1, color);
   }

   private void drawPowerIcon(GuiGraphics graphics, int x, int y, int color) {
      TORenderUtils.drawSolidRect(graphics, x + 3, y, 1, 4, color);
      TORenderUtils.drawSolidRect(graphics, x + 1, y + 1, 1, 1, color);
      TORenderUtils.drawSolidRect(graphics, x + 5, y + 1, 1, 1, color);
      TORenderUtils.drawSolidRect(graphics, x, y + 2, 1, 4, color);
      TORenderUtils.drawSolidRect(graphics, x + 6, y + 2, 1, 4, color);
      TORenderUtils.drawSolidRect(graphics, x + 1, y + 6, 5, 1, color);
   }

   private int buttonY() {
      return this.getY() + 5;
   }

   private int scaleControlX() {
      return this.powerButtonX() - 14 - 74;
   }

   private int entriesStartX() {
      return 59;
   }

   private int entriesLimitX() {
      return this.scaleControlX() - 7;
   }

   private int powerButtonX() {
      return this.screenWidth - 5 - 30;
   }

   private static boolean isInside(int mouseX, int mouseY, int x, int y, int boxWidth, int boxHeight) {
      return mouseX >= x && mouseX <= x + boxWidth && mouseY >= y && mouseY <= y + boxHeight;
   }

   public boolean isStartButtonHovered(int mouseX, int mouseY) {
      return isInside(mouseX, mouseY, 5, this.buttonY(), 40, 22);
   }

   public boolean isScaleDownHovered(int mouseX, int mouseY) {
      return isInside(mouseX, mouseY, this.scaleControlX(), this.buttonY(), 14, 22);
   }

   public boolean isScaleUpHovered(int mouseX, int mouseY) {
      return isInside(mouseX, mouseY, this.scaleControlX() + 14 + 46, this.buttonY(), 14, 22);
   }

   public boolean isPowerButtonHovered(int mouseX, int mouseY) {
      return isInside(mouseX, mouseY, this.powerButtonX(), this.buttonY(), 30, 22);
   }

   public ComputerWindow getWindowEntryAt(int mouseX, int mouseY, List<ComputerWindow> windows) {
      int entryX = this.entriesStartX();
      int limit = this.entriesLimitX();
      int buttonY = this.buttonY();

      for (ComputerWindow window : windows) {
         if (!window.isClosed()) {
            if (entryX + 26 > limit) {
               break;
            }

            if (isInside(mouseX, mouseY, entryX, buttonY, 26, 22)) {
               return window;
            }

            entryX += 30;
         }
      }

      return null;
   }
}
