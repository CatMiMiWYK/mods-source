package com.gametechbc.traveloptics.overlay.armor_overlay;

import com.gametechbc.traveloptics.api.utils.TOArmorUtils;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.data_manager.CooldownManager;
import com.gametechbc.traveloptics.data_manager.PhantomRageManager;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.armor.CursedWraithguardArmorItem;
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
public class PhantomRageOverlay {
   private static final ResourceLocation PHANTOM_RAGE_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/armor/phantom_rage_bar.png");
   private static long lastRageTime = 0L;
   private static boolean shouldRenderRageBar = true;
   private static double lastRecordedRage = -1.0;
   private static final int BASE_WIDTH = 130;
   private static final int BASE_HEIGHT = 21;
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
         if (TOArmorUtils.isWearingFullSet(player, CursedWraithguardArmorItem.class)) {
            int maxFuel = 350;
            int currentFuel = PhantomRageManager.getPhantomRage(chestplate);
            int cooldownTicks = CooldownManager.getCooldown(chestplate);
            double cooldownProgress = (double)cooldownTicks / 500.0;
            double progress = Math.max(cooldownProgress, (double)currentFuel / (double)maxFuel);
            if (progress == lastRecordedRage) {
               if (lastRageTime == 0L) {
                  lastRageTime = System.currentTimeMillis();
               } else if (System.currentTimeMillis() - lastRageTime >= 3000L) {
                  shouldRenderRageBar = false;
               }
            } else {
               lastRageTime = 0L;
               shouldRenderRageBar = true;
            }

            lastRecordedRage = progress;
            if (shouldRenderRageBar) {
               if (USE_XP_BAR()) {
                  int x = screenWidth / 2 - 91 + 0;
                  int y = screenHeight - 32 + 3 - 8 + 9;
                  PoseStack poseStack = guiGraphics.pose();
                  poseStack.pushPose();
                  guiGraphics.blit(PHANTOM_RAGE_TEXTURE, x, y, 29.0F, 89.0F, 182, 5, 241, 115);
                  int fillWidth = (int)(182.0 * progress);
                  if (fillWidth > 0) {
                     guiGraphics.blit(PHANTOM_RAGE_TEXTURE, x, y, 29.0F, 99.0F, fillWidth, 5, 241, 115);
                  }

                  int cooldownFillWidth = (int)(182.0 * cooldownProgress);
                  if (cooldownFillWidth > 0) {
                     guiGraphics.blit(PHANTOM_RAGE_TEXTURE, x, y, 29.0F, 78.0F, cooldownFillWidth, 5, 241, 115);
                  }

                  poseStack.popPose();
               } else {
                  int barWidth = 130;
                  int barHeight = 21;
                  int xx = (screenWidth - barWidth) / 2 + BAR_X_OFFSET();
                  int yx = screenHeight - BAR_Y_OFFSET();
                  PoseStack poseStackx = guiGraphics.pose();
                  poseStackx.pushPose();
                  poseStackx.translate((double)xx + (double)barWidth / 2.0, (double)yx + (double)barHeight / 2.0, 0.0);
                  poseStackx.mulPose(Axis.ZP.rotationDegrees(0.0F));
                  poseStackx.scale(1.0F, 1.0F, 1.0F);
                  poseStackx.translate((float)(-barWidth) / 2.0F, (float)(-barHeight) / 2.0F, 0.0F);
                  guiGraphics.blit(PHANTOM_RAGE_TEXTURE, 0, 0, 55.0F, 28.0F, 130, 21, 241, 115);
                  int fillWidthx = (int)(130.0 * progress);
                  if (fillWidthx > 0) {
                     guiGraphics.blit(PHANTOM_RAGE_TEXTURE, 0, 0, 55.0F, 51.0F, fillWidthx, 21, 241, 115);
                  }

                  int cooldownFillWidth = (int)(130.0 * cooldownProgress);
                  if (cooldownFillWidth > 0) {
                     guiGraphics.blit(PHANTOM_RAGE_TEXTURE, 0, 0, 55.0F, 6.0F, cooldownFillWidth, 21, 241, 115);
                  }

                  poseStackx.popPose();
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
         return !chestplate.isEmpty() && chestplate.getItem() == TravelopticsItems.CURSED_WRAITHGUARD_ARMOR_CHESTPLATE.get()
            ? USE_XP_BAR() && shouldRenderRageBar
            : false;
      }
   }

   private static boolean USE_XP_BAR() {
      return (Boolean)ClientConfig.armorReplaceXPBars.get();
   }

   private static int BAR_X_OFFSET() {
      return (Integer)ClientConfig.cursedWraithguardXOffset.get();
   }

   private static int BAR_Y_OFFSET() {
      return 95 + (Integer)ClientConfig.cursedWraithguardYOffset.get();
   }
}
