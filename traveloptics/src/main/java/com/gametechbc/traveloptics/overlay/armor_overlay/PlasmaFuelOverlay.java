package com.gametechbc.traveloptics.overlay.armor_overlay;

import com.gametechbc.traveloptics.api.utils.TOArmorUtils;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.data_manager.PlasmaFuelManager;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.armor.MechanizedExoskeletonArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlasmaFuelOverlay {
   private static final ResourceLocation PLASMA_FUEL_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/armor/plasma_fuel_bar.png");
   private static long lastFuelTime = 0L;
   private static boolean shouldRenderFuelBar = true;
   private static final int BASE_WIDTH = 124;
   private static final int BASE_HEIGHT = 11;
   private static final float BAR_SCALE = 1.0F;
   private static final float BAR_ROTATION = 0.0F;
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
         if (TOArmorUtils.isWearingFullSet(player, MechanizedExoskeletonArmorItem.class)) {
            int currentFuel = PlasmaFuelManager.getPlasmaFuel(chestplate);
            int maxFuel = 300;
            double progress = maxFuel > 0 ? (double)currentFuel / (double)maxFuel : 0.0;
            if (progress >= 1.0) {
               if (lastFuelTime == 0L) {
                  lastFuelTime = System.currentTimeMillis();
               } else if (System.currentTimeMillis() - lastFuelTime >= 3000L) {
                  shouldRenderFuelBar = false;
               }
            } else {
               lastFuelTime = 0L;
               shouldRenderFuelBar = true;
            }

            if (shouldRenderFuelBar) {
               if (USE_XP_BAR()) {
                  int x = screenWidth / 2 - 91 + 0;
                  int y = screenHeight - 32 + 3 - 8 + 9;
                  PoseStack poseStack = guiGraphics.pose();
                  poseStack.pushPose();
                  guiGraphics.blit(PLASMA_FUEL_TEXTURE, x, y, 29.0F, 89.0F, 182, 5, 241, 115);
                  int fillWidth = (int)(182.0 * progress);
                  if (fillWidth > 0) {
                     guiGraphics.blit(PLASMA_FUEL_TEXTURE, x, y, 29.0F, 99.0F, fillWidth, 5, 241, 115);
                  }

                  poseStack.popPose();
               } else {
                  int barWidth = 124;
                  int barHeight = 11;
                  int x = (screenWidth - barWidth) / 2 + BAR_X_OFFSET();
                  int y = screenHeight - BAR_Y_OFFSET();
                  PoseStack poseStack = guiGraphics.pose();
                  poseStack.pushPose();
                  poseStack.translate((double)x + (double)barWidth / 2.0, (double)y + (double)barHeight / 2.0, 0.0);
                  poseStack.mulPose(Axis.ZP.rotationDegrees(0.0F));
                  poseStack.scale(1.0F, 1.0F, 1.0F);
                  poseStack.translate((float)(-barWidth) / 2.0F, (float)(-barHeight) / 2.0F, 0.0F);
                  guiGraphics.blit(PLASMA_FUEL_TEXTURE, 0, 0, 100.0F, 40.0F, 124, 11, 241, 115);
                  int fillWidth = (int)(124.0 * progress);
                  if (fillWidth > 0) {
                     guiGraphics.blit(PLASMA_FUEL_TEXTURE, 0, 0, 100.0F, 55.0F, fillWidth, 11, 241, 115);
                  }

                  poseStack.popPose();
               }
            }
         }
      }
   }

   public static boolean shouldCancelXpBar(Player player) {
      if (player == null) {
         return false;
      } else {
         ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
         return !chestplate.isEmpty() && chestplate.getItem() == TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_CHESTPLATE.get()
            ? USE_XP_BAR() && shouldRenderFuelBar
            : false;
      }
   }

   private static boolean USE_XP_BAR() {
      return (Boolean)ClientConfig.armorReplaceXPBars.get();
   }

   private static int BAR_X_OFFSET() {
      return (Integer)ClientConfig.plasmaFuelXOffset.get();
   }

   private static int BAR_Y_OFFSET() {
      return 90 + (Integer)ClientConfig.plasmaFuelYOffset.get();
   }
}
