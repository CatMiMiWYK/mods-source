package com.gametechbc.traveloptics.api.render.screen.computer;

import com.gametechbc.traveloptics.api.render.screen.computer.windows.BmslTrackerWindow;
import com.gametechbc.traveloptics.api.render.screen.computer.windows.DialogWindow;
import com.gametechbc.traveloptics.api.render.screen.computer.windows.DocumentsWindow;
import com.gametechbc.traveloptics.api.render.screen.computer.windows.LogWindow;
import com.gametechbc.traveloptics.api.render.screen.computer.windows.SpecimenRegistryWindow;
import com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack.SystemHackWindow;
import com.gametechbc.traveloptics.api.system_hack.SystemHackClientData;
import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.network.LabComputerVerifyPacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LabComputerScreen extends Screen {
   private static final ResourceLocation WALLPAPER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/lab_computer/to_bliss.png");
   private static final Component MOD_NAME = Component.literal("T.O Magic 'n Extras");
   private static final Component COMPUTER_NAME = Component.literal("Lab #17b");
   private static final String LOGIN_PASSWORD = "BMSL07091496";
   private static final int BOOT_BAR_HEIGHT = 14;
   private static final int BOOT_BAR_MAX_WIDTH = 560;
   private static final int BOOT_LOG_LINE_HEIGHT = 12;
   private static final float BOOT_READY_POINT = 0.95F;
   private static final String[] BOOT_STAGE_KEYS = new String[]{"power", "mount", "verify", "pet_da_fox", "ready"};
   private static final float[] BOOT_STAGE_THRESHOLDS = new float[]{0.0F, 0.25F, 0.5F, 0.75F, 0.95F};
   private static final float OPEN_DURATION = 0.3F;
   private static final float BOOT_DURATION = 3.0F;
   private static final int FRAME_INSET = 12;
   private static final int TOP_BAR_HEIGHT = 28;
   private static final int BOTTOM_BAR_HEIGHT = 24;
   private static final int BAR_PADDING = 14;
   private static final int GLYPH_HEIGHT = 8;
   private static final int MARKER_WIDTH = 8;
   private static final int SEGMENT_STEP = 9;
   private static final int LOGIN_FIELD_WIDTH = 320;
   private static final int LOGIN_FIELD_HEIGHT = 24;
   private static final int LOGIN_BUTTON_HEIGHT = 24;
   private static final int LOGIN_MAX_PASSWORD_LENGTH = 32;
   private static final int LOGIN_DOT_SIZE = 4;
   private static final int LOGIN_DOT_PITCH = 8;
   private static final int SCRIM = -301332474;
   private static final int BAR_BG_TOP = -232580593;
   private static final int BAR_BG_BOT = -233566712;
   private static final int FIELD_BG_TOP = -300938232;
   private static final int FIELD_BG_BOT = -301529852;
   private static final int FRAME_LINE = -2001172981;
   private static final int SEPARATOR = 1711276032;
   private static final int TRACK_COLOR = 1713641992;
   private static final int ERROR_COLOR = -36752;
   private static final int READY_COLOR = -8585304;
   private static final int FAINT_TEXT = -10859986;
   private float openAnimProgress;
   private long lastFrameTime;
   private int computerScale;
   private float uiScale = 1.0F;
   private boolean loggedIn;
   private String enteredPassword = "";
   private boolean loginError;
   private float displayedBootProgress;
   private boolean booting;
   private float bootProgress;
   private final boolean verified;
   private boolean rememberMachine = false;
   private static final int CHECKBOX_BOX_SIZE = 9;
   private static final int CHECKBOX_GAP = 6;
   private final ComputerWindowManager windowManager = new ComputerWindowManager();
   private ComputerTaskbar taskbar;
   private ComputerStartMenu startMenu;

   public LabComputerScreen(boolean verified) {
      super(Component.translatable("gui.traveloptics.computer.screen.title"));
      this.verified = verified;
   }

   protected void init() {
      super.init();
      this.lastFrameTime = System.currentTimeMillis();
      this.openAnimProgress = 0.0F;
      this.enteredPassword = "";
      this.loginError = false;
      if (this.verified) {
         this.loggedIn = true;
         this.booting = true;
      } else {
         this.loggedIn = false;
         this.booting = false;
      }

      this.bootProgress = 0.0F;
      this.displayedBootProgress = 0.0F;
      this.computerScale = gameScale();
      this.applyScale();
      this.taskbar = new ComputerTaskbar(this.desktopWidth(), this.desktopHeight());
      List<ComputerStartMenu.AppEntry> appEntries = new ArrayList<>();
      this.registerWindows(appEntries);
      this.startMenu = new ComputerStartMenu(appEntries, this.desktopHeight() - this.taskbar.getHeight());
      this.windowManager.getWindows().clear();
   }

   private void registerWindows(List<ComputerStartMenu.AppEntry> entries) {
      entries.add(new ComputerStartMenu.AppEntry(() -> this.openWindow(new LogWindow())));
      entries.add(new ComputerStartMenu.AppEntry(() -> this.openWindow(new DocumentsWindow())));
      entries.add(new ComputerStartMenu.AppEntry(() -> this.openWindow(new SpecimenRegistryWindow())));
      entries.add(new ComputerStartMenu.AppEntry(() -> this.openWindow(new BmslTrackerWindow())));
      entries.add(new ComputerStartMenu.AppEntry(() -> this.openWindow(new SystemHackWindow())));
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.loggedIn) {
         if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
         } else {
            int fieldX = this.loginFieldX();
            int buttonY = this.loginButtonY();
            if (isInsideRect(mouseX, mouseY, this.loginCheckboxX(), this.loginCheckboxY() - 2, this.checkboxTotalWidth(), 13)) {
               this.rememberMachine = !this.rememberMachine;
               return true;
            } else {
               if (isInsideRect(mouseX, mouseY, fieldX, buttonY, 320, 24)) {
                  this.attemptLogin();
               }

               return true;
            }
         }
      } else if (this.booting) {
         return true;
      } else if (button != 0) {
         return super.mouseClicked(mouseX, mouseY, button);
      } else {
         int mx = this.deskX(mouseX);
         int my = this.deskY(mouseY);
         double deskMouseX = mouseX / (double)this.uiScale;
         double deskMouseY = mouseY / (double)this.uiScale;
         if (this.taskbar.isScaleDownHovered(mx, my)) {
            this.changeScale(-1);
            return true;
         } else if (this.taskbar.isScaleUpHovered(mx, my)) {
            this.changeScale(1);
            return true;
         } else {
            if (this.startMenu.isVisible()) {
               int entryIndex = this.startMenu.getEntryIndexAt(mx, my);
               if (entryIndex >= 0) {
                  this.launchApp(entryIndex);
                  this.startMenu.close();
                  return true;
               }

               if (this.startMenu.isClickOutside(mx, my) && !this.taskbar.isStartButtonHovered(mx, my)) {
                  this.startMenu.close();
                  return true;
               }
            }

            if (this.taskbar.isPowerButtonHovered(mx, my)) {
               this.onClose();
               return true;
            } else if (this.taskbar.isStartButtonHovered(mx, my)) {
               if (this.startMenu.isVisible()) {
                  this.startMenu.close();
               } else {
                  this.startMenu.open();
               }

               return true;
            } else {
               ComputerWindow taskbarEntry = this.taskbar.getWindowEntryAt(mx, my, this.windowManager.getWindows());
               if (taskbarEntry != null) {
                  this.windowManager.toggleMinimize(taskbarEntry);
                  return true;
               } else {
                  return this.windowManager.mouseClicked(deskMouseX, deskMouseY, button) ? true : super.mouseClicked(mouseX, mouseY, button);
               }
            }
         }
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (this.loggedIn && !this.booting) {
         return this.windowManager.mouseReleased(mouseX / (double)this.uiScale, mouseY / (double)this.uiScale, button)
            ? true
            : super.mouseReleased(mouseX, mouseY, button);
      } else {
         return true;
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.loggedIn && !this.booting) {
         return this.windowManager
               .mouseDragged(
                  mouseX / (double)this.uiScale,
                  mouseY / (double)this.uiScale,
                  button,
                  dragX,
                  dragY,
                  this.desktopWidth(),
                  this.desktopHeight(),
                  this.taskbar.getHeight()
               )
            ? true
            : super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      } else {
         return true;
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      if (this.loggedIn && !this.booting) {
         if (this.startMenu.mouseScrolled(mouseX / (double)this.uiScale, mouseY / (double)this.uiScale, delta)) {
            return true;
         } else {
            return this.windowManager.mouseScrolled(mouseX / (double)this.uiScale, mouseY / (double)this.uiScale, delta)
               ? true
               : super.mouseScrolled(mouseX, mouseY, 0.0, delta);
         }
      } else {
         return true;
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         this.onClose();
         return true;
      } else if (!this.loggedIn) {
         if (keyCode == 257 || keyCode == 335) {
            this.attemptLogin();
            return true;
         } else if (keyCode == 259) {
            if (!this.enteredPassword.isEmpty()) {
               this.enteredPassword = this.enteredPassword.substring(0, this.enteredPassword.length() - 1);
               this.loginError = false;
            }

            return true;
         } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
         }
      } else if (this.booting) {
         return true;
      } else {
         return this.windowManager.keyPressed(keyCode, scanCode, modifiers) ? true : super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public boolean charTyped(char c, int modifiers) {
      if (!this.loggedIn) {
         if (!Character.isISOControl(c) && this.enteredPassword.length() < 32) {
            this.enteredPassword = this.enteredPassword + c;
            this.loginError = false;
            return true;
         } else {
            return super.charTyped(c, modifiers);
         }
      } else if (this.booting) {
         return true;
      } else {
         return this.windowManager.charTyped(c, modifiers) ? true : super.charTyped(c, modifiers);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private static int gameScale() {
      return (int)Minecraft.getInstance().getWindow().getGuiScale();
   }

   private void applyScale() {
      this.uiScale = (float)this.computerScale / (float)gameScale();
      TORenderUtils.setUiScale(this.uiScale);
   }

   private int desktopWidth() {
      return Mth.ceil((float)this.width / this.uiScale);
   }

   private int desktopHeight() {
      return Mth.ceil((float)this.height / this.uiScale);
   }

   private void changeScale(int step) {
      int next = Mth.clamp(this.computerScale + step, 1, Minecraft.getInstance().getWindow().calculateScale(0, false));
      if (next != this.computerScale) {
         this.computerScale = next;
         this.applyScale();
         this.taskbar.resize(this.desktopWidth(), this.desktopHeight());
         this.startMenu.resize(this.desktopHeight() - this.taskbar.getHeight());

         for (ComputerWindow window : this.windowManager.getWindows()) {
            window.fitTo(this.desktopWidth(), this.desktopHeight() - this.taskbar.getHeight());
         }
      }
   }

   private ComputerWindow openWindow(ComputerWindow window) {
      window.fitTo(this.desktopWidth(), this.desktopHeight() - this.taskbar.getHeight());
      window.x = (this.desktopWidth() - window.width) / 2;
      window.y = Math.max(0, (this.desktopHeight() - this.taskbar.getHeight() - window.height) / 2);
      return window;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      long currentTime = System.currentTimeMillis();
      float deltaTime = this.lastFrameTime == 0L ? 0.0F : (float)(currentTime - this.lastFrameTime) / 1000.0F;
      this.lastFrameTime = currentTime;
      this.openAnimProgress = Math.min(1.0F, this.openAnimProgress + deltaTime / 0.3F);
      float ease = TORenderUtils.easeOutCubic(this.openAnimProgress);
      int alpha = (int)(ease * 255.0F);
      if (!this.loggedIn) {
         this.renderBackground(graphics, alpha, false);
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 0.0F, 1000.0F);
         this.renderLoginOverlay(graphics, mouseX, mouseY);
         graphics.pose().popPose();
         super.render(graphics, mouseX, mouseY, partialTick);
      } else {
         if (this.booting) {
            this.updateBoot(deltaTime);
         } else {
            this.startMenu.update(deltaTime);
            this.windowManager.update(deltaTime);
         }

         boolean hasVisibleWindows = false;

         for (ComputerWindow window : this.windowManager.getWindows()) {
            if (!window.isClosed() && !window.isMinimized()) {
               hasVisibleWindows = true;
               break;
            }
         }

         this.renderBackground(graphics, alpha, hasVisibleWindows);
         if (this.booting) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 1000.0F);
            this.renderBootOverlay(graphics);
            graphics.pose().popPose();
         } else {
            int deskX = this.deskX((double)mouseX);
            int deskY = this.deskY((double)mouseY);
            graphics.pose().pushPose();
            graphics.pose().scale(this.uiScale, this.uiScale, 1.0F);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 5.0F);
            this.windowManager.renderAll(graphics, deskX, deskY, partialTick);
            graphics.pose().popPose();
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 100.0F);
            this.taskbar.render(graphics, this.windowManager.getWindows(), deskX, deskY, ease, this.startMenu.isVisible(), this.computerScale);
            graphics.pose().popPose();
            graphics.flush();
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 110.0F);
            this.startMenu.render(graphics, deskX, deskY);
            graphics.pose().popPose();
            graphics.pose().popPose();
         }

         super.render(graphics, mouseX, mouseY, partialTick);
      }
   }

   private void updateBoot(float deltaTime) {
      this.bootProgress = Math.min(1.0F, this.bootProgress + deltaTime / 3.0F);
      this.displayedBootProgress = this.displayedBootProgress
         + (TORenderUtils.easeOutCubic(this.bootProgress) - this.displayedBootProgress) * Math.min(1.0F, deltaTime * 6.5F);
      if (this.bootProgress >= 1.0F && this.displayedBootProgress > 0.99F) {
         this.displayedBootProgress = 1.0F;
         this.booting = false;
      }
   }

   private void renderBackground(GuiGraphics graphics, int alpha, boolean tintBackground) {
      graphics.blit(WALLPAPER, 0, 0, this.width, this.height, 0.0F, 0.0F, 64, 36, 64, 36);
      if (tintBackground) {
         graphics.fill(0, 0, this.width, this.height, TORenderUtils.applyAlpha(-184219123, (int)((float)alpha * 0.53F)));
         int gradAlpha = (int)((float)alpha * 0.13F);
         TORenderUtils.drawVerticalGradient(graphics, 0, 0, this.width, this.height / 2, TORenderUtils.applyAlpha(8939042, gradAlpha), 0);
         TORenderUtils.drawVerticalGradient(graphics, 0, this.height / 2, this.width, this.height / 2, 0, TORenderUtils.applyAlpha(4465169, gradAlpha));
      }
   }

   private void renderLoginOverlay(GuiGraphics graphics, int mouseX, int mouseY) {
      this.renderTerminalLoginBorderThingy(
         graphics,
         Component.translatable("gui.traveloptics.computer.login.locked"),
         this.loginError ? -36752 : -6020,
         Component.translatable("gui.traveloptics.computer.login.disconnect")
      );
      int centerX = this.width / 2;
      int centerY = this.contentCenterY();
      this.drawCenteredScaledString(graphics, COMPUTER_NAME, centerX, centerY - 72, 2.2F, -6020);
      Component authLabel = Component.translatable("gui.traveloptics.computer.login.authenticate");
      graphics.drawString(this.font, authLabel, centerX - this.font.width(authLabel) / 2, centerY - 46, -6715307, false);
      this.drawWideRule(graphics, centerX, centerY - 24, Math.min(480, this.width - 120));
      int fieldX = this.loginFieldX();
      int fieldY = this.loginFieldY();
      boolean fieldHovered = isInsideRect((double)mouseX, (double)mouseY, fieldX, fieldY, 320, 24);
      int fieldBorder = this.loginError ? -36752 : (fieldHovered ? -86 : -6020);
      TORenderUtils.drawClippedGradientRect(graphics, fieldX, fieldY, 320, 24, 3, -300938232, -301529852);
      TORenderUtils.drawClippedBorder(graphics, fieldX, fieldY, 320, 24, 3, fieldBorder, -4684277);
      this.renderPasswordContent(graphics, fieldX, fieldY);
      int checkX = this.loginCheckboxX();
      int checkY = this.loginCheckboxY();
      boolean checkHovered = isInsideRect((double)mouseX, (double)mouseY, checkX, checkY - 2, this.checkboxTotalWidth(), 13);
      int checkBorder = checkHovered ? -86 : -6020;
      TORenderUtils.drawClippedGradientRect(graphics, checkX, checkY, 9, 9, 2, -300938232, -301529852);
      TORenderUtils.drawClippedBorder(graphics, checkX, checkY, 9, 9, 2, checkBorder, -4684277);
      if (this.rememberMachine) {
         TORenderUtils.drawSolidRect(graphics, checkX + 2, checkY + 2, 5, 5, -6020);
      }

      Component rememberLabel = Component.translatable("gui.traveloptics.computer.login.remember_machine");
      graphics.drawString(this.font, rememberLabel, checkX + 9 + 6, checkY + 1, checkHovered ? -1 : (this.rememberMachine ? -6020 : -10859986), false);
      int buttonY = this.loginButtonY();
      boolean buttonHovered = isInsideRect((double)mouseX, (double)mouseY, fieldX, buttonY, 320, 24);
      this.drawButton(graphics, fieldX, buttonY, 320, 24, Component.translatable("gui.traveloptics.computer.login.button"), buttonHovered);
      if (this.loginError) {
         Component statusText = Component.translatable("gui.traveloptics.computer.login.wrong_password");
         graphics.drawString(this.font, statusText, centerX - this.font.width(statusText) / 2, buttonY + 24 + 10, -36752, false);
      }
   }

   private void renderPasswordContent(GuiGraphics graphics, int fieldX, int fieldY) {
      int textY = fieldY + 8;
      int maxDots = 37;
      int dots = Math.min(this.enteredPassword.length(), maxDots);
      if (this.enteredPassword.isEmpty()) {
         Component placeholder = Component.translatable("gui.traveloptics.computer.login.enter_password");
         graphics.drawString(this.font, placeholder, fieldX + 10, textY, -10727890, false);
      } else {
         int dotY = fieldY + 10;

         for (int i = 0; i < dots; i++) {
            TORenderUtils.drawSolidRect(graphics, fieldX + 10 + i * 8, dotY, 4, 4, -6020);
         }
      }

      if (System.currentTimeMillis() % 1000L < 500L) {
         TORenderUtils.drawSolidRect(graphics, fieldX + 10 + dots * 8, textY - 1, 1, 10, -1);
      }
   }

   private void renderBootOverlay(GuiGraphics graphics) {
      boolean ready = this.displayedBootProgress >= 0.95F;
      this.renderTerminalLoginBorderThingy(
         graphics,
         Component.translatable(ready ? "gui.traveloptics.computer.boot.ready_tag" : "gui.traveloptics.computer.boot.booting"),
         ready ? -8585304 : -6020,
         Component.translatable("gui.traveloptics.computer.boot.warning")
      );
      int centerX = this.width / 2;
      int centerY = this.contentCenterY();
      this.drawCenteredScaledString(graphics, MOD_NAME, centerX, centerY - 64, 2.2F, -6020);
      this.drawWideRule(graphics, centerX, centerY - 24, Math.min(480, this.width - 120));
      int barWidth = Math.min(560, this.width - 160);
      int barX = centerX - barWidth / 2;
      int barY = centerY + 12;
      Component status = Component.translatable("gui.traveloptics.computer.boot.post." + this.currentBootStageKey());
      graphics.drawString(this.font, status, barX, barY - 14, ready ? -8585304 : -1, false);
      String percentText = Math.min(100, Math.round(this.displayedBootProgress * 100.0F)) + "%";
      graphics.drawString(this.font, percentText, barX + barWidth - this.font.width(percentText), barY - 14, -6020, false);
      this.drawSegmentedBar(graphics, barX, barY, barWidth, 14, this.displayedBootProgress, ready ? -8585304 : -6020);
      this.renderBootLog(graphics, barX, barY + 14 + 20);
   }

   private void renderBootLog(GuiGraphics graphics, int logX, int logY) {
      for (int i = 0; i < BOOT_STAGE_KEYS.length; i++) {
         if (!(this.displayedBootProgress < BOOT_STAGE_THRESHOLDS[i])) {
            boolean done = i + 1 < BOOT_STAGE_THRESHOLDS.length
               ? this.displayedBootProgress >= BOOT_STAGE_THRESHOLDS[i + 1]
               : this.displayedBootProgress >= 0.95F;
            String tag = done ? "[ OK ]" : "[ .. ]";
            int lineY = logY + i * 12;
            graphics.drawString(this.font, tag, logX, lineY, done ? -8585304 : -6020, false);
            graphics.drawString(
               this.font, Component.translatable("gui.traveloptics.computer.boot.post." + BOOT_STAGE_KEYS[i]), logX + 40, lineY, done ? -6715307 : -1, false
            );
         }
      }
   }

   private String currentBootStageKey() {
      for (int i = BOOT_STAGE_KEYS.length - 1; i >= 0; i--) {
         if (this.displayedBootProgress >= BOOT_STAGE_THRESHOLDS[i]) {
            return BOOT_STAGE_KEYS[i];
         }
      }

      return BOOT_STAGE_KEYS[0];
   }

   private void renderTerminalLoginBorderThingy(GuiGraphics graphics, Component stateLabel, int stateColor, Component footerHint) {
      graphics.fill(0, 0, this.width, this.height, -301332474);
      int vignette = Math.max(40, this.height / 4);
      TORenderUtils.drawVerticalGradient(graphics, 0, 0, this.width, vignette, -2013265920, 0);
      TORenderUtils.drawVerticalGradient(graphics, 0, this.height - vignette, this.width, vignette, 0, -2013265920);
      int frameWidth = this.width - 24;
      int frameHeight = this.height - 24;
      int innerWidth = frameWidth - 2;
      this.drawFrame(graphics, 12, 12, frameWidth, frameHeight);
      TORenderUtils.drawVerticalGradient(graphics, 13, 13, innerWidth, 28, -232580593, -233566712);
      TORenderUtils.drawSolidRect(graphics, 13, 41, innerWidth, 1, 1711276032);
      TORenderUtils.drawFadedRule(graphics, 13, 40, innerWidth, 1157621884);
      int barTextY = 23;
      TORenderUtils.drawTitleMarker(graphics, 26, barTextY, -6020);
      graphics.drawString(this.font, Component.translatable("gui.traveloptics.computer.frame.terminal"), 34, barTextY, -6020, false);
      int dotSize = 5;
      int stateX = 12 + frameWidth - 14 - this.font.width(stateLabel);
      graphics.drawString(this.font, stateLabel, stateX, barTextY, stateColor, false);
      TORenderUtils.drawSolidRect(graphics, stateX - dotSize - 6, barTextY + 1, dotSize, dotSize, stateColor);
      int bottomBarY = 12 + frameHeight - 24 - 1;
      TORenderUtils.drawVerticalGradient(graphics, 13, bottomBarY, innerWidth, 24, -233566712, -232580593);
      TORenderUtils.drawSolidRect(graphics, 13, bottomBarY, innerWidth, 1, 1711276032);
      int footerTextY = bottomBarY + 8;
      graphics.drawString(this.font, footerHint, 26, footerTextY, -10859986, false);
      Component version = Component.translatable("gui.traveloptics.computer.frame.version");
      graphics.drawString(this.font, version, 12 + frameWidth - 14 - this.font.width(version), footerTextY, -10859986, false);
   }

   private void drawFrame(GuiGraphics graphics, int x, int y, int frameWidth, int frameHeight) {
      TORenderUtils.drawSolidRect(graphics, x, y, frameWidth, 1, -2001172981);
      TORenderUtils.drawSolidRect(graphics, x, y + frameHeight - 1, frameWidth, 1, -2001172981);
      TORenderUtils.drawSolidRect(graphics, x, y, 1, frameHeight, -2001172981);
      TORenderUtils.drawSolidRect(graphics, x + frameWidth - 1, y, 1, frameHeight, -2001172981);
   }

   private void drawWideRule(GuiGraphics graphics, int centerX, int y, int ruleWidth) {
      TORenderUtils.drawFadedRule(graphics, centerX - ruleWidth / 2, y, ruleWidth, 1157621884);
      TORenderUtils.drawSolidRect(graphics, centerX - 2, y - 1, 4, 3, -6020);
   }

   private void drawButton(GuiGraphics graphics, int x, int y, int buttonWidth, int buttonHeight, Component label, boolean hovered) {
      int top = hovered ? -533516763 : -534634987;
      int bottom = hovered ? -534634984 : -535687160;
      int border = hovered ? -86 : -6020;
      int textColor = hovered ? -1 : -6020;
      TORenderUtils.drawClippedGradientRect(graphics, x, y, buttonWidth, buttonHeight, 3, top, bottom);
      TORenderUtils.drawClippedBorder(graphics, x, y, buttonWidth, buttonHeight, 3, border, -4684277);
      graphics.drawString(this.font, label, x + (buttonWidth - this.font.width(label)) / 2, y + (buttonHeight - 8) / 2, textColor, false);
   }

   private void drawSegmentedBar(GuiGraphics graphics, int x, int y, int barWidth, int barHeight, float fraction, int fillColor) {
      TORenderUtils.drawClippedGradientRect(graphics, x, y, barWidth, barHeight, 3, -300872697, -301464316);
      TORenderUtils.drawClippedBorder(graphics, x, y, barWidth, barHeight, 3, -6020, -4684277);
      int innerX = x + 2;
      int innerY = y + 2;
      int innerWidth = barWidth - 4;
      int innerHeight = barHeight - 4;
      TORenderUtils.drawSolidRect(graphics, innerX, innerY, innerWidth, innerHeight, 1713641992);
      int filled = Math.round((float)innerWidth * Mth.clamp(fraction, 0.0F, 1.0F));
      if (filled > 0) {
         TORenderUtils.drawVerticalGradient(graphics, innerX, innerY, filled, innerHeight, fillColor, dim(fillColor));
      }

      for (int notch = 9; notch < innerWidth; notch += 9) {
         TORenderUtils.drawSolidRect(graphics, innerX + notch, innerY, 1, innerHeight, 1711276032);
      }
   }

   private void drawCenteredScaledString(GuiGraphics graphics, Component text, int centerX, int y, float scale, int color) {
      int scaledWidth = (int)((float)this.font.width(text) * scale);
      graphics.pose().pushPose();
      graphics.pose().translate((float)centerX - (float)scaledWidth / 2.0F, (float)y, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.drawString(this.font, text, 0, 0, color, false);
      graphics.pose().popPose();
   }

   private static int dim(int color) {
      int red = (int)((float)(color >> 16 & 0xFF) * 0.6F);
      int green = (int)((float)(color >> 8 & 0xFF) * 0.6F);
      int blue = (int)((float)(color & 0xFF) * 0.6F);
      return color & 0xFF000000 | red << 16 | green << 8 | blue;
   }

   private int deskX(double screenX) {
      return (int)(screenX / (double)this.uiScale);
   }

   private int deskY(double screenY) {
      return (int)(screenY / (double)this.uiScale);
   }

   private int contentCenterY() {
      return (40 + this.height - 12 - 24) / 2;
   }

   private int loginFieldX() {
      return (this.width - 320) / 2;
   }

   private int loginFieldY() {
      return this.contentCenterY() + 4;
   }

   private int checkboxTotalWidth() {
      Component label = Component.translatable("gui.traveloptics.computer.login.remember_machine");
      return 15 + this.font.width(label);
   }

   private int loginCheckboxX() {
      return (this.width - this.checkboxTotalWidth()) / 2;
   }

   private int loginCheckboxY() {
      return this.loginFieldY() + 24 + 14;
   }

   private int loginButtonY() {
      return this.loginCheckboxY() + 9 + 16;
   }

   private void launchApp(int index) {
      ComputerWindow running = this.windowManager.findByType(this.startMenu.getAppType(index));
      if (running != null) {
         this.windowManager.restore(running);
      } else if (this.windowManager.isAtWindowLimit()) {
         this.showDialog(
            Component.translatable("gui.traveloptics.computer.dialog.warning"),
            Component.translatable("gui.traveloptics.computer.dialog.window_limit", new Object[]{3})
         );
      } else {
         this.windowManager.addWindow(this.startMenu.getEntries().get(index).factory().get());
      }
   }

   private void showDialog(Component title, Component message) {
      ComputerWindow current = this.windowManager.findByType(DialogWindow.class);
      if (current != null) {
         current.close();
      }

      this.windowManager.addWindow(this.openWindow(new DialogWindow(title, message)));
   }

   private void attemptLogin() {
      this.loginError = !"BMSL07091496".equals(this.enteredPassword);
      if (!this.loginError) {
         if (this.rememberMachine && SystemHackClientData.hasTerminalLink()) {
            TravelopticsMessages.sendToServer(new LabComputerVerifyPacket(SystemHackClientData.getTerminalEntityId()));
         }

         this.loggedIn = true;
         this.enteredPassword = "";
         this.booting = true;
         this.bootProgress = 0.0F;
         this.displayedBootProgress = 0.0F;
         this.lastFrameTime = System.currentTimeMillis();
      }
   }

   private static boolean isInsideRect(double mouseX, double mouseY, int x, int y, int boxWidth, int boxHeight) {
      return mouseX >= (double)x && mouseX < (double)(x + boxWidth) && mouseY >= (double)y && mouseY < (double)(y + boxHeight);
   }
}
