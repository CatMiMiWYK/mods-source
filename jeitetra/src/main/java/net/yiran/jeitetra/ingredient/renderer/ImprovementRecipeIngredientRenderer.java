package net.yiran.jeitetra.ingredient.renderer;

import java.util.List;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.util.I18nWrapper;
import net.yiran.jeitetra.util.helper.ImprovementDataHelper;
import se.mickelus.tetra.module.data.ImprovementData;

public class ImprovementRecipeIngredientRenderer implements IIngredientRenderer<ImprovementData> {
   public static ImprovementRecipeIngredientRenderer INSTANCE = new ImprovementRecipeIngredientRenderer();

   public int getHeight() {
      return 12;
   }

   public int getWidth() {
      return 55;
   }

   public void render(GuiGraphics guiGraphics, ImprovementData improvementData) {
      Font font = Minecraft.getInstance().font;
      int color = improvementData.key.hashCode() & 16777215 | -872415232;
      String drawString = I18nWrapper.get(ImprovementDataHelper.getImprovementName(improvementData));
      guiGraphics.pose().pushPose();
      guiGraphics.pose().translate(-0.1 + (double)((55.0F - font.getSplitter().stringWidth(drawString)) / 2.0F), 2.0, 0.0);
      guiGraphics.drawString(font, drawString, 0, 0, color, false);
      guiGraphics.pose().translate(-0.4, -0.4, 0.0);
      guiGraphics.drawString(font, drawString, 0, 0, -1, false);
      guiGraphics.pose().popPose();
   }

   public List<Component> getTooltip(ImprovementData improvementData, TooltipFlag tooltipFlag) {
      return List.of(Component.literal(ImprovementDataHelper.getImprovementName(improvementData)), Component.literal(improvementData.key));
   }
}
