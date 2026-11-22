package com.gametechbc.traveloptics.api.render.screen.computer;

import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ComputerWindow {
   public static final int TITLE_BAR_HEIGHT = 22;
   private static final float OPEN_DURATION = 0.2F;
   private static final int CORNER_CLIP = 4;
   private static final int CONTENT_PADDING = 1;
   private static final int WIN_BTN_W = 20;
   private static final int WIN_BTN_H = 16;
   private static final int BUTTON_INSET = 4;
   public int x;
   public int y;
   public int width;
   public int height;
   private final int preferredWidth;
   private final int preferredHeight;
   private final int minWidth;
   private final int minHeight;
   private boolean isDragging;
   private int dragOffsetX;
   private int dragOffsetY;
   private boolean closed;
   private boolean minimized;
   private float openProgress;

   public ComputerWindow(int x, int y, int width, int height) {
      this(x, y, width, height, width, height);
   }

   public ComputerWindow(int x, int y, int width, int height, int minWidth, int minHeight) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
      this.preferredWidth = width;
      this.preferredHeight = height;
      this.minWidth = minWidth;
      this.minHeight = minHeight;
   }

   public void fitTo(int availableWidth, int availableHeight) {
      this.width = Mth.clamp(availableWidth - 8, Math.min(this.minWidth, availableWidth), this.preferredWidth);
      this.height = Mth.clamp(availableHeight - 8, Math.min(this.minHeight, availableHeight), this.preferredHeight);
      this.x = Math.max(0, Math.min(this.x, availableWidth - this.width));
      this.y = Math.max(0, Math.min(this.y, availableHeight - this.height));
   }

   public abstract Component getTitle();

   public abstract ResourceLocation getIcon();

   public int getIconSize() {
      return 16;
   }

   public boolean isSystemWindow() {
      return false;
   }

   public abstract void renderContent(GuiGraphics var1, int var2, int var3, float var4);

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return false;
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      return false;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      return false;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      return false;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return false;
   }

   public boolean charTyped(char c, int modifiers) {
      return false;
   }

   public void tick() {
   }

   public final int getContentX() {
      return this.x + 1;
   }

   public final int getContentY() {
      return this.y + 22 + 1;
   }

   public final int getContentWidth() {
      return this.width - 2;
   }

   public final int getContentHeight() {
      return this.height - 22 - 2;
   }

   public final boolean isInsideContentArea(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.getContentX(), this.getContentY(), this.getContentWidth(), this.getContentHeight());
   }

   public boolean isClosed() {
      return this.closed;
   }

   public void close() {
      this.closed = true;
   }

   public boolean isMinimized() {
      return this.minimized;
   }

   public void setMinimized(boolean minimized) {
      this.minimized = minimized;
   }

   public void updateAnimation(float deltaTime) {
      if (!this.minimized) {
         this.openProgress = Math.min(1.0F, this.openProgress + deltaTime / 0.2F);
      }
   }

   public float getOpenProgress() {
      return this.openProgress;
   }

   public boolean isTitleBarHovered(int mouseX, int mouseY) {
      return inside((double)mouseX, (double)mouseY, this.x, this.y, this.width, 22);
   }

   public boolean isCloseButtonHovered(int mouseX, int mouseY) {
      return inside((double)mouseX, (double)mouseY, this.closeButtonX(), this.buttonY(), 20, 16);
   }

   public boolean isMinimizeButtonHovered(int mouseX, int mouseY) {
      return inside((double)mouseX, (double)mouseY, this.minimizeButtonX(), this.buttonY(), 20, 16);
   }

   public boolean isInsideBounds(int mouseX, int mouseY) {
      return inside((double)mouseX, (double)mouseY, this.x, this.y, this.width, this.height);
   }

   public boolean handleTitleBarPress(int mouseX, int mouseY) {
      if (this.isTitleBarHovered(mouseX, mouseY) && !this.isCloseButtonHovered(mouseX, mouseY) && !this.isMinimizeButtonHovered(mouseX, mouseY)) {
         this.isDragging = true;
         this.dragOffsetX = mouseX - this.x;
         this.dragOffsetY = mouseY - this.y;
         return true;
      } else {
         return false;
      }
   }

   public boolean handleDrag(double mouseX, double mouseY, int screenWidth, int screenHeight, int taskbarHeight) {
      if (this.isDragging) {
         this.x = (int)Math.max(0.0, Math.min((double)(screenWidth - this.width), mouseX - (double)this.dragOffsetX));
         this.y = (int)Math.max(0.0, Math.min((double)(screenHeight - taskbarHeight - this.height), mouseY - (double)this.dragOffsetY));
         return true;
      } else {
         return false;
      }
   }

   public void stopDragging() {
      this.isDragging = false;
   }

   public boolean isDragging() {
      return this.isDragging;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      if (!this.closed && !this.minimized) {
         float ease = TORenderUtils.easeOutCubic(this.openProgress);
         int alpha = (int)(ease * 255.0F);
         graphics.pose().pushPose();
         float centerX = (float)this.x + (float)this.width / 2.0F;
         float centerY = (float)this.y + (float)this.height / 2.0F;
         float scale = 0.85F + 0.15F * ease;
         graphics.pose().translate(centerX, centerY, 0.0F);
         graphics.pose().scale(scale, scale, 1.0F);
         graphics.pose().translate(-centerX, -centerY, 0.0F);
         int bgTop = TORenderUtils.applyAlpha(-401601272, alpha);
         int bgBottom = TORenderUtils.applyAlpha(-402127094, alpha);
         int barTop = TORenderUtils.applyAlpha(-535292912, alpha);
         int barBottom = TORenderUtils.applyAlpha(-535950584, alpha);
         int borderLight = TORenderUtils.applyAlpha(-6020, alpha);
         int borderDark = TORenderUtils.applyAlpha(-4684277, alpha);
         TORenderUtils.drawClippedGradientRect(graphics, this.x, this.y, this.width, this.height, 4, bgTop, bgBottom);
         TORenderUtils.drawClippedGradientRect(graphics, this.x, this.y, this.width, 22, 4, barTop, barBottom);
         this.renderButtonHighlights(graphics, mouseX, mouseY, alpha);
         TORenderUtils.drawClippedBorder(graphics, this.x, this.y, this.width, this.height, 4, borderLight, borderDark);
         int separatorColor = TORenderUtils.applyAlpha(-4684277, (int)(ease * 180.0F));
         TORenderUtils.drawSolidRect(graphics, this.x + 4, this.y + 22, this.width - 8, 1, separatorColor);
         this.renderTitleBarContent(graphics, alpha);
         this.renderButtonIcons(graphics, mouseX, mouseY, alpha);
         TORenderUtils.enableScissor(
            graphics, this.getContentX(), this.getContentY(), this.getContentX() + this.getContentWidth(), this.getContentY() + this.getContentHeight()
         );
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 0.0F, 1.0F);
         this.renderContent(graphics, mouseX, mouseY, delta);
         graphics.pose().popPose();
         graphics.disableScissor();
         graphics.pose().popPose();
      }
   }

   private void renderButtonHighlights(GuiGraphics graphics, int mouseX, int mouseY, int alpha) {
      if (this.isMinimizeButtonHovered(mouseX, mouseY)) {
         TORenderUtils.drawSolidRect(graphics, this.minimizeButtonX(), this.buttonY(), 20, 16, TORenderUtils.applyAlpha(-1155917806, alpha));
      }

      if (this.isCloseButtonHovered(mouseX, mouseY)) {
         TORenderUtils.drawSolidRect(graphics, this.closeButtonX(), this.buttonY(), 20, 16, TORenderUtils.applyAlpha(-1150938863, alpha));
      }
   }

   private void renderTitleBarContent(GuiGraphics graphics, int alpha) {
      Minecraft minecraft = Minecraft.getInstance();
      ResourceLocation icon = this.getIcon();
      int iconSize = Math.min(this.getIconSize(), 14);
      int startX = this.x + 8;
      int titleY = this.y + (22 - 9) / 2 + 1;
      if (icon != null) {
         TORenderUtils.drawTexturedRect(graphics, icon, startX, this.y + (22 - iconSize) / 2, iconSize, iconSize, alpha);
         startX += iconSize + 4;
      }

      graphics.drawString(minecraft.font, this.getTitle(), startX, titleY, TORenderUtils.applyAlpha(-6020, alpha), false);
   }

   private void renderButtonIcons(GuiGraphics graphics, int mouseX, int mouseY, int alpha) {
      Minecraft minecraft = Minecraft.getInstance();
      int textY = this.buttonY() + (16 - 9) / 2 + 1;
      String closeLabel = "✕";
      String minimizeLabel = "−";
      int closeColor = TORenderUtils.applyAlpha(this.isCloseButtonHovered(mouseX, mouseY) ? -30584 : -6020, alpha);
      int minimizeColor = TORenderUtils.applyAlpha(this.isMinimizeButtonHovered(mouseX, mouseY) ? -1 : -6715307, alpha);
      graphics.drawString(minecraft.font, closeLabel, this.closeButtonX() + (20 - minecraft.font.width(closeLabel)) / 2, textY, closeColor, false);
      graphics.drawString(
         minecraft.font, minimizeLabel, this.minimizeButtonX() + (20 - minecraft.font.width(minimizeLabel)) / 2, textY, minimizeColor, false
      );
   }

   private int closeButtonX() {
      return this.x + this.width - 4 - 20;
   }

   private int minimizeButtonX() {
      return this.closeButtonX() - 20;
   }

   private int buttonY() {
      return this.y + 3;
   }

   private static boolean inside(double mouseX, double mouseY, int boxX, int boxY, int boxWidth, int boxHeight) {
      return mouseX >= (double)boxX && mouseX <= (double)(boxX + boxWidth) && mouseY >= (double)boxY && mouseY <= (double)(boxY + boxHeight);
   }

   public int getTitleBarHeight() {
      return 22;
   }

   public int getCornerClip() {
      return 4;
   }
}
