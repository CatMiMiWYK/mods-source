package net.yiran.jeitetra.util;

import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import se.mickelus.mutil.gui.GuiElement;

public class GuiElementRecipeWidget implements IRecipeWidget, IJeiGuiEventListener {
   public GuiElement element;
   public ScreenPosition position;
   public ScreenRectangle rect;

   public GuiElementRecipeWidget(GuiElement element, ScreenPosition position, int width, int height) {
      this.element = element;
      this.position = position;
      this.rect = new ScreenRectangle(position, width, height);
   }

   public void draw(GuiGraphics guiGraphics, double mouseX, double mouseY) {
      this.element.updateFocusState(0, 0, (int)mouseX, (int)mouseY);
      this.element.draw(guiGraphics, 0, 0, this.rect.width(), this.rect.height(), (int)mouseX, (int)mouseY, 1.0F);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.element.onMouseClick((int)mouseX, (int)mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.element.onMouseRelease((int)mouseX, (int)mouseY, button);
      return false;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
      return this.element.onMouseScroll(mouseX, mouseY, scrollDeltaY);
   }

   public ScreenPosition getPosition() {
      return this.position;
   }

   public ScreenRectangle getArea() {
      return this.rect;
   }
}
