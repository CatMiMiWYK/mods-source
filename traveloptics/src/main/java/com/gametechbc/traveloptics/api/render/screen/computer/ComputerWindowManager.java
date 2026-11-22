package com.gametechbc.traveloptics.api.render.screen.computer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ComputerWindowManager {
   public static final int MAX_ACTIVE_WINDOWS = 3;
   private static final int LAYER_DEPTH = 10;
   private final List<ComputerWindow> windows = new ArrayList<>();
   private ComputerWindow focusedWindow;

   public void addWindow(ComputerWindow window) {
      this.windows.add(window);
      this.focusedWindow = window;
   }

   public List<ComputerWindow> getWindows() {
      return this.windows;
   }

   public ComputerWindow getFocusedWindow() {
      return this.focusedWindow;
   }

   public ComputerWindow findByType(Class<? extends ComputerWindow> type) {
      for (ComputerWindow window : this.windows) {
         if (!window.isClosed() && window.getClass() == type) {
            return window;
         }
      }

      return null;
   }

   public boolean isAtWindowLimit() {
      int active = 0;

      for (ComputerWindow window : this.windows) {
         if (!window.isClosed() && !window.isSystemWindow()) {
            active++;
         }
      }

      return active >= 3;
   }

   public void bringToFront(ComputerWindow window) {
      if (this.windows.remove(window)) {
         this.windows.add(window);
         this.focusedWindow = window;
      }
   }

   public void restore(ComputerWindow window) {
      window.setMinimized(false);
      this.bringToFront(window);
   }

   public void toggleMinimize(ComputerWindow window) {
      if (window.isMinimized()) {
         this.restore(window);
      } else {
         window.setMinimized(true);
         this.focusedWindow = this.findTopVisibleWindow();
      }
   }

   public void update(float deltaTime) {
      this.windows.removeIf(ComputerWindow::isClosed);

      for (ComputerWindow window : this.windows) {
         window.updateAnimation(deltaTime);
         window.tick();
      }

      if (this.focusedWindow != null && !isVisible(this.focusedWindow)) {
         this.focusedWindow = this.findTopVisibleWindow();
      }
   }

   public void renderAll(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      int layer = 1;

      for (ComputerWindow window : this.windows) {
         if (isVisible(window)) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, (float)(layer * 10));
            window.render(graphics, mouseX, mouseY, delta);
            graphics.pose().popPose();
            graphics.flush();
            layer++;
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      int mx = (int)mouseX;
      int my = (int)mouseY;

      for (int i = this.windows.size() - 1; i >= 0; i--) {
         ComputerWindow window = this.windows.get(i);
         if (isVisible(window)) {
            if (window.isCloseButtonHovered(mx, my)) {
               window.close();
               if (this.focusedWindow == window) {
                  this.focusedWindow = this.findTopVisibleWindow();
               }

               return true;
            }

            if (window.isMinimizeButtonHovered(mx, my)) {
               this.toggleMinimize(window);
               return true;
            }

            if (window.isInsideBounds(mx, my)) {
               this.bringToFront(window);
               if (window.handleTitleBarPress(mx, my)) {
                  return true;
               }

               if (window.isInsideContentArea(mouseX, mouseY)) {
                  return window.mouseClicked(mouseX, mouseY, button);
               }

               return true;
            }
         }
      }

      return false;
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      boolean handled = false;

      for (ComputerWindow window : this.windows) {
         window.stopDragging();
         if (window.isInsideContentArea(mouseX, mouseY) && window.mouseReleased(mouseX, mouseY, button)) {
            handled = true;
         }
      }

      return handled;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY, int screenWidth, int screenHeight, int taskbarHeight) {
      for (ComputerWindow window : this.windows) {
         if (window.isDragging()) {
            return window.handleDrag(mouseX, mouseY, screenWidth, screenHeight, taskbarHeight);
         }

         if (window.isInsideContentArea(mouseX, mouseY) && window.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
         }
      }

      return false;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      return this.hasFocus() && this.focusedWindow.mouseScrolled(mouseX, mouseY, delta);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.hasFocus() && this.focusedWindow.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean charTyped(char c, int modifiers) {
      return this.hasFocus() && this.focusedWindow.charTyped(c, modifiers);
   }

   private boolean hasFocus() {
      return this.focusedWindow != null && isVisible(this.focusedWindow);
   }

   private ComputerWindow findTopVisibleWindow() {
      for (int i = this.windows.size() - 1; i >= 0; i--) {
         ComputerWindow window = this.windows.get(i);
         if (isVisible(window)) {
            return window;
         }
      }

      return null;
   }

   private static boolean isVisible(ComputerWindow window) {
      return !window.isClosed() && !window.isMinimized();
   }
}
