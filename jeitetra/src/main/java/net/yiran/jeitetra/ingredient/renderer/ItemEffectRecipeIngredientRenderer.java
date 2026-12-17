package net.yiran.jeitetra.ingredient.renderer;

import java.util.List;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.effect.ItemEffectLangManager;
import net.yiran.jeitetra.util.I18nWrapper;
import se.mickelus.tetra.effect.ItemEffect;

public class ItemEffectRecipeIngredientRenderer implements IIngredientRenderer<ItemEffect> {
   public static final ItemEffectRecipeIngredientRenderer INSTANCE = new ItemEffectRecipeIngredientRenderer();

   public int getHeight() {
      return 12;
   }

   public int getWidth() {
      return 55;
   }

   public void render(GuiGraphics guiGraphics, ItemEffect itemEffect) {
      Font font = Minecraft.getInstance().font;
      String effect = itemEffect.getKey();
      int color = effect.hashCode() & 16777215 | -872415232;
      String langKey;
      if (I18nWrapper.exists(langKey = ItemEffectLangManager.instance.getNameKey(itemEffect))) {
         effect = I18nWrapper.get(langKey);
      }

      guiGraphics.pose().pushPose();
      guiGraphics.pose().translate(-0.1 + (double)((55.0F - font.getSplitter().stringWidth(effect)) / 2.0F), 2.0, 0.0);
      guiGraphics.drawString(font, effect, 0, 0, color, false);
      guiGraphics.pose().translate(-0.4, -0.4, 0.0);
      guiGraphics.drawString(font, effect, 0, 0, -1, false);
      guiGraphics.pose().popPose();
   }

   public List<Component> getTooltip(ItemEffect itemEffect, TooltipFlag tooltipFlag) {
      String effect = itemEffect.getKey();
      return List.of(Component.translatable(ItemEffectLangManager.instance.getName(itemEffect)), Component.literal(effect));
   }
}
