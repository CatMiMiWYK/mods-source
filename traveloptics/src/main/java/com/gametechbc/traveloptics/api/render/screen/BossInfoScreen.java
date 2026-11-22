package com.gametechbc.traveloptics.api.render.screen;

import com.mojang.blaze3d.vertex.BufferUploader;

import com.gametechbc.traveloptics.api.boss_screen.BossScreenData;
import com.gametechbc.traveloptics.api.client.ScreenBackdrop;
import com.gametechbc.traveloptics.api.utils.GUIColorThemeBuilder;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.network.StartBossBattlePacket;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag.Default;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class BossInfoScreen extends Screen {
   private final BossScreenData bossData;
   private final GUIColorThemeBuilder colors;
   private final int entityId;
   private static final int SCREEN_HEIGHT = 260;
   private static final int PADDING = 18;
   private static final int GLYPH_HEIGHT = 8;
   private static final int BORDER_FALLOFF = 4;
   private static final int MAX_VIGNETTE_WIDTH = 170;
   private static final float SURFACE_WASH = 0.16F;
   private static final float SURFACE_VIGNETTE = 0.3F;
   private static final int SLOT_INSET = 3;
   private static final int DEFAULT_BOSS_IMAGE_DISPLAY_WIDTH = 280;
   private static final int TEXT_LEFT_MARGIN = 90;
   private static final int LORE_MAX_DISPLAY_LINES = 3;
   private static final float ANIMATION_DURATION = 0.25F;
   private static final float DETAILS_OPEN_DURATION = 0.3F;
   private static final float DETAILS_CLOSE_DURATION = 0.3F;
   private float openAnimProgress = 0.0F;
   private long lastFrameTime = 0L;
   private float animationTime = 0.0F;
   private int previousGuiScale = -1;
   private static final int ITEM_POPUP_WIDTH = 220;
   private static final int ITEM_POPUP_HEIGHT = 300;
   private static final float ITEM_POPUP_ANIM_DURATION = 0.2F;
   private boolean showingDetails = false;
   private boolean detailsAnimating = false;
   private boolean detailsClosing = false;
   private float detailsAnimProgress = 0.0F;
   private boolean showingConfirmation = false;
   private boolean confirmationAnimating = false;
   private boolean confirmationClosing = false;
   private float confirmationAnimProgress = 0.0F;
   private boolean showingRewardsPanel = false;
   private boolean rewardsPanelAnimating = false;
   private boolean rewardsPanelClosing = false;
   private float rewardsPanelAnimProgress = 0.0F;
   private float scrollOffset = 0.0F;
   private float maxScroll = 0.0F;
   private int contentHeight = 0;
   private int viewportHeight = 0;
   private float loreScrollOffset = 0.0F;
   private float loreMaxScroll = 0.0F;
   private int loreContentHeight = 0;
   private int loreViewportHeight = 0;
   private float rewardsPanelScrollOffset = 0.0F;
   private float rewardsPanelMaxScroll = 0.0F;
   private int rewardsPanelContentHeight = 0;
   private int rewardsPanelViewportHeight = 0;
   private float difficultyBonusScrollOffset = 0.0F;
   private float difficultyBonusMaxScroll = 0.0F;
   private static final int MAX_VISIBLE_BONUSES = 5;
   private ItemStack selectedItem = null;
   private float itemPopupProgress = 0.0F;
   private float itemTooltipScroll = 0.0F;
   private float itemTooltipMaxScroll = 0.0F;
   private int selectedDifficulty = 0;
   private final List<BossInfoScreen.ButtonArea> difficultyButtons = new ArrayList<>();
   private BossInfoScreen.ButtonArea startBattleButton;
   private BossInfoScreen.ButtonArea detailsButton;
   private BossInfoScreen.ButtonArea backButton;
   private BossInfoScreen.ButtonArea closeButton;
   private BossInfoScreen.ButtonArea itemPopupCloseButton;
   private BossInfoScreen.ButtonArea confirmButton;
   private BossInfoScreen.ButtonArea cancelButton;
   private BossInfoScreen.ButtonArea confirmCloseButton;
   private BossInfoScreen.ButtonArea viewAllRewardsButton;
   private BossInfoScreen.ButtonArea rewardsBackButton;
   private boolean spoilersRevealed = false;
   private BossInfoScreen.SpoilerClickArea spoilerClickArea = null;
   private final List<BossInfoScreen.ItemClickArea> rewardClickAreas = new ArrayList<>();
   private final List<BossInfoScreen.ItemClickArea> allRewardsClickAreas = new ArrayList<>();
   private boolean showingPersonalSuggestions = false;
   private boolean personalSuggestionsAnimating = false;
   private boolean personalSuggestionsClosing = false;
   private float personalSuggestionsAnimProgress = 0.0F;
   private float personalSuggestionsScrollOffset = 0.0F;
   private float personalSuggestionsMaxScroll = 0.0F;
   private BossInfoScreen.ButtonArea personalSuggestionsButton;
   private boolean showingEpilepsyWarning = false;
   private boolean epilepsyWarningAnimating = false;
   private boolean epilepsyWarningClosing = false;
   private float epilepsyWarningAnimProgress = 0.0F;
   private BossInfoScreen.ButtonArea epilepsyWarningButton;
   private boolean cameFromDetailsPage = false;
   private static final float FALLBACK_SCRIM = 0.45F;
   private static final int SCRIM_FADE_WIDTH = 110;

   public BossInfoScreen(BossScreenData data, int entityId) {
      super(Component.empty());
      this.bossData = data;
      this.colors = data.getColorTheme();
      this.entityId = entityId;
   }

   protected void init() {
      if (FORCE_GUI_SCALE_2() && this.previousGuiScale == -1 && this.minecraft != null) {
         this.previousGuiScale = (Integer)this.minecraft.options.guiScale().get();
         if (this.previousGuiScale != 2) {
            this.minecraft.options.guiScale().set(2);
            this.minecraft.resizeDisplay();
         }
      }

      super.init();
      this.lastFrameTime = System.currentTimeMillis();
      this.openAnimProgress = 0.0F;
      this.scrollOffset = 0.0F;
      this.loreScrollOffset = 0.0F;
      int screenY = (this.height - 260) / 2;
      int buttonWidth = 100;
      int buttonHeight = 22;
      int buttonY = screenY + 260 - 18 - 23;
      this.startBattleButton = new BossInfoScreen.ButtonArea(0, buttonY, buttonWidth, buttonHeight, "gui.traveloptics.boss_screen.button.start_battle");
      this.detailsButton = new BossInfoScreen.ButtonArea(0, buttonY, buttonWidth, buttonHeight, "gui.traveloptics.boss_screen.button.attacks_info");
      this.backButton = new BossInfoScreen.ButtonArea(0, buttonY, buttonWidth, buttonHeight, "gui.traveloptics.boss_screen.button.back");
      this.closeButton = new BossInfoScreen.ButtonArea(0, screenY + 18, 20, 20, "×");
      this.itemPopupCloseButton = new BossInfoScreen.ButtonArea(0, 0, 18, 18, "×");
      this.confirmButton = new BossInfoScreen.ButtonArea(0, 0, 80, 22, "gui.traveloptics.boss_screen.button.confirm");
      this.cancelButton = new BossInfoScreen.ButtonArea(0, 0, 80, 22, "gui.traveloptics.boss_screen.button.cancel");
      this.confirmCloseButton = new BossInfoScreen.ButtonArea(0, 0, 20, 20, "×");
      this.viewAllRewardsButton = new BossInfoScreen.ButtonArea(0, 0, 20, 20, "+");
      this.rewardsBackButton = new BossInfoScreen.ButtonArea(0, buttonY, buttonWidth, buttonHeight, "gui.traveloptics.boss_screen.button.back");
      this.personalSuggestionsButton = new BossInfoScreen.ButtonArea(0, buttonY, 140, buttonHeight, "gui.traveloptics.boss_screen.button.personal_suggestions");
      this.epilepsyWarningButton = new BossInfoScreen.ButtonArea(0, buttonY, 180, buttonHeight, "gui.traveloptics.boss_screen.button.epilepsy_warning");
      this.difficultyButtons.clear();
      if (this.bossData.hasDifficulties() && !this.bossData.getDifficultyOptions().isEmpty()) {
         this.selectedDifficulty = this.bossData.getDifficultyOptions().get(0).getDifficultyIndex();
      }

      this.viewportHeight = 164;
      this.loreViewportHeight = 9 * 3;
      this.rewardsPanelViewportHeight = 164;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.updateAnimations();
      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      int screenY = (this.height - 260) / 2;
      if (this.showingPersonalSuggestions || this.personalSuggestionsClosing) {
         this.renderPersonalSuggestionsPage(graphics, screenY, mouseX, mouseY);
      } else if (this.showingRewardsPanel || this.rewardsPanelClosing) {
         this.renderRewardsPanel(graphics, screenY, mouseX, mouseY);
      } else if (this.showingEpilepsyWarning || this.epilepsyWarningClosing) {
         this.renderEpilepsyWarningPage(graphics, screenY, mouseX, mouseY);
      } else if (this.showingConfirmation || this.confirmationClosing) {
         this.renderConfirmationPage(graphics, screenY, mouseX, mouseY);
      } else if (!this.showingDetails && !this.detailsClosing) {
         this.renderMainPage(graphics, screenY, mouseX, mouseY);
      } else {
         this.renderDetailsPage(graphics, screenY, mouseX, mouseY);
      }

      if (this.selectedItem != null || this.itemPopupProgress > 0.0F) {
         this.renderItemPopup(graphics, mouseX, mouseY);
      }

      super.render(graphics, mouseX, mouseY, partialTick);
   }

   public void onClose() {
      if (FORCE_GUI_SCALE_2() && this.previousGuiScale != -1 && this.previousGuiScale != 2 && this.minecraft != null) {
         this.minecraft.options.guiScale().set(this.previousGuiScale);
         this.minecraft.resizeDisplay();
      }

      super.onClose();
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      if (this.selectedItem != null && this.itemTooltipMaxScroll > 0.0F) {
         this.itemTooltipScroll = Mth.clamp(this.itemTooltipScroll - (float)delta * 10.0F, 0.0F, this.itemTooltipMaxScroll);
         return true;
      } else if (this.detailsAnimating || this.rewardsPanelAnimating) {
         return false;
      } else if (this.showingConfirmation && this.difficultyBonusMaxScroll > 0.0F) {
         this.difficultyBonusScrollOffset = Mth.clamp(this.difficultyBonusScrollOffset - (float)delta * 10.0F, 0.0F, this.difficultyBonusMaxScroll);
         return true;
      } else if (this.showingRewardsPanel && this.rewardsPanelMaxScroll > 0.0F) {
         this.rewardsPanelScrollOffset = Mth.clamp(this.rewardsPanelScrollOffset - (float)delta * 20.0F, 0.0F, this.rewardsPanelMaxScroll);
         return true;
      } else if (this.showingDetails && this.maxScroll > 0.0F) {
         this.scrollOffset = Mth.clamp(this.scrollOffset - (float)delta * 20.0F, 0.0F, this.maxScroll);
         return true;
      } else if (!this.showingDetails && !this.showingRewardsPanel && this.loreMaxScroll > 0.0F && this.isMouseOverLoreArea(mouseX, mouseY)) {
         this.loreScrollOffset = Mth.clamp(this.loreScrollOffset - (float)delta * 10.0F, 0.0F, this.loreMaxScroll);
         return true;
      } else if (this.showingPersonalSuggestions && this.personalSuggestionsMaxScroll > 0.0F) {
         this.personalSuggestionsScrollOffset = Mth.clamp(
            this.personalSuggestionsScrollOffset - (float)delta * 20.0F, 0.0F, this.personalSuggestionsMaxScroll
         );
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, 0.0, delta);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && this.openAnimProgress >= 1.0F) {
         if (this.selectedItem != null) {
            if (this.itemPopupCloseButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.closeItemPopup();
               return true;
            }

            if (this.isClickOutsidePopup(mouseX, mouseY)) {
               this.playClickSound();
               this.closeItemPopup();
               return true;
            }

            return true;
         }

         if (this.closeButton.isHovered((int)mouseX, (int)mouseY)) {
            this.playClickSound();
            this.onClose();
            return true;
         }

         if (this.showingPersonalSuggestions && !this.personalSuggestionsAnimating) {
            if (this.backButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.closePersonalSuggestionsPage();
               return true;
            }

            return true;
         }

         if (this.showingEpilepsyWarning && !this.epilepsyWarningAnimating) {
            if (this.backButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.closeEpilepsyWarningPage();
               return true;
            }

            return true;
         }

         if (this.showingRewardsPanel && !this.rewardsPanelAnimating) {
            for (BossInfoScreen.ItemClickArea area : this.allRewardsClickAreas) {
               if (area.isHovered((int)mouseX, (int)mouseY)) {
                  this.playClickSound();
                  this.selectedItem = area.item;
                  this.itemTooltipScroll = 0.0F;
                  return true;
               }
            }

            if (this.rewardsBackButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.closeRewardsPanel();
               return true;
            }

            return true;
         }

         if (this.showingConfirmation && !this.confirmationAnimating) {
            for (int i = 0; i < this.difficultyButtons.size(); i++) {
               if (this.difficultyButtons.get(i).isHovered((int)mouseX, (int)mouseY)) {
                  int oldDifficulty = this.selectedDifficulty;
                  this.selectedDifficulty = this.bossData.getDifficultyOptions().get(i).getDifficultyIndex();
                  if (oldDifficulty != this.selectedDifficulty) {
                     this.difficultyBonusScrollOffset = 0.0F;
                  }

                  this.playClickSound();
                  return true;
               }
            }

            if (this.confirmButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               TravelopticsMessages.sendToServer(new StartBossBattlePacket(this.entityId, this.selectedDifficulty));
               this.onClose();
               return true;
            }

            if (this.cancelButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.closeConfirmationPage();
               return true;
            }

            if (this.epilepsyWarningButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.openEpilepsyWarningPage();
               return true;
            }

            if (this.confirmCloseButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.closeConfirmationPage();
               return true;
            }

            return true;
         }

         if (this.showingDetails && !this.detailsAnimating) {
            if (this.bossData.hasPersonalSuggestions() && this.personalSuggestionsButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.openPersonalSuggestionsPage(true);
               return true;
            }

            if (this.backButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.closeDetailsPage();
               return true;
            }

            if (this.spoilerClickArea != null && this.spoilerClickArea.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.spoilersRevealed = true;
               return true;
            }

            return true;
         }

         if (!this.showingDetails && !this.showingConfirmation && !this.showingRewardsPanel && !this.showingPersonalSuggestions && !this.showingEpilepsyWarning
            )
          {
            for (BossInfoScreen.ItemClickArea areax : this.rewardClickAreas) {
               if (areax.isHovered((int)mouseX, (int)mouseY)) {
                  this.playClickSound();
                  this.selectedItem = areax.item;
                  this.itemTooltipScroll = 0.0F;
                  return true;
               }
            }

            if (this.viewAllRewardsButton.isHovered((int)mouseX, (int)mouseY) && this.bossData.getRewards().size() > 8) {
               this.playClickSound();
               this.openRewardsPanel();
               return true;
            }

            if (this.startBattleButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.openConfirmationPage();
               return true;
            }

            if (this.detailsButton.isHovered((int)mouseX, (int)mouseY)) {
               this.playClickSound();
               this.openDetailsPage();
               return true;
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         if (this.selectedItem != null) {
            this.closeItemPopup();
            return true;
         }

         if (this.showingEpilepsyWarning && !this.epilepsyWarningAnimating) {
            this.closeEpilepsyWarningPage();
            return true;
         }

         if (this.showingPersonalSuggestions && !this.personalSuggestionsAnimating) {
            this.closePersonalSuggestionsPage();
            return true;
         }

         if (this.showingDetails && !this.detailsAnimating) {
            this.closeDetailsPage();
            return true;
         }

         if (this.showingRewardsPanel && !this.rewardsPanelAnimating) {
            this.closeRewardsPanel();
            return true;
         }

         if (this.showingConfirmation && !this.confirmationAnimating) {
            this.closeConfirmationPage();
            return true;
         }

         if (!this.detailsAnimating && !this.confirmationAnimating) {
            this.onClose();
            return true;
         }
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void updateAnimations() {
      long currentTime = System.currentTimeMillis();
      float deltaTime = 0.0F;
      if (this.lastFrameTime != 0L) {
         deltaTime = (float)(currentTime - this.lastFrameTime) / 1000.0F;
         this.animationTime += deltaTime;
      }

      this.lastFrameTime = currentTime;
      if (this.openAnimProgress < 1.0F) {
         this.openAnimProgress = Math.min(1.0F, this.openAnimProgress + deltaTime / 0.25F);
      }

      if (this.detailsAnimating) {
         if (this.detailsClosing) {
            this.detailsAnimProgress += deltaTime / 0.3F;
            if (this.detailsAnimProgress >= 1.0F) {
               this.detailsAnimProgress = 1.0F;
               this.detailsAnimating = false;
               this.detailsClosing = false;
               this.showingDetails = false;
            }
         } else {
            this.detailsAnimProgress += deltaTime / 0.3F;
            if (this.detailsAnimProgress >= 1.0F) {
               this.detailsAnimProgress = 1.0F;
               this.detailsAnimating = false;
            }
         }
      }

      if (this.confirmationAnimating) {
         if (this.confirmationClosing) {
            this.confirmationAnimProgress += deltaTime / 0.3F;
            if (this.confirmationAnimProgress >= 1.0F) {
               this.confirmationAnimProgress = 1.0F;
               this.confirmationAnimating = false;
               this.confirmationClosing = false;
               this.showingConfirmation = false;
            }
         } else {
            this.confirmationAnimProgress += deltaTime / 0.3F;
            if (this.confirmationAnimProgress >= 1.0F) {
               this.confirmationAnimProgress = 1.0F;
               this.confirmationAnimating = false;
            }
         }
      }

      if (this.rewardsPanelAnimating) {
         if (this.rewardsPanelClosing) {
            this.rewardsPanelAnimProgress += deltaTime / 0.3F;
            if (this.rewardsPanelAnimProgress >= 1.0F) {
               this.rewardsPanelAnimProgress = 1.0F;
               this.rewardsPanelAnimating = false;
               this.rewardsPanelClosing = false;
               this.showingRewardsPanel = false;
            }
         } else {
            this.rewardsPanelAnimProgress += deltaTime / 0.3F;
            if (this.rewardsPanelAnimProgress >= 1.0F) {
               this.rewardsPanelAnimProgress = 1.0F;
               this.rewardsPanelAnimating = false;
            }
         }
      }

      if (this.personalSuggestionsAnimating) {
         if (this.personalSuggestionsClosing) {
            this.personalSuggestionsAnimProgress += deltaTime / 0.3F;
            if (this.personalSuggestionsAnimProgress >= 1.0F) {
               this.personalSuggestionsAnimProgress = 1.0F;
               this.personalSuggestionsAnimating = false;
               this.personalSuggestionsClosing = false;
               this.showingPersonalSuggestions = false;
            }
         } else {
            this.personalSuggestionsAnimProgress += deltaTime / 0.3F;
            if (this.personalSuggestionsAnimProgress >= 1.0F) {
               this.personalSuggestionsAnimProgress = 1.0F;
               this.personalSuggestionsAnimating = false;
            }
         }
      }

      if (this.epilepsyWarningAnimating) {
         if (this.epilepsyWarningClosing) {
            this.epilepsyWarningAnimProgress += deltaTime / 0.3F;
            if (this.epilepsyWarningAnimProgress >= 1.0F) {
               this.epilepsyWarningAnimProgress = 1.0F;
               this.epilepsyWarningAnimating = false;
               this.epilepsyWarningClosing = false;
               this.showingEpilepsyWarning = false;
            }
         } else {
            this.epilepsyWarningAnimProgress += deltaTime / 0.3F;
            if (this.epilepsyWarningAnimProgress >= 1.0F) {
               this.epilepsyWarningAnimProgress = 1.0F;
               this.epilepsyWarningAnimating = false;
            }
         }
      }

      if (this.selectedItem != null && this.itemPopupProgress < 1.0F) {
         this.itemPopupProgress = Math.min(1.0F, this.itemPopupProgress + deltaTime / 0.2F);
      } else if (this.selectedItem == null && this.itemPopupProgress > 0.0F) {
         this.itemPopupProgress = Math.max(0.0F, this.itemPopupProgress - deltaTime / 0.2F);
      }
   }

   private void openDetailsPage() {
      this.showingDetails = true;
      this.detailsAnimating = true;
      this.detailsClosing = false;
      this.detailsAnimProgress = 0.0F;
      this.scrollOffset = 0.0F;
   }

   private void closeDetailsPage() {
      this.detailsClosing = true;
      this.detailsAnimating = true;
      this.detailsAnimProgress = 0.0F;
   }

   private void openConfirmationPage() {
      this.showingConfirmation = true;
      this.confirmationAnimating = true;
      this.confirmationClosing = false;
      this.confirmationAnimProgress = 0.0F;
      this.difficultyBonusScrollOffset = 0.0F;
   }

   private void closeConfirmationPage() {
      this.confirmationClosing = true;
      this.confirmationAnimating = true;
      this.confirmationAnimProgress = 0.0F;
      this.difficultyBonusScrollOffset = 0.0F;
   }

   private void closeItemPopup() {
      this.selectedItem = null;
      this.itemTooltipScroll = 0.0F;
   }

   private void openRewardsPanel() {
      this.showingRewardsPanel = true;
      this.rewardsPanelAnimating = true;
      this.rewardsPanelClosing = false;
      this.rewardsPanelAnimProgress = 0.0F;
      this.rewardsPanelScrollOffset = 0.0F;
   }

   private void closeRewardsPanel() {
      this.rewardsPanelClosing = true;
      this.rewardsPanelAnimating = true;
      this.rewardsPanelAnimProgress = 0.0F;
   }

   private void openPersonalSuggestionsPage(boolean fromDetailsPage) {
      this.showingPersonalSuggestions = true;
      this.personalSuggestionsAnimating = true;
      this.personalSuggestionsClosing = false;
      this.personalSuggestionsAnimProgress = 0.0F;
      this.personalSuggestionsScrollOffset = 0.0F;
      this.cameFromDetailsPage = fromDetailsPage;
   }

   private void closePersonalSuggestionsPage() {
      this.personalSuggestionsClosing = true;
      this.personalSuggestionsAnimating = true;
      this.personalSuggestionsAnimProgress = 0.0F;
      this.cameFromDetailsPage = false;
   }

   private void openEpilepsyWarningPage() {
      this.showingEpilepsyWarning = true;
      this.epilepsyWarningAnimating = true;
      this.epilepsyWarningClosing = false;
      this.epilepsyWarningAnimProgress = 0.0F;
   }

   private void closeEpilepsyWarningPage() {
      this.epilepsyWarningClosing = true;
      this.epilepsyWarningAnimating = true;
      this.epilepsyWarningAnimProgress = 0.0F;
   }

   private boolean isClickOutsidePopup(double mouseX, double mouseY) {
      int popupX = (this.width - 220) / 2;
      int popupY = (this.height - 300) / 2;
      return mouseX < (double)popupX || mouseX > (double)(popupX + 220) || mouseY < (double)popupY || mouseY > (double)(popupY + 300);
   }

   private void renderMainPage(GuiGraphics graphics, int screenY, int mouseX, int mouseY) {
      float easedProgress = this.easeOutCubic(this.openAnimProgress);
      int currentWidth = (int)((float)this.width * easedProgress);
      int screenX = (this.width - currentWidth) / 2;
      graphics.pose().pushPose();
      this.renderScreenBackground(graphics, screenX, screenY, currentWidth, 260);
      this.renderElegantBorders(graphics, screenX, screenY, currentWidth, 260, easedProgress);
      if (this.openAnimProgress > 0.3F) {
         float contentAlpha = Math.min(1.0F, (this.openAnimProgress - 0.3F) / 0.7F);
         if (this.bossData.getBossImageLocation() != null) {
            int scaledWidth = (int)((float)this.bossData.getBossImageWidth() * this.bossData.getBossImageScale());
            int scaledHeight = (int)((float)this.bossData.getBossImageHeight() * this.bossData.getBossImageScale());
            int imageX = screenX + 18 + this.bossData.getBossImageOffsetX();
            int imageY = screenY + (260 - scaledHeight) / 2 + this.bossData.getBossImageOffsetY();
            this.renderBossImage(graphics, imageX, imageY, scaledWidth, scaledHeight, contentAlpha);
         }

         int contentX = screenX + 18 + 280 + 90;
         int contentY = screenY + 18 + 10;
         int contentWidth = currentWidth - 370 - 36 - 20;
         if (contentWidth > 0) {
            this.renderBossInfo(graphics, contentX, contentY, contentWidth, contentAlpha);
         }

         this.updateMainPageButtons(screenX, screenY, currentWidth);
         this.renderCustomButton(graphics, this.startBattleButton, mouseX, mouseY, -12255420, contentAlpha);
         this.renderCustomButton(graphics, this.detailsButton, mouseX, mouseY, -12285697, contentAlpha);
         this.renderCustomButton(graphics, this.closeButton, mouseX, mouseY, -48060, contentAlpha);
      }

      graphics.pose().popPose();
   }

   private void renderDetailsPage(GuiGraphics graphics, int screenY, int mouseX, int mouseY) {
      float animProgress = this.detailsClosing ? 1.0F - this.detailsAnimProgress : this.detailsAnimProgress;
      float easedProgress = this.easeOutCubic(animProgress);
      int currentHeight = (int)(260.0F * easedProgress);
      int animatedScreenY = screenY + (260 - currentHeight) / 2;
      float alpha = this.detailsClosing ? 1.0F - this.detailsAnimProgress : 1.0F;
      graphics.pose().pushPose();
      if (this.detailsClosing) {
         this.renderFadedDetailsBackground(graphics, 0, animatedScreenY, this.width, currentHeight, alpha);
      } else {
         this.renderScreenBackground(graphics, 0, animatedScreenY, this.width, currentHeight);
         this.renderElegantBorders(graphics, 0, animatedScreenY, this.width, currentHeight, easedProgress);
      }

      if (easedProgress > 0.3F) {
         float contentAlpha = this.detailsClosing ? alpha : Math.min(1.0F, (easedProgress - 0.3F) / 0.7F);
         int contentX = 48;
         int contentY = animatedScreenY + 18 + 10;
         int contentWidth = this.width - 36 - 60;
         int scissorHeight = Math.max(0, currentHeight - 36 - 45);
         if (scissorHeight > 0) {
            this.enableScissor(contentX, contentY, contentWidth, scissorHeight);
            this.renderAdvancedInfo(graphics, contentX, contentY, contentWidth, contentAlpha);
            this.disableScissor();
            if (this.maxScroll > 0.0F && !this.detailsClosing) {
               int scrollbarX = this.width - 18 - 3;
               int scrollbarY = contentY + 24;
               int scrollbarHeight = scissorHeight - 24;
               this.renderScrollbar(graphics, scrollbarX, scrollbarY, scrollbarHeight);
            }
         }

         this.updateDetailsPageButtons(0, animatedScreenY, this.width);
         if (!this.detailsClosing) {
            this.renderCustomButton(graphics, this.backButton, mouseX, mouseY, -21948, contentAlpha);
            this.renderCustomButton(graphics, this.closeButton, mouseX, mouseY, -48060, contentAlpha);
            if (this.bossData.hasPersonalSuggestions()) {
               this.renderCustomButton(graphics, this.personalSuggestionsButton, mouseX, mouseY, -47873, contentAlpha);
            }
         }
      }

      graphics.pose().popPose();
   }

   private void renderConfirmationPage(GuiGraphics graphics, int screenY, int mouseX, int mouseY) {
      float animProgress = this.confirmationClosing ? 1.0F - this.confirmationAnimProgress : this.confirmationAnimProgress;
      float easedProgress = this.easeOutCubic(animProgress);
      int currentHeight = (int)(260.0F * easedProgress);
      int animatedScreenY = screenY + (260 - currentHeight) / 2;
      float alpha = this.confirmationClosing ? 1.0F - this.confirmationAnimProgress : 1.0F;
      graphics.pose().pushPose();
      if (this.confirmationClosing) {
         this.renderFadedDetailsBackground(graphics, 0, animatedScreenY, this.width, currentHeight, alpha);
      } else {
         this.renderScreenBackground(graphics, 0, animatedScreenY, this.width, currentHeight);
         this.renderElegantBorders(graphics, 0, animatedScreenY, this.width, currentHeight, easedProgress);
      }

      if (easedProgress > 0.3F) {
         float contentAlpha = this.confirmationClosing ? alpha : Math.min(1.0F, (easedProgress - 0.3F) / 0.7F);
         int alphaInt = (int)(contentAlpha * 255.0F);
         int contentX = 48;
         int contentY = animatedScreenY + 18 + 10;
         int contentWidth = this.width - 36 - 60;
         Component confirmTitle = Component.translatable("gui.traveloptics.boss_screen.confirm.title");
         this.drawCenteredScaledText(graphics, confirmTitle, 1.5F, contentY, this.applyAlpha(this.colors.titleColor, alphaInt), true);
         contentY += (int)(9.0F * 1.5F) + 4;
         if (this.bossData.hasDifficulties() && this.bossData.getDifficultyOptions().size() <= 3 && !this.bossData.getRequiredItems().isEmpty()) {
            contentY = this.renderRequiredItemsSmall(graphics, contentY, contentWidth, alphaInt);
            contentY += 6;
         }

         this.renderCenteredDecorativeDivider(graphics, contentX, contentY, contentWidth, alphaInt);
         contentY += 12;
         Component confirmMessage = Component.translatable("gui.traveloptics.boss_screen.confirm.message");

         for (String line : this.wrapText(confirmMessage.getString(), this.font, contentWidth)) {
            this.drawCenteredString(graphics, Component.literal(line), contentY, this.applyAlpha(this.colors.textColor, alphaInt));
            contentY += 9;
         }

         contentY += 12;
         if (this.bossData.hasDifficulties() && this.bossData.getDifficultyOptions().size() <= 3) {
            contentY = this.renderDifficultySelectionCompact(graphics, contentX, contentY, contentWidth, alphaInt, mouseX, mouseY);
         } else if (!this.bossData.hasDifficulties() && !this.bossData.getRequiredItems().isEmpty()) {
            contentY = this.renderRequiredItemsDisplay(graphics, contentY, contentWidth, alphaInt);
         }

         int buttonY = animatedScreenY + currentHeight - 18 - 28;
         int buttonSpacing = 10;
         this.epilepsyWarningButton.width = 120;
         int totalButtonWidth = this.confirmButton.width + buttonSpacing + this.cancelButton.width + buttonSpacing + this.epilepsyWarningButton.width;
         int buttonsX = (this.width - totalButtonWidth) / 2;
         this.confirmButton.x = buttonsX;
         this.confirmButton.y = buttonY;
         this.cancelButton.x = this.confirmButton.x + this.confirmButton.width + buttonSpacing;
         this.cancelButton.y = buttonY;
         this.epilepsyWarningButton.x = this.cancelButton.x + this.cancelButton.width + buttonSpacing;
         this.epilepsyWarningButton.y = buttonY;
         this.closeButton.x = this.width - 18 - 20;
         this.closeButton.y = animatedScreenY + 18;
         if (!this.confirmationClosing) {
            this.renderCustomButton(graphics, this.confirmButton, mouseX, mouseY, -12255420, contentAlpha);
            this.renderCustomButton(graphics, this.cancelButton, mouseX, mouseY, -48060, contentAlpha);
            this.renderCustomButton(graphics, this.epilepsyWarningButton, mouseX, mouseY, -13244, contentAlpha);
            this.renderCustomButton(graphics, this.closeButton, mouseX, mouseY, -48060, contentAlpha);
         }
      }

      graphics.pose().popPose();
   }

   private void renderRewardsPanel(GuiGraphics graphics, int screenY, int mouseX, int mouseY) {
      float animProgress = this.rewardsPanelClosing ? 1.0F - this.rewardsPanelAnimProgress : this.rewardsPanelAnimProgress;
      float easedProgress = this.easeOutCubic(animProgress);
      int currentHeight = (int)(260.0F * easedProgress);
      int animatedScreenY = screenY + (260 - currentHeight) / 2;
      float alpha = this.rewardsPanelClosing ? 1.0F - this.rewardsPanelAnimProgress : 1.0F;
      graphics.pose().pushPose();
      if (this.rewardsPanelClosing) {
         this.renderFadedDetailsBackground(graphics, 0, animatedScreenY, this.width, currentHeight, alpha);
      } else {
         this.renderScreenBackground(graphics, 0, animatedScreenY, this.width, currentHeight);
         this.renderElegantBorders(graphics, 0, animatedScreenY, this.width, currentHeight, easedProgress);
      }

      if (easedProgress > 0.3F) {
         float contentAlpha = this.rewardsPanelClosing ? alpha : Math.min(1.0F, (easedProgress - 0.3F) / 0.7F);
         int contentX = 48;
         int contentY = animatedScreenY + 18 + 10;
         int contentWidth = this.width - 36 - 60;
         int scissorHeight = Math.max(0, currentHeight - 36 - 45);
         if (scissorHeight > 0) {
            this.enableScissor(contentX, contentY, contentWidth, scissorHeight);
            this.renderAllRewards(graphics, contentX, contentY, contentWidth, contentAlpha);
            this.disableScissor();
            if (this.rewardsPanelMaxScroll > 0.0F && !this.rewardsPanelClosing) {
               this.renderScrollbar(graphics, this.width - 18 - 20, contentY, scissorHeight);
            }
         }

         this.updateRewardsPanelButtons(0, animatedScreenY, this.width);
         if (!this.rewardsPanelClosing) {
            this.renderCustomButton(graphics, this.rewardsBackButton, mouseX, mouseY, -21948, contentAlpha);
            this.renderCustomButton(graphics, this.closeButton, mouseX, mouseY, -48060, contentAlpha);
         }
      }

      graphics.pose().popPose();
   }

   private int renderRequiredItemsDisplay(GuiGraphics graphics, int y, int contentWidth, int alphaInt) {
      List<BossScreenData.RequiredItem> requiredItems = this.bossData.getRequiredItems();
      Component requirementLabel = Component.translatable("gui.traveloptics.boss_screen.confirm.requires").withStyle(ChatFormatting.UNDERLINE);
      this.drawCenteredString(graphics, requirementLabel, y, this.applyAlpha(this.colors.borderHighlight, alphaInt));
      y += 9 + 10;
      int itemSize = 32;
      float pulse = Mth.sin(this.animationTime * 2.0F) * 0.3F + 0.7F;
      if (requiredItems.size() == 1) {
         BossScreenData.RequiredItem reqItem = requiredItems.get(0);
         ItemStack item = reqItem.getItem();
         int quantity = reqItem.getQuantity();
         int itemX = (this.width - itemSize) / 2;
         this.renderItemGlowAndCorners(graphics, itemX, y, itemSize, pulse, alphaInt);
         RenderSystem.enableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)alphaInt / 255.0F);
         graphics.pose().pushPose();
         graphics.pose().translate((float)itemX, (float)y, 0.0F);
         graphics.pose().scale(2.0F, 2.0F, 1.0F);
         graphics.renderItem(item, 0, 0);
         graphics.pose().popPose();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.disableBlend();
         if (quantity > 1) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 200.0F);
            this.renderQuantityText(graphics, "x" + quantity, itemX, y, itemSize, alphaInt);
            graphics.pose().popPose();
         }

         Component itemName = item.getHoverName();
         int nameX = (this.width - this.font.width(itemName)) / 2;
         int nameY = y + itemSize + 8;
         graphics.drawString(this.font, itemName, nameX, nameY, this.applyAlpha(this.colors.textColor, alphaInt), false);
         y += itemSize + 9 + 15;
      } else {
         int itemSpacing = 48;
         int totalWidth = requiredItems.size() * itemSize + (requiredItems.size() - 1) * (itemSpacing - itemSize);
         int startX = (this.width - totalWidth) / 2;

         for (int i = 0; i < requiredItems.size(); i++) {
            ItemStack item = requiredItems.get(i).getItem();
            int itemX = startX + i * itemSpacing;
            this.renderItemGlowAndCorners(graphics, itemX, y, itemSize, pulse, alphaInt);
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)alphaInt / 255.0F);
            graphics.pose().pushPose();
            graphics.pose().translate((float)itemX, (float)y, 0.0F);
            graphics.pose().scale(2.0F, 2.0F, 1.0F);
            graphics.renderItem(item, 0, 0);
            graphics.pose().popPose();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
         }

         for (int i = 0; i < requiredItems.size(); i++) {
            int quantity = requiredItems.get(i).getQuantity();
            if (quantity > 1) {
               int itemX = startX + i * itemSpacing;
               graphics.pose().pushPose();
               graphics.pose().translate(0.0F, 0.0F, 200.0F);
               this.renderQuantityText(graphics, "x" + quantity, itemX, y, itemSize, alphaInt);
               graphics.pose().popPose();
            }
         }

         y += itemSize + 10;
      }

      return y;
   }

   private int renderRequiredItemsSmall(GuiGraphics graphics, int y, int contentWidth, int alphaInt) {
      List<BossScreenData.RequiredItem> requiredItems = this.bossData.getRequiredItems();
      if (requiredItems.isEmpty()) {
         return y;
      } else {
         int itemSize = 18;
         int itemSpacing = 24;
         float pulse = Mth.sin(this.animationTime * 2.0F) * 0.3F + 0.7F;
         int totalWidth = requiredItems.size() * itemSize + (requiredItems.size() - 1) * (itemSpacing - itemSize);
         Component requiredText = Component.translatable("gui.traveloptics.boss_screen.confirm.requires");
         int textWidth = this.font.width(requiredText);
         int fullWidth = totalWidth + 6 + textWidth;
         int itemsX = (this.width - fullWidth) / 2;

         for (int i = 0; i < requiredItems.size(); i++) {
            BossScreenData.RequiredItem req = requiredItems.get(i);
            ItemStack item = req.getItem();
            int itemX = itemsX + i * itemSpacing;
            this.renderItemGlowAndCorners(graphics, itemX, y, itemSize, pulse, alphaInt);
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)alphaInt / 255.0F);
            graphics.pose().pushPose();
            graphics.pose().translate((float)itemX, (float)y, 0.0F);
            float scale = (float)itemSize / 16.0F;
            graphics.pose().scale(scale, scale, 1.0F);
            graphics.renderItem(item, 0, 0);
            graphics.pose().popPose();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            int quantity = req.getQuantity();
            if (quantity > 1) {
               String label = "x" + quantity;
               graphics.pose().pushPose();
               graphics.pose().translate(0.0F, 0.0F, 200.0F);
               this.renderQuantityText(graphics, label, itemX, y, itemSize, alphaInt);
               graphics.pose().popPose();
            }
         }

         int textX = itemsX + totalWidth + 6;
         int textY = y + (itemSize - 9) / 2;
         graphics.drawString(this.font, requiredText, textX, textY, this.applyAlpha(this.colors.textColor, alphaInt), false);
         return y + itemSize + 4;
      }
   }

   private int renderDifficultySelectionCompact(GuiGraphics graphics, int x, int y, int width, int alphaInt, int mouseX, int mouseY) {
      List<BossScreenData.DifficultyOption> difficulties = this.bossData.getDifficultyOptions();
      if (difficulties.isEmpty()) {
         return y;
      } else {
         int buttonWidth = 100;
         int buttonHeight = 20;
         int buttonSpacing = 6;
         int gapBetweenColumns = 45;
         int rightColumnWidth = 220;
         int screenCenterX = this.width / 2;
         int leftButtonX = screenCenterX - buttonWidth - gapBetweenColumns / 2;
         int rightColumnX = screenCenterX + gapBetweenColumns / 2;
         int totalHeight = difficulties.size() * buttonHeight + (difficulties.size() - 1) * buttonSpacing;
         int centeredStartY = y + 10;
         this.difficultyButtons.clear();
         int buttonY = centeredStartY;

         for (int i = 0; i < difficulties.size(); i++) {
            BossScreenData.DifficultyOption option = difficulties.get(i);
            BossInfoScreen.ButtonArea diffButton = new BossInfoScreen.ButtonArea(leftButtonX, buttonY, buttonWidth, buttonHeight, "");
            this.difficultyButtons.add(diffButton);
            boolean isSelected = this.selectedDifficulty == option.getDifficultyIndex();
            boolean isHovered = diffButton.isHovered(mouseX, mouseY);
            int bgColor;
            int borderColor;
            if (isSelected) {
               bgColor = this.applyAlpha(this.colors.borderHighlight, (int)((float)alphaInt * 0.3F));
               borderColor = this.applyAlpha(this.colors.borderHighlight, alphaInt);
            } else if (isHovered) {
               bgColor = this.applyAlpha(this.colors.bgDark, (int)((float)alphaInt * 0.8F));
               borderColor = this.applyAlpha(this.colors.borderAccent, alphaInt);
            } else {
               bgColor = this.applyAlpha(this.colors.bgDark, (int)((float)alphaInt * 0.6F));
               borderColor = this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.5F));
            }

            this.fillGradient(
               graphics,
               leftButtonX,
               buttonY,
               leftButtonX + buttonWidth,
               buttonY + buttonHeight,
               bgColor,
               this.applyAlpha(this.colors.bgDark, (int)((float)alphaInt * 0.85F))
            );
            this.renderBoxBorder(graphics, leftButtonX, buttonY, buttonWidth, buttonHeight, borderColor);
            if (isSelected) {
               graphics.fill(leftButtonX, buttonY, leftButtonX + 2, buttonY + buttonHeight, this.applyAlpha(this.colors.borderHighlight, alphaInt));
            }

            int textColor = isSelected ? this.applyAlpha(-1, alphaInt) : this.applyAlpha(this.colors.textColor, alphaInt);
            int textWidth = this.font.width(option.getName());
            int textX = leftButtonX + (buttonWidth - textWidth) / 2;
            int textY = buttonY + (buttonHeight - 8) / 2;
            graphics.drawString(this.font, option.getName(), textX, textY, textColor, false);
            buttonY += buttonHeight + buttonSpacing;
         }

         BossScreenData.DifficultyOption selectedOption = null;

         for (BossScreenData.DifficultyOption optionx : difficulties) {
            if (optionx.getDifficultyIndex() == this.selectedDifficulty) {
               selectedOption = optionx;
               break;
            }
         }

         if (selectedOption != null && !selectedOption.getBonuses().isEmpty()) {
            Component bonusLabel = Component.translatable("gui.traveloptics.boss_screen.difficulty.bonuses").withStyle(ChatFormatting.UNDERLINE);
            graphics.drawString(this.font, bonusLabel, rightColumnX, centeredStartY, this.applyAlpha(this.colors.borderHighlight, alphaInt), false);
            int var37 = centeredStartY + 9 + 6;
            int totalBonusHeight = 0;
            List<List<String>> wrappedBonuses = new ArrayList<>();

            for (Component bonus : selectedOption.getBonuses()) {
               String bonusText = "• " + bonus.getString();
               List<String> wrappedLines = this.wrapText(bonusText, this.font, rightColumnWidth - 4);
               wrappedBonuses.add(wrappedLines);
               totalBonusHeight += wrappedLines.size() * (9 + 2);
            }

            int viewportHeight = 5 * (9 + 2);
            this.difficultyBonusMaxScroll = (float)Math.max(0, totalBonusHeight - viewportHeight);
            this.enableScissor(rightColumnX, var37, rightColumnWidth, viewportHeight);
            int currentY = var37 - (int)this.difficultyBonusScrollOffset;

            for (List<String> wrappedBonus : wrappedBonuses) {
               for (int i = 0; i < wrappedBonus.size(); i++) {
                  String line = wrappedBonus.get(i);
                  int lineX = rightColumnX;
                  if (i > 0) {
                     lineX = rightColumnX + 8;
                  }

                  graphics.drawString(this.font, line, lineX, currentY, this.applyAlpha(this.colors.textColor, alphaInt), false);
                  currentY += 9 + 2;
               }
            }

            this.disableScissor();
            if (this.difficultyBonusMaxScroll > 0.0F) {
               this.renderDifficultyBonusScrollbar(graphics, rightColumnX + rightColumnWidth - 8, var37, viewportHeight, alphaInt);
            }

            y = var37 + viewportHeight + 10;
         } else {
            y = buttonY;
         }

         return Math.max(y, buttonY);
      }
   }

   private void renderBossInfo(GuiGraphics graphics, int x, int y, int width, float alpha) {
      int alphaInt = (int)(alpha * 255.0F);
      this.rewardClickAreas.clear();
      graphics.pose().pushPose();
      float nameScale = 1.8F;
      graphics.pose().scale(nameScale, nameScale, 1.0F);
      this.renderStaticGlowText(
         graphics,
         this.font,
         this.bossData.getBossName(),
         (int)((float)x / nameScale),
         (int)((float)y / nameScale),
         this.applyAlpha(this.colors.titleColor, 255),
         0.5F
      );
      graphics.pose().popPose();
      y += (int)(9.0F * nameScale) + 6;
      Component titleComp = this.bossData.getBossTitle().copy().withStyle(ChatFormatting.ITALIC);
      graphics.drawString(this.font, titleComp, x, y, this.applyAlpha(this.colors.subtitleColor, alphaInt), false);
      y += 9 + 8;
      this.renderDecorativeDivider(graphics, x, y, width, alphaInt);
      y += 14;
      y = this.renderLoreSection(graphics, x, y, width, alphaInt);
      y += 6;
      y = this.renderBattleSuggestions(graphics, x, y, alphaInt);
      y += 8;
      if (!this.bossData.getRewards().isEmpty()) {
         this.renderFancyRewardsSection(graphics, x, y, width, alpha);
      }
   }

   private int renderLoreSection(GuiGraphics graphics, int x, int y, int width, int alphaInt) {
      Component loreLabel = Component.translatable("gui.traveloptics.boss_screen.label.lore");
      this.renderSectionLabel(graphics, loreLabel, x, y, alphaInt);
      y += 9 + 4;
      List<String> loreLines = this.wrapText(this.bossData.getLoreText().getString(), this.font, width);
      this.loreContentHeight = loreLines.size() * 9;
      this.loreMaxScroll = (float)Math.max(0, this.loreContentHeight - this.loreViewportHeight);
      this.enableScissor(x, y, width, this.loreViewportHeight);
      int loreY = y - (int)this.loreScrollOffset;

      for (String line : loreLines) {
         graphics.drawString(this.font, line, x, loreY, this.applyAlpha(this.colors.textColor, alphaInt), false);
         loreY += 9;
      }

      this.disableScissor();
      if (this.loreMaxScroll > 0.0F) {
         this.renderLoreScrollbar(graphics, x + width + 2, y, this.loreViewportHeight, alphaInt);
      }

      return y + this.loreViewportHeight;
   }

   private int renderBattleSuggestions(GuiGraphics graphics, int x, int y, int alphaInt) {
      Component suggestLabel = Component.translatable("gui.traveloptics.boss_screen.label.suggestions");
      this.renderSectionLabel(graphics, suggestLabel, x, y, alphaInt);
      y += 9 + 4;

      for (int i = 0; i < Math.min(this.bossData.getBattleSuggestions().size(), 3); i++) {
         Component suggestion = this.bossData.getBattleSuggestions().get(i);
         Component bullet = Component.literal("• ").append(suggestion);
         graphics.drawString(this.font, bullet, x, y, this.applyAlpha(this.colors.textColor, alphaInt), false);
         y += 9;
      }

      return y;
   }

   private void renderFancyRewardsSection(GuiGraphics graphics, int x, int y, int width, float alpha) {
      int alphaInt = (int)(alpha * 255.0F);
      Component rewardLabel = Component.translatable("gui.traveloptics.boss_screen.label.rewards");
      this.renderSectionLabel(graphics, rewardLabel, x, y, alphaInt);
      y += 9 + 10;
      float pulse = Mth.sin(this.animationTime * 2.0F) * 0.3F + 0.7F;
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
      int itemSize = 24;
      int itemSpacing = 32;
      int startX = x + 4;
      int maxDisplay = 8;
      int displayCount = Math.min(this.bossData.getRewards().size(), maxDisplay);

      for (int i = 0; i < displayCount; i++) {
         BossScreenData.RewardItem rewardItem = this.bossData.getRewards().get(i);
         ItemStack reward = rewardItem.getItem();
         int itemX = startX + i * itemSpacing;
         boolean isHovered = this.isItemHovered(itemX, y, itemSize);
         float hoverScale = isHovered ? 1.15F : 1.0F;
         this.renderRewardItem(graphics, rewardItem, itemX, y, itemSize, hoverScale, alphaInt, isHovered);
         this.rewardClickAreas.add(new BossInfoScreen.ItemClickArea(itemX, y, itemSize, itemSize, reward));
      }

      if (this.bossData.getRewards().size() > maxDisplay) {
         int dividerX = startX + displayCount * itemSpacing + 6;
         int dividerWidth = 4;
         this.viewAllRewardsButton.x = dividerX - 2;
         this.viewAllRewardsButton.y = y;
         this.viewAllRewardsButton.width = dividerWidth + 4;
         this.viewAllRewardsButton.height = itemSize;
         boolean isHovered = this.viewAllRewardsButton
            .isHovered(
               (int)(this.minecraft.mouseHandler.xpos() * (double)this.minecraft.getWindow().getGuiScaledWidth() / (double)this.minecraft.getWindow().getScreenWidth()),
               (int)(this.minecraft.mouseHandler.ypos() * (double)this.minecraft.getWindow().getGuiScaledHeight() / (double)this.minecraft.getWindow().getScreenHeight())
            );
         int barTop = isHovered
            ? this.applyAlpha(this.colors.borderHighlight, (int)((float)alphaInt * pulse))
            : this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.7F));
         int barBottom = isHovered
            ? this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * pulse))
            : this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.35F));
         this.fillGradient(graphics, dividerX, y, dividerX + dividerWidth, y + itemSize, barTop, barBottom);
         if (isHovered) {
            int glowAlpha = (int)((float)alphaInt * pulse * 0.15F);
            int glowColor = glowAlpha << 24 | this.colors.borderHighlight & 16777215;
            graphics.fill(dividerX - 2, y, dividerX, y + itemSize, glowColor);
            graphics.fill(dividerX + dividerWidth, y, dividerX + dividerWidth + 2, y + itemSize, glowColor);
         }
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   private boolean isItemHovered(int itemX, int itemY, int itemSize) {
      if (this.selectedItem == null && this.minecraft != null) {
         int mouseX = (int)(this.minecraft.mouseHandler.xpos() * (double)this.minecraft.getWindow().getGuiScaledWidth() / (double)this.minecraft.getWindow().getScreenWidth());
         int mouseY = (int)(this.minecraft.mouseHandler.ypos() * (double)this.minecraft.getWindow().getGuiScaledHeight() / (double)this.minecraft.getWindow().getScreenHeight());
         return mouseX >= itemX && mouseX < itemX + itemSize && mouseY >= itemY && mouseY < itemY + itemSize;
      } else {
         return false;
      }
   }

   private void renderRewardItem(
      GuiGraphics graphics, BossScreenData.RewardItem rewardItem, int itemX, int itemY, int itemSize, float hoverScale, int alphaInt, boolean isHovered
   ) {
      ItemStack reward = rewardItem.getItem();
      BossScreenData.RewardRarity rarity = rewardItem.getRarity();
      int centerX = itemX + itemSize / 2;
      int centerY = itemY + itemSize / 2;
      graphics.pose().pushPose();
      graphics.pose().translate((float)centerX, (float)centerY, 0.0F);
      graphics.pose().scale(hoverScale, hoverScale, 1.0F);
      graphics.pose().translate((float)(-centerX), (float)(-centerY), 0.0F);
      float pulse = Mth.sin(this.animationTime * 2.0F) * 0.3F + 0.7F;
      this.renderRarityGlow(graphics, itemX, itemY, itemSize, pulse, rarity, alphaInt);
      this.renderRarityCorners(graphics, itemX, itemY, itemSize, pulse, rarity, alphaInt);
      graphics.pose().translate((float)itemX, (float)itemY, 0.0F);
      graphics.pose().scale(1.5F, 1.5F, 1.0F);
      graphics.renderItem(reward, 0, 0);
      graphics.renderItemDecorations(this.font, reward, 0, 0);
      graphics.pose().popPose();
   }

   private void renderAllRewards(GuiGraphics graphics, int x, int y, int width, float alpha) {
      int alphaInt = (int)(alpha * 255.0F);
      this.allRewardsClickAreas.clear();
      int startY = y - (int)this.rewardsPanelScrollOffset;
      Component title = Component.translatable("gui.traveloptics.boss_screen.label.all_rewards");
      this.drawCenteredScaledText(graphics, title, 1.5F, startY, this.applyAlpha(this.colors.titleColor, alphaInt), true);
      int currentY = startY + (int)(9.0F * 1.5F) + 10;
      int dividerWidth = (int)((float)width * 0.6F);
      int dividerX = x + (width - dividerWidth) / 2;
      this.renderCenteredDecorativeDivider(graphics, dividerX, currentY, dividerWidth, alphaInt);
      currentY += 20;
      int itemSize = 32;
      int itemSpacing = 40;
      int itemsPerRow = 12;
      int totalItems = this.bossData.getRewards().size();
      float pulse = Mth.sin(this.animationTime * 2.0F) * 0.3F + 0.7F;
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
      int totalRows = (totalItems + itemsPerRow - 1) / itemsPerRow;

      for (int row = 0; row < totalRows; row++) {
         int itemsInThisRow = Math.min(itemsPerRow, totalItems - row * itemsPerRow);
         int rowWidth = itemsInThisRow * itemSpacing - (itemSpacing - itemSize);
         int rowStartX = x + (width - rowWidth) / 2;

         for (int col = 0; col < itemsInThisRow; col++) {
            int i = row * itemsPerRow + col;
            int itemX = rowStartX + col * itemSpacing;
            int itemY = currentY + row * itemSpacing;
            BossScreenData.RewardItem rewardItem = this.bossData.getRewards().get(i);
            ItemStack reward = rewardItem.getItem();
            boolean isHovered = this.isItemHovered(itemX, itemY, itemSize);
            float hoverScale = isHovered ? 1.15F : 1.0F;
            graphics.pose().pushPose();
            int centerX = itemX + itemSize / 2;
            int centerY = itemY + itemSize / 2;
            graphics.pose().translate((float)centerX, (float)centerY, 0.0F);
            graphics.pose().scale(hoverScale, hoverScale, 1.0F);
            graphics.pose().translate((float)(-centerX), (float)(-centerY), 0.0F);
            this.renderRarityGlow(graphics, itemX, itemY, itemSize, pulse, rewardItem.getRarity(), alphaInt);
            this.renderRarityCorners(graphics, itemX, itemY, itemSize, pulse, rewardItem.getRarity(), alphaInt);
            graphics.pose().translate((float)itemX, (float)itemY, 0.0F);
            graphics.pose().scale(2.0F, 2.0F, 1.0F);
            graphics.renderItem(reward, 0, 0);
            graphics.renderItemDecorations(this.font, reward, 0, 0);
            graphics.pose().popPose();
            this.allRewardsClickAreas.add(new BossInfoScreen.ItemClickArea(itemX, itemY, itemSize, itemSize, reward));
         }
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
      this.rewardsPanelContentHeight = (int)(9.0F * 1.5F) + 10 + 20 + totalRows * itemSpacing + 20;
      this.rewardsPanelMaxScroll = (float)Math.max(0, this.rewardsPanelContentHeight - this.rewardsPanelViewportHeight);
   }

   private void renderAdvancedInfo(GuiGraphics graphics, int x, int y, int width, float alpha) {
      int alphaInt = (int)(alpha * 255.0F);
      this.spoilerClickArea = null;
      int startY = y - (int)this.scrollOffset;
      Component title = Component.translatable("gui.traveloptics.boss_screen.advanced_info.title");
      graphics.pose().pushPose();
      graphics.pose().scale(1.5F, 1.5F, 1.0F);
      this.renderAnimatedGlowText(
         graphics, this.font, title, (int)((float)x / 1.5F), (int)((float)startY / 1.5F), this.applyAlpha(this.colors.titleColor, alphaInt), 0.6F
      );
      graphics.pose().popPose();
      int currentY = startY + (int)(9.0F * 1.5F) + 8;
      Component bossName = this.bossData.getBossName().copy().withStyle(ChatFormatting.ITALIC);
      graphics.drawString(this.font, bossName, x, currentY, this.applyAlpha(this.colors.subtitleColor, alphaInt), false);
      currentY += 9 + 10;

      for (BossScreenData.AdvancedInfo info : this.bossData.getAdvancedInfoSections()) {
         currentY = this.renderAdvancedInfoSection(graphics, x, currentY, width - 20, info, alphaInt);
         currentY += 10;
      }

      List<BossScreenData.AdvancedInfo> spoilerSections = this.bossData.getSpoilerInfoSections();
      if (!spoilerSections.isEmpty()) {
         currentY += 6;
         currentY = this.renderSpoilerSection(graphics, x, currentY, width, spoilerSections, alphaInt);
      }

      this.contentHeight = currentY - startY;
      this.maxScroll = (float)Math.max(0, this.contentHeight - this.viewportHeight);
   }

   private int renderAdvancedInfoSection(GuiGraphics graphics, int x, int y, int width, BossScreenData.AdvancedInfo info, int alphaInt) {
      Component sectionTitle = info.getTitle().copy();
      graphics.drawString(this.font, sectionTitle, x, y, this.applyAlpha(this.colors.borderHighlight, alphaInt), false);
      y += 9 + 4;

      for (String line : this.wrapText(info.getDescription().getString(), this.font, width)) {
         graphics.drawString(this.font, line, x + 8, y, this.applyAlpha(this.colors.textColor, alphaInt), false);
         y += 9;
      }

      return y;
   }

   private int renderSpoilerSection(GuiGraphics graphics, int x, int y, int width, List<BossScreenData.AdvancedInfo> spoilerSections, int alphaInt) {
      return !this.spoilersRevealed
         ? this.renderUnrevealedSpoiler(graphics, x, y, width, alphaInt)
         : this.renderRevealedSpoiler(graphics, x, y, width, spoilerSections, alphaInt);
   }

   private int renderUnrevealedSpoiler(GuiGraphics graphics, int x, int y, int width, int alphaInt) {
      int boxHeight = 9 * 2 + 22;
      boolean isHovered = this.isSpoilerHovered(x, y, width, boxHeight);
      int bgColor = isHovered
         ? this.applyAlpha(this.colors.bgDark, (int)((float)alphaInt * 0.8F))
         : this.applyAlpha(this.colors.bgDark, (int)((float)alphaInt * 0.6F));
      graphics.fill(x, y, x + width, y + boxHeight, bgColor);
      int borderColor = isHovered
         ? this.applyAlpha(this.colors.borderHighlight, alphaInt)
         : this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.7F));
      this.renderBoxBorder(graphics, x, y, width, boxHeight, borderColor);
      int textBlockHeight = 9 * 2 + 6;
      int textStartY = y + (boxHeight - textBlockHeight) / 2;
      Component revealText = Component.translatable("gui.traveloptics.boss_screen.spoiler.click_reveal");
      int textColor = isHovered ? this.applyAlpha(-1, alphaInt) : this.applyAlpha(this.colors.subtitleColor, alphaInt);
      this.drawCenteredString(graphics, revealText, textStartY, textColor);
      Component hintText = Component.translatable("gui.traveloptics.boss_screen.spoiler.challenge_hint").withStyle(ChatFormatting.ITALIC);
      int hintColor = isHovered ? this.applyAlpha(-3355444, alphaInt) : this.applyAlpha(this.colors.subtitleColor, (int)((float)alphaInt * 0.7F));
      this.drawCenteredString(graphics, hintText, textStartY + 9 + 4, hintColor);
      this.spoilerClickArea = new BossInfoScreen.SpoilerClickArea(x, y, width, boxHeight);
      return y + boxHeight;
   }

   private int renderRevealedSpoiler(GuiGraphics graphics, int x, int y, int width, List<BossScreenData.AdvancedInfo> spoilerSections, int alphaInt) {
      Component spoilerLabel = Component.translatable("gui.traveloptics.boss_screen.label.spoilers");
      this.renderSpoilerDividerWithLabel(graphics, x, y, width, spoilerLabel, alphaInt);
      y += 18;

      for (BossScreenData.AdvancedInfo spoilerInfo : spoilerSections) {
         y = this.renderAdvancedInfoSection(graphics, x, y, width, spoilerInfo, alphaInt);
         y += 12;
      }

      return y;
   }

   private boolean isSpoilerHovered(int x, int y, int width, int height) {
      if (this.minecraft == null) {
         return false;
      } else {
         int mouseX = (int)(this.minecraft.mouseHandler.xpos() * (double)this.minecraft.getWindow().getGuiScaledWidth() / (double)this.minecraft.getWindow().getScreenWidth());
         int mouseY = (int)(this.minecraft.mouseHandler.ypos() * (double)this.minecraft.getWindow().getGuiScaledHeight() / (double)this.minecraft.getWindow().getScreenHeight());
         return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
      }
   }

   private void renderPersonalSuggestionsPage(GuiGraphics graphics, int screenY, int mouseX, int mouseY) {
      float animProgress = this.personalSuggestionsClosing ? 1.0F - this.personalSuggestionsAnimProgress : this.personalSuggestionsAnimProgress;
      float easedProgress = this.easeOutCubic(animProgress);
      int currentHeight = (int)(260.0F * easedProgress);
      int animatedScreenY = screenY + (260 - currentHeight) / 2;
      float alpha = this.personalSuggestionsClosing ? 1.0F - this.personalSuggestionsAnimProgress : 1.0F;
      graphics.pose().pushPose();
      if (this.personalSuggestionsClosing) {
         this.renderFadedDetailsBackground(graphics, 0, animatedScreenY, this.width, currentHeight, alpha);
      } else {
         this.renderScreenBackground(graphics, 0, animatedScreenY, this.width, currentHeight);
         this.renderElegantBorders(graphics, 0, animatedScreenY, this.width, currentHeight, easedProgress);
      }

      if (easedProgress > 0.3F) {
         float contentAlpha = this.personalSuggestionsClosing ? alpha : Math.min(1.0F, (easedProgress - 0.3F) / 0.7F);
         int contentX = 48;
         int contentY = animatedScreenY + 18 + 10;
         int contentWidth = this.width - 36 - 60;
         int scissorHeight = Math.max(0, currentHeight - 36 - 45);
         if (scissorHeight > 0) {
            this.enableScissor(contentX, contentY, contentWidth, scissorHeight);
            this.renderPersonalSuggestionsContent(graphics, contentX, contentY, contentWidth, contentAlpha);
            this.disableScissor();
            if (this.personalSuggestionsMaxScroll > 0.0F && !this.personalSuggestionsClosing) {
               int scrollbarX = this.width - 18 - 3;
               int scrollbarY = contentY + 24;
               int scrollbarHeight = scissorHeight - 24;
               this.renderScrollbar(graphics, scrollbarX, scrollbarY, scrollbarHeight);
            }
         }

         this.updatePersonalSuggestionsPageButtons(0, animatedScreenY, this.width);
         if (!this.personalSuggestionsClosing) {
            this.renderCustomButton(graphics, this.backButton, mouseX, mouseY, -21948, contentAlpha);
            this.renderCustomButton(graphics, this.closeButton, mouseX, mouseY, -48060, contentAlpha);
         }
      }

      graphics.pose().popPose();
   }

   private void renderPersonalSuggestionsContent(GuiGraphics graphics, int contentX, int contentY, int contentWidth, float contentAlpha) {
      int alphaInt = (int)(contentAlpha * 255.0F);
      int currentY = contentY - (int)this.personalSuggestionsScrollOffset;
      Component title = Component.translatable("gui.traveloptics.boss_screen.personal_suggestions.title");
      graphics.pose().pushPose();
      graphics.pose().scale(1.5F, 1.5F, 1.0F);
      this.renderAnimatedGlowText(
         graphics, this.font, title, (int)((float)contentX / 1.5F), (int)((float)currentY / 1.5F), this.applyAlpha(this.colors.titleColor, alphaInt), 0.6F
      );
      graphics.pose().popPose();
      currentY += (int)(9.0F * 1.5F) + 8;
      Component bossName = this.bossData.getBossName().copy().withStyle(ChatFormatting.ITALIC);
      graphics.drawString(this.font, bossName, contentX, currentY, this.applyAlpha(this.colors.subtitleColor, alphaInt), false);
      currentY += 9 + 10;
      List<Component> suggestions = this.bossData.getPersonalSuggestions();
      int bulletSize = 4;
      int bulletMargin = 15;
      int lineSpacing = 3;

      for (Component suggestion : suggestions) {
         List<String> wrappedLines = this.wrapText(suggestion.getString(), this.font, contentWidth - bulletMargin - 5);

         for (int i = 0; i < wrappedLines.size(); i++) {
            if (i == 0) {
               int bulletY = currentY + 9 / 2 - bulletSize / 2;
               graphics.fill(contentX, bulletY, contentX + bulletSize, bulletY + bulletSize, this.applyAlpha(this.colors.borderHighlight, alphaInt));
               graphics.drawString(
                  this.font, wrappedLines.get(i), contentX + bulletMargin, currentY, this.applyAlpha(this.colors.textColor, alphaInt), false
               );
            } else {
               graphics.drawString(
                  this.font, wrappedLines.get(i), contentX + bulletMargin, currentY, this.applyAlpha(this.colors.textColor, alphaInt), false
               );
            }

            currentY += 9;
         }

         currentY += lineSpacing;
      }

      int totalHeight = currentY + (int)this.personalSuggestionsScrollOffset - contentY;
      this.personalSuggestionsMaxScroll = (float)Math.max(0, totalHeight - this.viewportHeight);
   }

   private void updatePersonalSuggestionsPageButtons(int screenX, int screenY, int screenWidth) {
      int buttonY = screenY + 260 - 18 - 23;
      this.backButton.x = 18;
      this.backButton.y = buttonY;
      this.closeButton.x = screenWidth - 18 - 20;
      this.closeButton.y = screenY + 18;
   }

   private void renderEpilepsyWarningPage(GuiGraphics graphics, int screenY, int mouseX, int mouseY) {
      float animProgress = this.epilepsyWarningClosing ? 1.0F - this.epilepsyWarningAnimProgress : this.epilepsyWarningAnimProgress;
      float easedProgress = this.easeOutCubic(animProgress);
      int currentHeight = (int)(260.0F * easedProgress);
      int animatedScreenY = screenY + (260 - currentHeight) / 2;
      float alpha = this.epilepsyWarningClosing ? 1.0F - this.epilepsyWarningAnimProgress : 1.0F;
      graphics.pose().pushPose();
      if (this.epilepsyWarningClosing) {
         this.renderFadedDetailsBackground(graphics, 0, animatedScreenY, this.width, currentHeight, alpha);
      } else {
         this.renderScreenBackground(graphics, 0, animatedScreenY, this.width, currentHeight);
         this.renderElegantBorders(graphics, 0, animatedScreenY, this.width, currentHeight, easedProgress);
      }

      if (easedProgress > 0.3F) {
         float contentAlpha = this.epilepsyWarningClosing ? alpha : Math.min(1.0F, (easedProgress - 0.3F) / 0.7F);
         int alphaInt = (int)(contentAlpha * 255.0F);
         int contentX = 48;
         int contentY = animatedScreenY + 18 + 10;
         int contentWidth = this.width - 36 - 60;
         String originalBackLabel = this.backButton.label;
         this.backButton.label = "gui.traveloptics.boss_screen.warning.epilepsy.understood";
         Component title = Component.translatable("gui.traveloptics.boss_screen.warning.epilepsy.title");
         graphics.pose().pushPose();
         float titleScale = 1.5F;
         graphics.pose().scale(titleScale, titleScale, 1.0F);
         int titlePixelWidth = this.font.width(title);
         int titleDrawX = (int)(((float)this.width - (float)titlePixelWidth * titleScale) / 2.0F / titleScale);
         int titleDrawY = (int)((float)contentY / titleScale);
         this.renderAnimatedGlowText(graphics, this.font, title, titleDrawX, titleDrawY, this.applyAlpha(this.colors.titleColor, alphaInt), 0.6F);
         graphics.pose().popPose();
         contentY += (int)(9.0F * titleScale) + 10;
         contentY += 8;
         int dividerWidth = (int)((float)contentWidth * 0.7F);
         int dividerX = contentX + (contentWidth - dividerWidth) / 2;
         this.renderCenteredDecorativeDivider(graphics, dividerX, contentY, dividerWidth, alphaInt);
         contentY += 16;
         Component desc = Component.translatable("gui.traveloptics.boss_screen.warning.epilepsy.description");
         String raw = desc.getString();
         int descWidth = (int)((float)contentWidth * 0.5F);

         for (String line : this.wrapText(raw, this.font, descWidth)) {
            int lineWidth = this.font.width(line);
            int lineX = (this.width - lineWidth) / 2;
            graphics.drawString(this.font, line, lineX, contentY, this.applyAlpha(this.colors.textColor, alphaInt), false);
            contentY += 9;
         }

         this.updateEpilepsyWarningPageButtons(0, animatedScreenY, this.width);
         if (!this.epilepsyWarningClosing) {
            this.renderCustomButton(graphics, this.backButton, mouseX, mouseY, -21948, contentAlpha);
            this.renderCustomButton(graphics, this.closeButton, mouseX, mouseY, -48060, contentAlpha);
         }

         this.backButton.label = originalBackLabel;
      }

      graphics.pose().popPose();
   }

   private void updateEpilepsyWarningPageButtons(int screenX, int screenY, int screenWidth) {
      int buttonY = screenY + 260 - 18 - 23;
      this.backButton.x = (screenWidth - this.backButton.width) / 2;
      this.backButton.y = buttonY;
      this.closeButton.x = screenWidth - 18 - 20;
      this.closeButton.y = screenY + 18;
   }

   private void renderItemPopup(GuiGraphics graphics, int mouseX, int mouseY) {
      if (this.selectedItem != null || !(this.itemPopupProgress <= 0.0F)) {
         if (this.selectedItem != null) {
            graphics.fill(0, 0, this.width, this.height, -1946157056);
         }

         float easedProgress = this.easeOutCubic(this.itemPopupProgress);
         int popupX = (this.width - 220) / 2;
         int popupY = (this.height - 300) / 2;
         this.itemPopupCloseButton.x = popupX + 220 - 22;
         this.itemPopupCloseButton.y = popupY + 4;
         graphics.pose().pushPose();
         float scale = 0.8F + easedProgress * 0.2F;
         int centerX = popupX + 110;
         int centerY = popupY + 150;
         graphics.pose().translate((float)centerX, (float)centerY, 300.0F);
         graphics.pose().scale(scale, scale, 1.0F);
         graphics.pose().translate((float)(-centerX), (float)(-centerY), 0.0F);
         int alpha = (int)(easedProgress * 255.0F);
         int bgAlpha = (int)(easedProgress * 240.0F);
         graphics.fill(popupX, popupY, popupX + 220, popupY + 300, this.applyAlpha(this.colors.bgDark, bgAlpha));
         this.fillGradient(
            graphics, popupX, popupY, popupX + 220, popupY + 150, this.applyAlpha(this.colors.bgBase, bgAlpha), this.applyAlpha(this.colors.bgDark, bgAlpha)
         );
         this.renderBoxBorder(graphics, popupX, popupY, 220, 300, this.applyAlpha(this.colors.borderAccent, alpha));
         this.renderShadedBorders(graphics, popupX, popupY, 220, 300, alpha);
         if (this.selectedItem != null) {
            this.renderItemPopupContent(graphics, popupX, popupY, easedProgress);
         }

         this.renderCustomButton(graphics, this.itemPopupCloseButton, mouseX, mouseY, -48060, easedProgress);
         graphics.pose().popPose();
      }
   }

   private void renderItemPopupContent(GuiGraphics graphics, int popupX, int popupY, float alpha) {
      int alphaInt = (int)(alpha * 255.0F);
      int contentX = popupX + 15;
      int contentY = popupY + 15;
      int contentWidth = 190;
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
      int iconSize = 48;
      int iconX = popupX + (220 - iconSize) / 2;
      graphics.pose().pushPose();
      graphics.pose().translate((float)iconX, (float)contentY, 0.0F);
      graphics.pose().scale(3.0F, 3.0F, 1.0F);
      graphics.renderItem(this.selectedItem, 0, 0);
      graphics.pose().popPose();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
      contentY += iconSize + 10;
      Component itemName = this.selectedItem.getHoverName();
      this.drawCenteredString(graphics, itemName, contentY, this.applyAlpha(this.colors.titleColor, alphaInt));
      contentY += 9 + 4;
      Rarity rarity = this.selectedItem.getRarity();
      String rarityFormatted = this.formatRarityName(rarity.name());
      Component rarityText = Component.translatable("gui.traveloptics.boss_screen.item_popup.rarity")
         .append(": ")
         .append(Component.literal(rarityFormatted));
      this.drawCenteredString(graphics, rarityText, contentY, this.applyAlpha(this.colors.subtitleColor, alphaInt));
      contentY += 9 + 10;
      this.renderCenteredDecorativeDivider(graphics, contentX, contentY, contentWidth, alphaInt);
      contentY += 14;
      Component tooltipLabel = Component.translatable("gui.traveloptics.boss_screen.item_popup.description").withStyle(ChatFormatting.UNDERLINE);
      this.drawCenteredString(graphics, tooltipLabel, contentY, this.applyAlpha(this.colors.borderHighlight, alphaInt));
      contentY += 9 + 6;
      int tooltipViewportHeight = 110;
      List<Component> tooltip = this.selectedItem.getTooltipLines(
         net.minecraft.world.item.Item.TooltipContext.of(this.minecraft.level), this.minecraft.player, Default.NORMAL
      );
      List<Component> processedTooltip = new ArrayList<>();

      for (int i = 1; i < tooltip.size(); i++) {
         Component line = tooltip.get(i);
         String plainText = line.getString();
         if (this.font.width(plainText) <= contentWidth) {
            processedTooltip.add(line);
         } else {
            for (String wrappedLine : this.wrapText(plainText, this.font, contentWidth)) {
               processedTooltip.add(Component.literal(wrappedLine).withStyle(line.getStyle()));
            }
         }
      }

      int tooltipContentHeight = processedTooltip.size() * 9;
      this.itemTooltipMaxScroll = (float)Math.max(0, tooltipContentHeight - tooltipViewportHeight);
      this.enableScissor(contentX, contentY, contentWidth, tooltipViewportHeight);
      int tooltipY = contentY - (int)this.itemTooltipScroll;

      for (Component line : processedTooltip) {
         graphics.drawString(this.font, line, contentX, tooltipY, this.applyAlpha(-1, alphaInt), false);
         tooltipY += 9;
      }

      this.disableScissor();
      if (this.itemTooltipMaxScroll > 0.0F) {
         this.renderItemTooltipScrollbar(graphics, popupX + 220 - 22, contentY, tooltipViewportHeight, alphaInt);
      }

      contentY = contentY + tooltipViewportHeight + 10;
      Component note = Component.translatable("gui.traveloptics.boss_screen.item_popup.modpack_note").withStyle(ChatFormatting.ITALIC);

      for (String line : this.wrapText(note.getString(), this.font, contentWidth)) {
         graphics.drawString(this.font, line, contentX, contentY, this.applyAlpha(this.colors.subtitleColor, (int)((float)alphaInt * 0.7F)), false);
         contentY += 9;
      }
   }

   private void renderItemTooltipScrollbar(GuiGraphics graphics, int x, int y, int height, int alphaInt) {
      if (!(this.itemTooltipMaxScroll <= 0.0F)) {
         int scrollbarWidth = 4;
         int scrollbarX = x + 4;
         graphics.fill(scrollbarX, y, scrollbarX + scrollbarWidth, y + height, this.applyAlpha(1610612736, alphaInt));
         float visibleRatio = 110.0F / (110.0F + this.itemTooltipMaxScroll);
         int thumbHeight = Math.max(10, (int)((float)height * visibleRatio));
         float scrollRatio = this.itemTooltipScroll / this.itemTooltipMaxScroll;
         int thumbY = y + (int)((float)(height - thumbHeight) * scrollRatio);
         graphics.fill(scrollbarX, thumbY, scrollbarX + scrollbarWidth, thumbY + thumbHeight, this.applyAlpha(this.colors.borderAccent, alphaInt));
      }
   }

   private String formatRarityName(String rarityName) {
      if (rarityName.contains(":")) {
         rarityName = rarityName.substring(rarityName.lastIndexOf(":") + 1);
      }

      StringBuilder formatted = new StringBuilder();
      String[] words = rarityName.toLowerCase().split("_");

      for (int i = 0; i < words.length; i++) {
         if (i > 0) {
            formatted.append(" ");
         }

         String word = words[i];
         if (!word.isEmpty()) {
            formatted.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
               formatted.append(word.substring(1));
            }
         }
      }

      return formatted.toString();
   }

   private void renderStaticGlowText(GuiGraphics graphics, Font font, Component text, int x, int y, int baseColor, float intensity) {
      int rgb = baseColor & 16777215;
      int glowAlpha = (int)(intensity * 80.0F);

      for (int i = 2; i >= 1; i--) {
         int layerAlpha = glowAlpha / i;
         int layerColor = layerAlpha << 24 | rgb;
         graphics.drawString(font, text, x - i, y - i, layerColor, false);
         graphics.drawString(font, text, x + i, y - i, layerColor, false);
         graphics.drawString(font, text, x - i, y + i, layerColor, false);
         graphics.drawString(font, text, x + i, y + i, layerColor, false);
      }

      graphics.drawString(font, text, x, y, baseColor, false);
   }

   private void renderAnimatedGlowText(GuiGraphics graphics, Font font, Component text, int x, int y, int baseColor, float intensity) {
      int rgb = baseColor & 16777215;
      float pulse = Mth.sin(this.animationTime * 2.0F) * 0.5F + 0.5F;
      int glowAlpha = (int)(intensity * pulse * 70.0F) + 30;
      int glowColor = glowAlpha << 24 | rgb;
      graphics.drawString(font, text, x - 1, y - 1, glowColor, false);
      graphics.drawString(font, text, x + 1, y - 1, glowColor, false);
      graphics.drawString(font, text, x - 1, y + 1, glowColor, false);
      graphics.drawString(font, text, x + 1, y + 1, glowColor, false);
      graphics.drawString(font, text, x, y, baseColor, false);
   }

   private void renderDecorativeDivider(GuiGraphics graphics, int x, int y, int width, int alphaInt) {
      int lineY = y + 3;
      this.renderDiamond(graphics, x, lineY, 2, this.applyAlpha(this.colors.borderHighlight, alphaInt));
      int markerX = x + 6;
      graphics.fill(markerX, lineY - 1, markerX + 3, lineY + 2, this.applyAlpha(this.colors.borderAccent, alphaInt));
      int lineStart = markerX + 6;
      int lineLength = (int)((float)width * 0.5F);

      for (int i = 0; i < lineLength; i++) {
         float progress = (float)i / (float)lineLength;
         int alpha = (int)((float)alphaInt * (1.0F - progress * 0.6F));
         graphics.fill(lineStart + i, lineY, lineStart + i + 1, lineY + 1, this.applyAlpha(this.colors.borderAccent, alpha));
      }

      int endX = lineStart + lineLength + 3;
      this.renderDiamond(graphics, endX, lineY, 2, this.applyAlpha(this.colors.borderAccent, alphaInt / 2));
      int dashX = endX + 5;
      graphics.fill(dashX, lineY, dashX + 3, lineY + 1, this.applyAlpha(this.colors.borderAccent, alphaInt / 3));
   }

   private void renderCenteredDecorativeDivider(GuiGraphics graphics, int x, int y, int width, int alphaInt) {
      int centerX = x + width / 2;
      int lineY = y + 3;
      int lineLength = (int)((float)width * 0.35F);
      this.renderDiamond(graphics, centerX, lineY, 2, this.applyAlpha(this.colors.borderHighlight, alphaInt));
      int smallDiamondOffset = 6;
      this.renderDiamond(graphics, centerX - smallDiamondOffset, lineY, 1, this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.8F)));
      this.renderDiamond(graphics, centerX + smallDiamondOffset, lineY, 1, this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.8F)));
      int leftLineStart = centerX - smallDiamondOffset - 4;
      int leftLineEnd = centerX - lineLength;

      for (int i = 0; i < leftLineStart - leftLineEnd; i++) {
         float progress = (float)i / (float)(leftLineStart - leftLineEnd);
         int alpha = (int)((float)alphaInt * (1.0F - progress * 0.5F));
         graphics.fill(leftLineStart - i, lineY, leftLineStart - i + 1, lineY + 1, this.applyAlpha(this.colors.borderAccent, alpha));
      }

      int rightLineStart = centerX + smallDiamondOffset + 4;
      int rightLineEnd = centerX + lineLength;

      for (int i = 0; i < rightLineEnd - rightLineStart; i++) {
         float progress = (float)i / (float)(rightLineEnd - rightLineStart);
         int alpha = (int)((float)alphaInt * (1.0F - progress * 0.5F));
         graphics.fill(rightLineStart + i, lineY, rightLineStart + i + 1, lineY + 1, this.applyAlpha(this.colors.borderAccent, alpha));
      }

      this.renderDiamond(graphics, leftLineEnd, lineY, 2, this.applyAlpha(this.colors.borderHighlight, (int)((float)alphaInt * 0.6F)));
      this.renderDiamond(graphics, rightLineEnd, lineY, 2, this.applyAlpha(this.colors.borderHighlight, (int)((float)alphaInt * 0.6F)));
      graphics.fill(leftLineEnd - 6, lineY, leftLineEnd - 3, lineY + 1, this.applyAlpha(this.colors.borderAccent, alphaInt / 3));
      graphics.fill(rightLineEnd + 3, lineY, rightLineEnd + 6, lineY + 1, this.applyAlpha(this.colors.borderAccent, alphaInt / 3));
   }

   private void renderSpoilerDividerWithLabel(GuiGraphics graphics, int x, int y, int width, Component label, int alphaInt) {
      int lineY = y + 3;
      int diamondX = x + 3;
      this.renderDiamond(graphics, diamondX, lineY, 2, this.applyAlpha(this.colors.borderHighlight, alphaInt));
      int markerX = diamondX + 6;
      graphics.fill(markerX, lineY - 1, markerX + 3, lineY + 2, this.applyAlpha(this.colors.borderAccent, alphaInt));
      int lineStart = markerX + 6;
      int shortLineLength = 8;

      for (int i = 0; i < shortLineLength; i++) {
         graphics.fill(lineStart + i, lineY, lineStart + i + 1, lineY + 1, this.applyAlpha(this.colors.borderAccent, alphaInt));
      }

      int textX = lineStart + shortLineLength + 6;
      int textY = lineY - 9 / 2 + 1;
      graphics.drawString(this.font, label, textX, textY, this.applyAlpha(this.colors.subtitleColor, alphaInt), false);
      int textWidth = this.font.width(label);
      int lineAfterTextStart = textX + textWidth + 6;
      int remainingWidth = x + width - lineAfterTextStart - 15;

      for (int i = 0; i < remainingWidth; i++) {
         float progress = (float)i / (float)remainingWidth;
         int alpha = (int)((float)alphaInt * (1.0F - progress * 0.6F));
         graphics.fill(lineAfterTextStart + i, lineY, lineAfterTextStart + i + 1, lineY + 1, this.applyAlpha(this.colors.borderAccent, alpha));
      }

      int endX = lineAfterTextStart + remainingWidth + 3;
      this.renderDiamond(graphics, endX, lineY, 2, this.applyAlpha(this.colors.borderAccent, alphaInt / 2));
      int dashX = endX + 5;
      graphics.fill(dashX, lineY, dashX + 3, lineY + 1, this.applyAlpha(this.colors.borderAccent, alphaInt / 3));
   }

   private void renderDiamond(GuiGraphics graphics, int centerX, int centerY, int size, int color) {
      for (int row = 0; row <= size; row++) {
         graphics.fill(centerX - row, centerY - size + row, centerX + row + 1, centerY - size + row + 1, color);
      }

      for (int row = 1; row <= size; row++) {
         int width = size - row;
         graphics.fill(centerX - width, centerY + row, centerX + width + 1, centerY + row + 1, color);
      }
   }

   private void renderItemGlowAndCorners(GuiGraphics graphics, int itemX, int itemY, int itemSize, float pulse, int alphaInt) {
      int glowRadius = 20;
      int glowAlpha = (int)((float)alphaInt * pulse * 0.12F);

      for (int r = glowRadius; r > 0; r -= 2) {
         float radiusAlpha = (float)(glowRadius - r) / (float)glowRadius;
         int circleAlpha = (int)((float)glowAlpha * radiusAlpha);
         int circleColor = circleAlpha << 24 | this.colors.borderHighlight & 16777215;
         int centerOffset = itemSize / 2;
         graphics.fill(itemX + centerOffset - r, itemY + centerOffset - r, itemX + centerOffset + r, itemY + centerOffset + r, circleColor);
      }

      this.renderItemCorners(graphics, itemX, itemY, itemSize, pulse, alphaInt);
   }

   private void renderItemCorners(GuiGraphics graphics, int itemX, int itemY, int itemSize, float pulse, int alphaInt) {
      int cornerSize = 3;
      int cornerOffset = 2;
      int cornerAlpha = (int)((float)alphaInt * pulse * 0.5F);
      int cornerColor = this.applyAlpha(this.colors.borderHighlight, cornerAlpha);
      graphics.fill(itemX - cornerOffset, itemY - cornerOffset, itemX - cornerOffset + cornerSize, itemY - cornerOffset + 1, cornerColor);
      graphics.fill(itemX - cornerOffset, itemY - cornerOffset, itemX - cornerOffset + 1, itemY - cornerOffset + cornerSize, cornerColor);
      graphics.fill(
         itemX + itemSize + cornerOffset - cornerSize, itemY - cornerOffset, itemX + itemSize + cornerOffset, itemY - cornerOffset + 1, cornerColor
      );
      graphics.fill(
         itemX + itemSize + cornerOffset - 1, itemY - cornerOffset, itemX + itemSize + cornerOffset, itemY - cornerOffset + cornerSize, cornerColor
      );
      graphics.fill(
         itemX - cornerOffset, itemY + itemSize + cornerOffset - 1, itemX - cornerOffset + cornerSize, itemY + itemSize + cornerOffset, cornerColor
      );
      graphics.fill(
         itemX - cornerOffset, itemY + itemSize + cornerOffset - cornerSize, itemX - cornerOffset + 1, itemY + itemSize + cornerOffset, cornerColor
      );
      graphics.fill(
         itemX + itemSize + cornerOffset - cornerSize,
         itemY + itemSize + cornerOffset - 1,
         itemX + itemSize + cornerOffset,
         itemY + itemSize + cornerOffset,
         cornerColor
      );
      graphics.fill(
         itemX + itemSize + cornerOffset - 1,
         itemY + itemSize + cornerOffset - cornerSize,
         itemX + itemSize + cornerOffset,
         itemY + itemSize + cornerOffset,
         cornerColor
      );
   }

   private void renderRarityGlow(GuiGraphics graphics, int itemX, int itemY, int itemSize, float pulse, BossScreenData.RewardRarity rarity, int alphaInt) {
      int glowRadius = 20;
      int glowColor = rarity.getGlowColor();
      int glowAlpha = (int)((float)alphaInt * pulse * 0.15F);

      for (int r = glowRadius; r > 0; r -= 2) {
         float radiusAlpha = (float)(glowRadius - r) / (float)glowRadius;
         int circleAlpha = (int)((float)glowAlpha * radiusAlpha);
         int finalColor = circleAlpha << 24 | glowColor & 16777215;
         int centerOffset = itemSize / 2;
         graphics.fill(itemX + centerOffset - r, itemY + centerOffset - r, itemX + centerOffset + r, itemY + centerOffset + r, finalColor);
      }
   }

   private void renderRarityCorners(GuiGraphics graphics, int itemX, int itemY, int itemSize, float pulse, BossScreenData.RewardRarity rarity, int alphaInt) {
      int frameColor = rarity.getFrameColor();
      int cornerSize = 3;
      int cornerOffset = 2;
      int cornerAlpha = (int)((float)alphaInt * pulse * 0.5F);
      int finalColor = this.applyAlpha(frameColor, cornerAlpha);
      graphics.fill(itemX - cornerOffset, itemY - cornerOffset, itemX - cornerOffset + cornerSize, itemY - cornerOffset + 1, finalColor);
      graphics.fill(itemX - cornerOffset, itemY - cornerOffset, itemX - cornerOffset + 1, itemY - cornerOffset + cornerSize, finalColor);
      graphics.fill(
         itemX + itemSize + cornerOffset - cornerSize, itemY - cornerOffset, itemX + itemSize + cornerOffset, itemY - cornerOffset + 1, finalColor
      );
      graphics.fill(
         itemX + itemSize + cornerOffset - 1, itemY - cornerOffset, itemX + itemSize + cornerOffset, itemY - cornerOffset + cornerSize, finalColor
      );
      graphics.fill(
         itemX - cornerOffset, itemY + itemSize + cornerOffset - 1, itemX - cornerOffset + cornerSize, itemY + itemSize + cornerOffset, finalColor
      );
      graphics.fill(
         itemX - cornerOffset, itemY + itemSize + cornerOffset - cornerSize, itemX - cornerOffset + 1, itemY + itemSize + cornerOffset, finalColor
      );
      graphics.fill(
         itemX + itemSize + cornerOffset - cornerSize,
         itemY + itemSize + cornerOffset - 1,
         itemX + itemSize + cornerOffset,
         itemY + itemSize + cornerOffset,
         finalColor
      );
      graphics.fill(
         itemX + itemSize + cornerOffset - 1,
         itemY + itemSize + cornerOffset - cornerSize,
         itemX + itemSize + cornerOffset,
         itemY + itemSize + cornerOffset,
         finalColor
      );
   }

   private void renderScreenBackground(GuiGraphics graphics, int x, int y, int width, int height) {
      this.renderPanelSurface(graphics, x, y, width, height, 255);
   }

   private void renderFadedDetailsBackground(GuiGraphics graphics, int x, int y, int width, int height, float alpha) {
      int alphaInt = (int)(alpha * 255.0F);
      this.renderPanelSurface(graphics, x, y, width, height, alphaInt);
      this.renderShadedBorders(graphics, x, y, width, height, alphaInt);
   }

   private void renderPanelSurface(GuiGraphics graphics, int x, int y, int width, int height, int alphaInt) {
      if (width > 0 && height > 0) {
         ScreenBackdrop backdrop = this.bossData.getBackdrop();
         if (backdrop == null) {
            this.renderDefaultPanelSurface(graphics, x, y, width, height, alphaInt);
         } else {
            this.renderBackdropPanelSurface(graphics, x, y, width, height, alphaInt, backdrop);
         }
      }
   }

   private void renderDefaultPanelSurface(GuiGraphics graphics, int x, int y, int width, int height, int alphaInt) {
      graphics.fill(x, y, x + width, y + height, this.applyAlpha(this.colors.bgDark, alphaInt));
      this.fillGradient(graphics, x, y, x + width, y + height / 2, this.applyAlpha(this.colors.bgBase, alphaInt), this.applyAlpha(this.colors.bgDark, alphaInt));
      this.fillGradient(
         graphics,
         x,
         y + height / 2,
         x + width,
         y + height,
         this.applyAlpha(this.colors.borderAccent, 0),
         this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.16F))
      );
      this.renderEdgeVignette(graphics, x, y, width, height, alphaInt);
   }

   private void renderBackdropPanelSurface(GuiGraphics graphics, int x, int y, int width, int height, int alphaInt, ScreenBackdrop backdrop) {
      graphics.fill(x, y, x + width, y + height, this.applyAlpha(this.colors.bgDark, alphaInt));
      backdrop.render(graphics, x, y, width, height, (float)alphaInt / 255.0F);
      if (!backdrop.replacesSurfaceWash()) {
         this.fillGradient(
            graphics, x, y, x + width, y + height / 2, this.applyAlpha(this.colors.bgBase, alphaInt), this.applyAlpha(this.colors.bgDark, alphaInt)
         );
      }

      this.fillGradient(
         graphics,
         x,
         y + height / 2,
         x + width,
         y + height,
         this.applyAlpha(this.colors.borderAccent, 0),
         this.applyAlpha(this.colors.borderAccent, (int)((float)alphaInt * 0.16F))
      );
      this.renderReadabilityScrim(graphics, x, y, width, height, alphaInt, backdrop.scrimStrength());
      if (backdrop.keepEdgeVignette()) {
         this.renderEdgeVignette(graphics, x, y, width, height, alphaInt);
      }
   }

   private void renderEdgeVignette(GuiGraphics graphics, int x, int y, int width, int height, int alphaInt) {
      int vignette = Math.min(170, width / 5);
      if (vignette > 0) {
         int edgeAlpha = (int)((float)alphaInt * 0.3F);
         this.fillGradientHorizontal(graphics, x, y, x + vignette, y + height, this.applyAlpha(-16777216, edgeAlpha), this.applyAlpha(-16777216, 0));
         this.fillGradientHorizontal(
            graphics, x + width - vignette, y, x + width, y + height, this.applyAlpha(-16777216, 0), this.applyAlpha(-16777216, edgeAlpha)
         );
      }
   }

   private void renderReadabilityScrim(GuiGraphics graphics, int x, int y, int width, int height, int alphaInt, float strength) {
      int scrimAlpha = (int)((float)alphaInt * (strength <= 0.0F ? 0.45F : strength));
      if (scrimAlpha > 0 && !(strength <= 0.0F)) {
         int fadeStart = x + Math.min(width, Math.max(0, 260));
         int fadeEnd = Math.min(x + width, fadeStart + 110);
         if (fadeEnd > fadeStart) {
            this.fillGradientHorizontal(graphics, fadeStart, y, fadeEnd, y + height, this.applyAlpha(-16777216, 0), this.applyAlpha(-16777216, scrimAlpha));
         }

         if (x + width > fadeEnd) {
            graphics.fill(fadeEnd, y, x + width, y + height, this.applyAlpha(-16777216, scrimAlpha));
         }
      }
   }

   private void renderElegantBorders(GuiGraphics graphics, int x, int y, int width, int height, float animProgress) {
      this.renderShadedBorders(graphics, x, y, width, height, 255);
   }

   private void renderShadedBorders(GuiGraphics graphics, int x, int y, int width, int height, int alphaInt) {
      int falloffAlpha = (int)((float)alphaInt * 0.32F);
      graphics.fill(x, y, x + width, y + 1, this.applyAlpha(this.colors.borderHighlight, alphaInt));
      this.fillGradient(
         graphics, x, y + 1, x + width, y + 1 + 4, this.applyAlpha(this.colors.borderHighlight, falloffAlpha), this.applyAlpha(this.colors.borderHighlight, 0)
      );
      graphics.fill(x, y + height - 1, x + width, y + height, this.applyAlpha(this.colors.borderAccent, alphaInt));
      this.fillGradient(
         graphics,
         x,
         y + height - 1 - 4,
         x + width,
         y + height - 1,
         this.applyAlpha(this.colors.borderAccent, 0),
         this.applyAlpha(this.colors.borderAccent, falloffAlpha)
      );
   }

   private void renderBossImage(GuiGraphics graphics, int x, int y, int displayWidth, int displayHeight, float alpha) {
      if (this.bossData.getBossImageLocation() != null) {
         graphics.pose().pushPose();
         float scaleX = (float)displayWidth / (float)this.bossData.getBossImageWidth();
         float scaleY = (float)displayHeight / (float)this.bossData.getBossImageHeight();
         graphics.pose().translate((float)x, (float)y, 0.0F);
         graphics.pose().scale(scaleX, scaleY, 1.0F);
         RenderSystem.enableBlend();
         RenderSystem.setShaderTexture(0, this.bossData.getBossImageLocation());
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
         graphics.blit(
            this.bossData.getBossImageLocation(),
            0,
            0,
            0.0F,
            0.0F,
            this.bossData.getBossImageWidth(),
            this.bossData.getBossImageHeight(),
            this.bossData.getBossImageWidth(),
            this.bossData.getBossImageHeight()
         );
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.disableBlend();
         graphics.pose().popPose();
      }
   }

   private void renderScrollbar(GuiGraphics graphics, int x, int y, int height) {
      if (!(this.maxScroll <= 0.0F)) {
         int scrollbarWidth = 3;
         graphics.fill(x, y, x + scrollbarWidth, y + height, 1073741824);
         float visibleRatio = (float)this.viewportHeight / (float)this.contentHeight;
         int thumbHeight = Math.max(15, (int)((float)height * visibleRatio));
         float scrollRatio = this.scrollOffset / this.maxScroll;
         int thumbY = y + (int)((float)(height - thumbHeight) * scrollRatio);
         int thumbBaseColor = this.colors.borderAccent;
         int thumbHighlightColor = this.colors.borderHighlight;
         this.fillGradient(graphics, x, thumbY, x + scrollbarWidth, thumbY + thumbHeight, thumbHighlightColor, thumbBaseColor);
         graphics.fill(x, thumbY, x + 1, thumbY + thumbHeight, thumbHighlightColor);
      }
   }

   private void renderLoreScrollbar(GuiGraphics graphics, int x, int y, int height, int alphaInt) {
      if (!(this.loreMaxScroll <= 0.0F)) {
         int scrollbarWidth = 4;
         graphics.fill(x, y, x + scrollbarWidth, y + height, this.applyAlpha(1610612736, alphaInt));
         float visibleRatio = (float)this.loreViewportHeight / (float)this.loreContentHeight;
         int thumbHeight = Math.max(10, (int)((float)height * visibleRatio));
         float scrollRatio = this.loreScrollOffset / this.loreMaxScroll;
         int thumbY = y + (int)((float)(height - thumbHeight) * scrollRatio);
         this.fillGradient(
            graphics,
            x,
            thumbY,
            x + scrollbarWidth,
            thumbY + thumbHeight,
            this.applyAlpha(this.colors.borderHighlight, alphaInt),
            this.applyAlpha(this.colors.borderAccent, alphaInt)
         );
      }
   }

   private void renderDifficultyBonusScrollbar(GuiGraphics graphics, int x, int y, int height, int alphaInt) {
      if (!(this.difficultyBonusMaxScroll <= 0.0F)) {
         int scrollbarWidth = 4;
         graphics.fill(x, y, x + scrollbarWidth, y + height, this.applyAlpha(1610612736, alphaInt));
         int contentHeight = (int)((float)height / ((float)height + this.difficultyBonusMaxScroll) * ((float)height + this.difficultyBonusMaxScroll));
         float visibleRatio = (float)height / (float)contentHeight;
         int thumbHeight = Math.max(20, (int)((float)height * visibleRatio));
         float scrollRatio = this.difficultyBonusScrollOffset / this.difficultyBonusMaxScroll;
         int thumbY = y + (int)((float)(height - thumbHeight) * scrollRatio);
         this.fillGradient(
            graphics,
            x,
            thumbY,
            x + scrollbarWidth,
            thumbY + thumbHeight,
            this.applyAlpha(this.colors.borderHighlight, alphaInt),
            this.applyAlpha(this.colors.borderAccent, alphaInt)
         );
      }
   }

   private void renderCustomButton(GuiGraphics graphics, BossInfoScreen.ButtonArea button, int mouseX, int mouseY, int accentColor, float alpha) {
      boolean hovered = button.isHovered(mouseX, mouseY) && this.openAnimProgress >= 1.0F;
      float pulse = (Mth.sin(this.animationTime * 3.0F) + 1.0F) / 2.0F;
      int alphaInt = (int)(alpha * 255.0F);
      if (hovered) {
         int topGlow = (int)((72.0F + pulse * 46.0F) * alpha);
         int bottomGlow = (int)((28.0F + pulse * 22.0F) * alpha);
         this.fillGradient(
            graphics,
            button.x,
            button.y,
            button.x + button.width,
            button.y + button.height,
            topGlow << 24 | accentColor & 16777215,
            bottomGlow << 24 | accentColor & 16777215
         );
      } else {
         this.fillGradient(
            graphics,
            button.x,
            button.y,
            button.x + button.width,
            button.y + button.height,
            this.applyAlpha(this.colors.bgBase, alphaInt),
            this.applyAlpha(this.colors.bgDark, alphaInt)
         );
      }

      this.renderBoxBorder(
         graphics, button.x, button.y, button.width, button.height, this.applyAlpha(hovered ? accentColor : this.colors.borderAccent, alphaInt)
      );
      Component text = button.label.equals("×") ? Component.literal(button.label) : Component.translatable(button.label);
      int textX = button.x + (button.width - this.font.width(text)) / 2;
      int textY = button.y + (button.height - 8) / 2;
      graphics.drawString(this.font, text, textX, textY, this.applyAlpha(hovered ? -1 : this.colors.textColor, alphaInt), false);
   }

   private void updateMainPageButtons(int screenX, int screenY, int currentWidth) {
      int buttonY = screenY + 260 - 18 - 23;
      this.startBattleButton.x = screenX + currentWidth - 18 - this.startBattleButton.width;
      this.startBattleButton.y = buttonY;
      this.detailsButton.x = this.startBattleButton.x - this.detailsButton.width - 10;
      this.detailsButton.y = buttonY;
      this.closeButton.x = screenX + currentWidth - 18 - 20;
      this.closeButton.y = screenY + 18;
   }

   private void updateDetailsPageButtons(int screenX, int screenY, int screenWidth) {
      int buttonY = screenY + 260 - 18 - 23;
      this.backButton.x = 18;
      this.backButton.y = buttonY;
      if (this.bossData.hasPersonalSuggestions()) {
         this.personalSuggestionsButton.x = screenWidth - 18 - this.personalSuggestionsButton.width;
         this.personalSuggestionsButton.y = buttonY;
      }

      this.closeButton.x = screenWidth - 18 - 20;
      this.closeButton.y = screenY + 18;
   }

   private void updateRewardsPanelButtons(int screenX, int screenY, int fullWidth) {
      int buttonY = screenY + 260 - 18 - 26;
      this.rewardsBackButton.x = screenX + 18;
      this.rewardsBackButton.y = buttonY;
      this.closeButton.x = screenX + fullWidth - 18 - 20;
      this.closeButton.y = screenY + 18;
   }

   private void renderBoxBorder(GuiGraphics graphics, int x, int y, int width, int height, int color) {
      graphics.fill(x - 1, y - 1, x + width + 1, y, color);
      graphics.fill(x - 1, y + height, x + width + 1, y + height + 1, color);
      graphics.fill(x - 1, y, x, y + height, color);
      graphics.fill(x + width, y, x + width + 1, y + height, color);
   }

   private float easeOutCubic(float t) {
      return 1.0F - (float)Math.pow((double)(1.0F - t), 3.0);
   }

   private int applyAlpha(int color, int alpha) {
      return alpha << 24 | color & 16777215;
   }

   private List<String> wrapText(String text, Font font, int maxWidth) {
      List<String> lines = new ArrayList<>();
      String[] words = text.split(" ");
      StringBuilder currentLine = new StringBuilder();

      for (String word : words) {
         String testLine = currentLine.isEmpty() ? word : currentLine + " " + word;
         if (font.width(testLine) <= maxWidth) {
            if (!currentLine.isEmpty()) {
               currentLine.append(" ");
            }

            currentLine.append(word);
         } else if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
            currentLine = new StringBuilder(word);
         } else {
            lines.add(word);
         }
      }

      if (!currentLine.isEmpty()) {
         lines.add(currentLine.toString());
      }

      return lines;
   }

   protected void fillGradient(GuiGraphics graphics, int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
      if (x2 > x1 && y2 > y1) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         Tesselator tesselator = Tesselator.getInstance();
         Matrix4f matrix = graphics.pose().last().pose();
         BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         buffer.addVertex(matrix, (float)x2, (float)y1, 0.0F).setColor(colorFrom);
         buffer.addVertex(matrix, (float)x1, (float)y1, 0.0F).setColor(colorFrom);
         buffer.addVertex(matrix, (float)x1, (float)y2, 0.0F).setColor(colorTo);
         buffer.addVertex(matrix, (float)x2, (float)y2, 0.0F).setColor(colorTo);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.disableBlend();
      }
   }

   protected void fillGradientHorizontal(GuiGraphics graphics, int x1, int y1, int x2, int y2, int colorLeft, int colorRight) {
      if (x2 > x1 && y2 > y1) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         Tesselator tesselator = Tesselator.getInstance();
         Matrix4f matrix = graphics.pose().last().pose();
         BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         buffer.addVertex(matrix, (float)x2, (float)y1, 0.0F).setColor(colorRight);
         buffer.addVertex(matrix, (float)x1, (float)y1, 0.0F).setColor(colorLeft);
         buffer.addVertex(matrix, (float)x1, (float)y2, 0.0F).setColor(colorLeft);
         buffer.addVertex(matrix, (float)x2, (float)y2, 0.0F).setColor(colorRight);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.disableBlend();
      }
   }

   private void renderSectionLabel(GuiGraphics graphics, Component label, int x, int y, int alphaInt) {
      graphics.drawString(this.font, label, x, y, this.applyAlpha(this.colors.borderHighlight, alphaInt), false);
      int ruleY = y + 9;
      this.fillGradientHorizontal(
         graphics,
         x,
         ruleY,
         x + this.font.width(label),
         ruleY + 1,
         this.applyAlpha(this.colors.borderHighlight, (int)((float)alphaInt * 0.75F)),
         this.applyAlpha(this.colors.borderHighlight, 0)
      );
   }

   private void enableScissor(int x, int y, int width, int height) {
      double scale = this.minecraft.getWindow().getGuiScale();
      int scissorX = (int)((double)x * scale);
      int scissorY = (int)((double)this.minecraft.getWindow().getHeight() - (double)(y + height) * scale);
      int scissorWidth = (int)((double)width * scale);
      int scissorHeight = (int)((double)height * scale);
      RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);
   }

   private void disableScissor() {
      RenderSystem.disableScissor();
   }

   private void drawCenteredString(GuiGraphics graphics, Component text, int y, int color) {
      int textWidth = this.font.width(text);
      int x = (this.width - textWidth) / 2;
      graphics.drawString(this.font, text, x, y, color, false);
   }

   private void drawCenteredScaledText(GuiGraphics graphics, Component text, float scale, int y, int color, boolean animated) {
      graphics.pose().pushPose();
      graphics.pose().scale(scale, scale, 1.0F);
      int scaledWidth = this.font.width(text);
      int x = (int)(((float)this.width - (float)scaledWidth * scale) / 2.0F / scale);
      if (animated) {
         this.renderAnimatedGlowText(graphics, this.font, text, x, (int)((float)y / scale), color, 0.6F);
      } else {
         graphics.drawString(this.font, text, x, (int)((float)y / scale), color, false);
      }

      graphics.pose().popPose();
   }

   private void renderQuantityText(GuiGraphics graphics, String text, int itemX, int itemY, int itemSize, int alphaInt) {
      int textWidth = this.font.width(text);
      int x = itemX + itemSize - textWidth - 2;
      int y = itemY + itemSize - 9 + 2;
      graphics.drawString(this.font, text, x + 1, y + 1, this.applyAlpha(-16777216, alphaInt), false);
      graphics.drawString(this.font, text, x, y, this.applyAlpha(-1, alphaInt), false);
   }

   private boolean isMouseOverLoreArea(double mouseX, double mouseY) {
      int screenY = (this.height - 260) / 2;
      int currentWidth = (int)((float)this.width * this.easeOutCubic(this.openAnimProgress));
      int screenX = (this.width - currentWidth) / 2;
      int contentX = screenX + 18 + 280 + 90;
      int loreStartY = screenY + 18 + 10;
      loreStartY += (int)(9.0F * 1.8F) + 6;
      loreStartY += 9 + 8;
      loreStartY += 14;
      loreStartY += 9 + 4;
      int contentWidth = currentWidth - 280 - 90 - 36 - 20;
      int graceArea = 10;
      return mouseX >= (double)(contentX - graceArea)
         && mouseX <= (double)(contentX + contentWidth + graceArea)
         && mouseY >= (double)(loreStartY - graceArea)
         && mouseY <= (double)(loreStartY + this.loreViewportHeight + graceArea);
   }

   private void playClickSound() {
      if (this.minecraft != null && this.minecraft.player != null) {
         this.minecraft.player.playNotifySound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.MASTER, 0.3F, 1.0F);
      }
   }

   private static class ButtonArea {
      int x;
      int y;
      int width;
      int height;
      String label;

      ButtonArea(int x, int y, int width, int height, String label) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
         this.label = label;
      }

      boolean isHovered(int mouseX, int mouseY) {
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
      }
   }

   private static class ItemClickArea {
      int x;
      int y;
      int width;
      int height;
      ItemStack item;

      ItemClickArea(int x, int y, int width, int height, ItemStack item) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
         this.item = item;
      }

      boolean isHovered(int mouseX, int mouseY) {
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
      }
   }

   private static class SpoilerClickArea {
      int x;
      int y;
      int width;
      int height;

      SpoilerClickArea(int x, int y, int width, int height) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
      }

      boolean isHovered(int mouseX, int mouseY) {
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
      }
   }

   private static boolean FORCE_GUI_SCALE_2() {
      return (Boolean)ClientConfig.letBossScreenAutoAdjustUIScale.get();
   }
}
