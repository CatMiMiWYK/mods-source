package com.gametechbc.traveloptics.overlay.armor_overlay;

import com.gametechbc.traveloptics.api.utils.TOArmorUtils;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.data_manager.StormlineManager;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.armor.RiptideSovereignArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RiptideSovereignOverlay {
   private static final ResourceLocation RIPTIDE_SOVEREIGN_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/gui/armor/riptide_sovereign_bar.png"
   );
   private static long lastProgressTime = 0L;
   private static boolean shouldRenderBar = true;
   private static double lastRecordedProgress = -1.0;
   private static int lastRecordedRank = -1;
   private static final int BASE_WIDTH = 132;
   private static final int BASE_HEIGHT = 17;
   private static final float BAR_SCALE = 1.0F;
   private static final int BAR_X_OFFSET = 0;
   private static final int BAR_Y_OFFSET = 95;
   private static final float BAR_ROTATION = 0.0F;
   private static final int RANK_TEXT_Y_OFFSET = -12;
   private static final int RANK_TEXT_X_OFFSET = 0;
   private static final int RANK_TEXT_COLOR = 9678591;
   private static final int BASE_BAR_U = 53;
   private static final int BASE_BAR_V = 21;
   private static final int FILL_BAR_U = 53;
   private static final int FILL_BAR_V = 50;
   private static final int XP_BAR_WIDTH = 182;
   private static final int XP_BAR_HEIGHT = 5;
   private static final int XP_BAR_U = 29;
   private static final int XP_BAR_V = 89;
   private static final int XP_FILL_U = 29;
   private static final int XP_FILL_V = 99;
   private static final int XP_BAR_X_OFFSET = 0;
   private static final int XP_BAR_Y_OFFSET = 9;

   public static void render(GuiGraphics guiGraphics, Player player, int screenWidth, int screenHeight) {
      if (player != null) {
         ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
         if (TOArmorUtils.isWearingFullSet(player, RiptideSovereignArmorItem.class)) {
            int[] progress = StormlineManager.getRankProgress(chestplate);
            int currentProgress = progress[0];
            int requiredForNext = progress[1];
            int rank = StormlineManager.getCurrentRank(chestplate);
            String rankName = StormlineManager.getRankName(chestplate);
            double fillProgress = requiredForNext > 0 ? (double)currentProgress / (double)requiredForNext : 0.0;
            if (rank == 5) {
               fillProgress = 1.0;
            }

            boolean progressChanged = fillProgress != lastRecordedProgress;
            boolean rankChanged = rank != lastRecordedRank;
            if (progressChanged || rankChanged) {
               lastProgressTime = 0L;
               shouldRenderBar = true;
            } else if (lastProgressTime == 0L) {
               lastProgressTime = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - lastProgressTime >= 5000L) {
               shouldRenderBar = false;
            }

            lastRecordedProgress = fillProgress;
            lastRecordedRank = rank;
            if (shouldRenderBar) {
               if (USE_XP_BAR()) {
                  int x = screenWidth / 2 - 91 + 0;
                  int y = screenHeight - 32 + 3 - 8 + 9;
                  PoseStack poseStack = guiGraphics.pose();
                  poseStack.pushPose();
                  guiGraphics.blit(RIPTIDE_SOVEREIGN_TEXTURE, x, y, 29.0F, 89.0F, 182, 5, 241, 115);
                  int fillWidth = (int)(182.0 * fillProgress);
                  if (fillWidth > 0) {
                     guiGraphics.blit(RIPTIDE_SOVEREIGN_TEXTURE, x, y, 29.0F, 99.0F, fillWidth, 5, 241, 115);
                  }

                  poseStack.popPose();
                  renderRankText(guiGraphics, rankName, x + 91, y - 10);
               } else {
                  int barWidth = 132;
                  int barHeight = 17;
                  int x = (screenWidth - barWidth) / 2 + 0;
                  int y = screenHeight - 95;
                  PoseStack poseStack = guiGraphics.pose();
                  poseStack.pushPose();
                  poseStack.translate((double)x + (double)barWidth / 2.0, (double)y + (double)barHeight / 2.0, 0.0);
                  poseStack.mulPose(Axis.ZP.rotationDegrees(0.0F));
                  poseStack.scale(1.0F, 1.0F, 1.0F);
                  poseStack.translate((float)(-barWidth) / 2.0F, (float)(-barHeight) / 2.0F, 0.0F);
                  guiGraphics.blit(RIPTIDE_SOVEREIGN_TEXTURE, 0, 0, 53.0F, 21.0F, 132, 17, 241, 115);
                  int fillWidth = (int)(132.0 * fillProgress);
                  if (fillWidth > 0) {
                     guiGraphics.blit(RIPTIDE_SOVEREIGN_TEXTURE, 0, 0, 53.0F, 50.0F, fillWidth, 17, 241, 115);
                  }

                  poseStack.popPose();
                  int textX = x + barWidth / 2 + 0;
                  int textY = y + -12;
                  renderRankText(guiGraphics, rankName, textX, textY);
               }
            }
         }
      }
   }

   private static void renderRankText(GuiGraphics guiGraphics, String rankName, int centerX, int y) {
      Font font = Minecraft.getInstance().font;
      Component rankText = Component.literal(rankName);
      int textWidth = font.width(rankText);
      int x = centerX - textWidth / 2;
      guiGraphics.drawString(font, rankText, x, y, 9678591, true);
   }

   public static boolean shouldCancelXpBar(Player player) {
      if (player == null) {
         return false;
      } else {
         ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
         return !chestplate.isEmpty() && chestplate.getItem() == TravelopticsItems.RIPTIDE_SOVEREIGN_ARMOR_FINCLOAK.get()
            ? USE_XP_BAR() && shouldRenderBar
            : false;
      }
   }

   private static boolean USE_XP_BAR() {
      return (Boolean)ClientConfig.armorReplaceXPBars.get();
   }
}
