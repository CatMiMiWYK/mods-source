package net.yiran.jeitetra.ingredient;

import java.util.List;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.material.MaterialDataHelper;
import net.yiran.jeitetra.util.I18nWrapper;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.module.data.MaterialData;

public class MaterialDataIngredient implements BasicIngredient<MaterialData> {
   public static MaterialDataIngredient INSTANCE = new MaterialDataIngredient();

   public String getDisplayName(MaterialData materialData) {
      return MaterialDataHelper.INSTANCE.getMaterialName(materialData);
   }

   public String getUniqueId(MaterialData materialData, UidContext uidContext) {
      return materialData.key;
   }

   public ResourceLocation getResourceLocation(MaterialData materialData) {
      return ResourceLocation.fromNamespaceAndPath("tetra", "material");
   }

   public MaterialData copyIngredient(MaterialData materialData) {
      return materialData;
   }

   public String getErrorInfo(@Nullable MaterialData materialData) {
      return materialData == null ? "materialData is null" : "materialData error with " + materialData.key;
   }

   public void render(GuiGraphics guiGraphics, MaterialData materialData) {
      Font font = Minecraft.getInstance().font;
      int color = materialData.key.hashCode() & 16777215 | -872415232;
      String drawString = I18nWrapper.get(MaterialDataHelper.INSTANCE.getMaterialKey(materialData));
      drawString = drawString.replaceAll("(§)(.)", "");
      char cha = drawString.charAt(0);
      if (Character.isLowerCase(cha)) {
         cha = Character.toUpperCase(cha);
      }

      String z = String.valueOf(cha);
      guiGraphics.pose().pushPose();
      guiGraphics.pose().translate(0.5, 0.5, 0.0);
      guiGraphics.pose().translate(-0.1 - (double)(font.getSplitter().stringWidth(z) / 2.0F), -0.1, 0.0);
      guiGraphics.drawString(font, z, 8, 4, color, false);
      guiGraphics.pose().translate(-0.4, -0.4, 0.0);
      guiGraphics.drawString(font, z, 8, 4, -1, false);
      guiGraphics.pose().popPose();
   }

   public List<Component> getTooltip(MaterialData materialData, TooltipFlag tooltipFlag) {
      return List.of(
         Component.translatable(MaterialDataHelper.INSTANCE.getMaterialKey(materialData)),
         Component.translatable(MaterialDataHelper.INSTANCE.getMaterialCategoryKey(materialData))
      );
   }

   public Class<? extends MaterialData> getIngredientClass() {
      return MaterialData.class;
   }
}
