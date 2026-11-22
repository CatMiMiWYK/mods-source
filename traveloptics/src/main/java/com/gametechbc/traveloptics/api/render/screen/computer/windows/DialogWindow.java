package com.gametechbc.traveloptics.api.render.screen.computer.windows;

import com.gametechbc.traveloptics.api.render.screen.computer.ComputerWindow;
import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DialogWindow extends ComputerWindow {
   private static final int WIDTH = 250;
   private static final int SIDE_PADDING = 12;
   private static final int TOP_PADDING = 14;
   private static final int ICON_SIZE = 12;
   private static final int ICON_GAP = 10;
   private static final int BUTTON_WIDTH = 74;
   private static final int BUTTON_HEIGHT = 20;
   private static final int GLYPH_HEIGHT = 8;
   private static final int LINE_GAP = 3;
   private static final int ICON_COLOR = -1526710;
   private static final int ICON_MARK = -14017530;
   private final Component title;
   private final List<FormattedCharSequence> lines;

   public DialogWindow(Component title, Component message) {
      super(0, 0, 250, 36 + bodyHeight(message) + 14 + 20 + 12);
      this.title = title;
      this.lines = Minecraft.getInstance().font.split(message, textWidth());
   }

   private static int textWidth() {
      return 204;
   }

   private static int textHeight(int lineCount) {
      Font font = Minecraft.getInstance().font;
      return lineCount * (9 + 3) - 3;
   }

   private static int bodyHeight(Component message) {
      return Math.max(12, textHeight(Minecraft.getInstance().font.split(message, textWidth()).size()));
   }

   @Override
   public Component getTitle() {
      return this.title;
   }

   @Override
   public ResourceLocation getIcon() {
      return ResourceLocation.withDefaultNamespace("textures/item/barrier.png");
   }

   @Override
   public boolean isSystemWindow() {
      return true;
   }

   @Override
   public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      Font font = Minecraft.getInstance().font;
      int iconX = this.getContentX() + 12;
      int bodyY = this.getContentY() + 14;
      int textHeight = textHeight(this.lines.size());
      int bodyHeight = Math.max(12, textHeight);
      int textY = bodyY + (bodyHeight - textHeight) / 2;
      this.drawWarningIcon(graphics, iconX, bodyY + (bodyHeight - 12) / 2);

      for (int i = 0; i < this.lines.size(); i++) {
         graphics.drawString(font, this.lines.get(i), iconX + 12 + 10, textY + i * (9 + 3), -1, false);
      }

      boolean hovered = this.isDismissHovered(mouseX, mouseY);
      int buttonX = this.dismissButtonX();
      int buttonY = this.dismissButtonY();
      TORenderUtils.drawClippedGradientRect(graphics, buttonX, buttonY, 74, 20, 3, hovered ? -533516763 : -534634987, hovered ? -534634984 : -535687160);
      TORenderUtils.drawClippedBorder(graphics, buttonX, buttonY, 74, 20, 3, hovered ? -86 : -6020, -4684277);
      Component label = Component.translatable("gui.traveloptics.computer.dialog.dismiss");
      graphics.drawString(font, label, buttonX + (74 - font.width(label)) / 2, buttonY + 6, hovered ? -1 : -6020, false);
   }

   private void drawWarningIcon(GuiGraphics graphics, int x, int y) {
      for (int row = 0; row < 12; row++) {
         int halfSpan = row / 2 + 1;
         TORenderUtils.drawSolidRect(graphics, x + 6 - halfSpan, y + row, halfSpan * 2, 1, -1526710);
      }

      TORenderUtils.drawSolidRect(graphics, x + 6 - 1, y + 4, 2, 4, -14017530);
      TORenderUtils.drawSolidRect(graphics, x + 6 - 1, y + 9, 2, 2, -14017530);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isDismissHovered((int)mouseX, (int)mouseY)) {
         this.close();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode != 257 && keyCode != 335) {
         return false;
      } else {
         this.close();
         return true;
      }
   }

   private boolean isDismissHovered(int mouseX, int mouseY) {
      int buttonX = this.dismissButtonX();
      int buttonY = this.dismissButtonY();
      return mouseX >= buttonX && mouseX <= buttonX + 74 && mouseY >= buttonY && mouseY <= buttonY + 20;
   }

   private int dismissButtonX() {
      return this.x + this.width - 12 - 74;
   }

   private int dismissButtonY() {
      return this.y + this.height - 12 - 20;
   }
}
