package com.gametechbc.traveloptics.api.render.screen.computer;

import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ComputerStartMenu {
   private static final int MENU_WIDTH = 210;
   private static final int MENU_HEIGHT = 228;
   private static final int HEADER_HEIGHT = 28;
   private static final int BOTTOM_PADDING = 4;
   private static final int ENTRY_HEIGHT = 30;
   private static final int ICON_SIZE = 16;
   private static final int ICON_FRAME = 22;
   private static final int PADDING = 8;
   private static final int CORNER_CLIP = 4;
   private static final int SCROLLBAR_WIDTH = 4;
   private static final float ANIM_DURATION = 0.15F;
   private static final float SCROLL_STEP = 20.0F;
   private static final int MENU_BG_TOP = -149154548;
   private static final int MENU_BG_BOT = -150206202;
   private static final int BAND_BG_TOP = -148300014;
   private static final int BAND_BG_BOT = -149417719;
   private static final int ICON_FRAME_TOP = -870706164;
   private static final int ICON_FRAME_BOT = -871560697;
   private static final int TRACK_COLOR = 1428429320;
   private final List<ComputerStartMenu.AppEntry> entries;
   private final List<ComputerWindow> probes;
   private boolean visible;
   private boolean closing;
   private float animProgress;
   private float scrollOffset;
   private float maxScroll;
   private int menuX;
   private int menuY;
   private int taskbarY;

   public ComputerStartMenu(List<ComputerStartMenu.AppEntry> entries, int taskbarY) {
      this.entries = entries;
      this.taskbarY = taskbarY;
      this.probes = entries.stream().map(entry -> entry.factory().get()).toList();
      this.recalcPosition();
      this.updateScrollMetrics();
   }

   public void open() {
      this.recalcPosition();
      this.updateScrollMetrics();
      this.visible = true;
      this.closing = false;
      this.animProgress = 0.0F;
   }

   public void close() {
      if (this.visible) {
         this.closing = true;
      }
   }

   public void update(float deltaTime) {
      if (this.closing) {
         this.animProgress = Math.max(0.0F, this.animProgress - deltaTime / 0.15F);
         if (this.animProgress <= 0.0F) {
            this.visible = false;
            this.closing = false;
         }
      } else if (this.visible) {
         this.animProgress = Math.min(1.0F, this.animProgress + deltaTime / 0.15F);
      }
   }

   public void resize(int taskbarY) {
      this.taskbarY = taskbarY;
      this.recalcPosition();
      this.updateScrollMetrics();
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if (this.visible && !this.closing && !(this.maxScroll <= 0.0F) && !this.isClickOutside((int)mouseX, (int)mouseY)) {
         this.updateScrollMetrics();
         this.scrollOffset = Mth.clamp(this.scrollOffset - (float)delta * 20.0F, 0.0F, this.maxScroll);
         return true;
      } else {
         return false;
      }
   }

   public int getEntryIndexAt(int mouseX, int mouseY) {
      if (this.visible && !this.closing && !this.entries.isEmpty()) {
         int contentX = this.menuX + 2;
         int contentY = this.menuY + 28;
         int visibleWidth = this.maxScroll > 0.0F ? 198 : 206;
         int contentHeight = 196;
         if (mouseX >= contentX && mouseX <= contentX + visibleWidth && mouseY >= contentY && mouseY <= contentY + contentHeight) {
            int index = (mouseY - contentY + Math.round(this.scrollOffset)) / 30;
            return index >= 0 && index < this.entries.size() ? index : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public boolean isClickOutside(int mouseX, int mouseY) {
      return (this.visible || this.closing) && (mouseX < this.menuX || mouseX > this.menuX + 210 || mouseY < this.menuY || mouseY > this.menuY + 228);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY) {
      if ((this.visible || this.closing) && !this.entries.isEmpty()) {
         this.updateScrollMetrics();
         Font font = Minecraft.getInstance().font;
         float ease = TORenderUtils.easeOutCubic(this.animProgress);
         int alpha = (int)(ease * 255.0F);
         int slide = Math.round((1.0F - ease) * 12.0F);
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, (float)slide, 0.0F);
         TORenderUtils.drawClippedGradientRect(
            graphics, this.menuX, this.menuY, 210, 228, 4, TORenderUtils.applyAlpha(-149154548, alpha), TORenderUtils.applyAlpha(-150206202, alpha)
         );
         this.renderHeader(graphics, font, ease, alpha);
         this.renderEntries(graphics, font, mouseX, mouseY, alpha);
         if (this.maxScroll > 0.0F) {
            this.renderScrollBar(graphics, alpha);
         }

         TORenderUtils.drawClippedBorder(
            graphics, this.menuX, this.menuY, 210, 228, 4, TORenderUtils.applyAlpha(-6020, alpha), TORenderUtils.applyAlpha(-4684277, alpha)
         );
         graphics.pose().popPose();
      }
   }

   private void renderHeader(GuiGraphics graphics, Font font, float ease, int alpha) {
      TORenderUtils.drawClippedGradientRect(
         graphics, this.menuX, this.menuY, 210, 28, 4, TORenderUtils.applyAlpha(-148300014, alpha), TORenderUtils.applyAlpha(-149417719, alpha)
      );
      int textY = this.menuY + 10;
      int color = TORenderUtils.applyAlpha(-6020, alpha);
      Component header = Component.translatable("gui.traveloptics.computer.start_menu.applications");
      graphics.drawString(font, header, this.menuX + 8, textY, color, false);
      int ruleWidth = 202;
      TORenderUtils.drawFadedRule(graphics, this.menuX + 4, this.menuY + 28 - 1, ruleWidth, TORenderUtils.applyAlpha(-6020, (int)(ease * 150.0F)));
   }

   private void renderEntries(GuiGraphics graphics, Font font, int mouseX, int mouseY, int alpha) {
      int contentX = this.menuX + 2;
      int contentY = this.menuY + 28;
      int contentHeight = 196;
      int visibleWidth = this.maxScroll > 0.0F ? 198 : 206;
      TORenderUtils.enableScissor(graphics, contentX, contentY, contentX + visibleWidth, contentY + contentHeight);

      for (int i = 0; i < this.probes.size(); i++) {
         ComputerWindow probe = this.probes.get(i);
         int entryY = contentY + i * 30 - Math.round(this.scrollOffset);
         if (entryY + 30 >= contentY && entryY <= contentY + contentHeight) {
            boolean hovered = mouseX >= contentX && mouseX <= contentX + visibleWidth && mouseY >= entryY && mouseY <= entryY + 30;
            if (hovered) {
               TORenderUtils.drawVerticalGradient(
                  graphics, contentX, entryY, visibleWidth, 30, TORenderUtils.applyAlpha(-533516763, alpha), TORenderUtils.applyAlpha(-534634984, alpha)
               );
               TORenderUtils.drawSolidRect(graphics, contentX, entryY, 2, 30, TORenderUtils.applyAlpha(-6020, alpha));
            }

            int shiftX = hovered ? 2 : 0;
            int frameX = contentX + 8 + shiftX;
            int frameY = entryY + 4;
            TORenderUtils.drawClippedGradientRect(
               graphics, frameX, frameY, 22, 22, 3, TORenderUtils.applyAlpha(-870706164, alpha), TORenderUtils.applyAlpha(-871560697, alpha)
            );
            TORenderUtils.drawClippedBorder(
               graphics, frameX, frameY, 22, 22, 3, TORenderUtils.applyAlpha(hovered ? -86 : -4684277, alpha), TORenderUtils.applyAlpha(-4684277, alpha)
            );
            ResourceLocation icon = probe.getIcon();
            if (icon != null) {
               int drawSize = Math.min(probe.getIconSize(), 16);
               TORenderUtils.drawTexturedRect(graphics, icon, frameX + (22 - drawSize) / 2, frameY + (22 - drawSize) / 2, drawSize, drawSize, alpha);
            }

            int textColor = TORenderUtils.applyAlpha(hovered ? -1 : -6020, alpha);
            graphics.drawString(font, probe.getTitle(), frameX + 22 + 8, entryY + 11, textColor, false);
         }
      }

      graphics.disableScissor();
   }

   private void renderScrollBar(GuiGraphics graphics, int alpha) {
      int contentHeight = 196;
      int barX = this.menuX + 210 - 4 - 2;
      int barY = this.menuY + 28;
      TORenderUtils.drawSolidRect(graphics, barX, barY, 4, contentHeight, TORenderUtils.applyAlpha(1428429320, alpha));
      int totalHeight = this.entries.size() * 30;
      int thumbHeight = Math.max(24, (int)((float)contentHeight * (float)contentHeight / (float)totalHeight));
      int thumbY = barY + Math.round((float)(contentHeight - thumbHeight) * (this.scrollOffset / this.maxScroll));
      TORenderUtils.drawVerticalGradient(
         graphics, barX, thumbY, 4, thumbHeight, TORenderUtils.applyAlpha(-6020, alpha), TORenderUtils.applyAlpha(-4684277, alpha)
      );
   }

   private void recalcPosition() {
      this.menuX = 5;
      this.menuY = this.taskbarY - 228 - 5;
   }

   private void updateScrollMetrics() {
      int totalHeight = this.entries.size() * 30;
      int contentHeight = 196;
      this.maxScroll = Math.max(0.0F, (float)(totalHeight - contentHeight));
      this.scrollOffset = Mth.clamp(this.scrollOffset, 0.0F, this.maxScroll);
   }

   public boolean isVisible() {
      return this.visible || this.closing;
   }

   public List<ComputerStartMenu.AppEntry> getEntries() {
      return this.entries;
   }

   public Class<? extends ComputerWindow> getAppType(int index) {
      return (Class<? extends ComputerWindow>)this.probes.get(index).getClass();
   }

   public static record AppEntry(Supplier<ComputerWindow> factory) {
   }
}
