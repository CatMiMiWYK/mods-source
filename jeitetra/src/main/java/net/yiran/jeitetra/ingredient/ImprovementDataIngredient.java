package net.yiran.jeitetra.ingredient;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.util.helper.ImprovementDataHelper;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.module.data.GlyphData;
import se.mickelus.tetra.module.data.ImprovementData;

public class ImprovementDataIngredient implements BasicIngredient<ImprovementData> {
   public static ImprovementDataIngredient INSTANCE = new ImprovementDataIngredient();

   public String getDisplayName(ImprovementData improvementData) {
      return ImprovementDataHelper.getImprovementName(improvementData);
   }

   public String getUniqueId(ImprovementData improvementData, UidContext uidContext) {
      return improvementData.key + improvementData.level;
   }

   public ResourceLocation getResourceLocation(ImprovementData improvementData) {
      return ResourceLocation.parse(improvementData.key);
   }

   public ImprovementData copyIngredient(ImprovementData improvementData) {
      return improvementData;
   }

   public String getErrorInfo(@Nullable ImprovementData improvementData) {
      return "";
   }

   public void render(GuiGraphics guiGraphics, ImprovementData improvementData) {
      GlyphData glyph = ImprovementDataHelper.getGlyphData(improvementData);
      if (glyph != null) {
         RenderSystem.enableBlend();
         guiGraphics.setColor(1.0F, 1.0F, 1.0F, 0.6F);
         guiGraphics.blit(glyph.textureLocation, 0, 0, glyph.textureX, glyph.textureY, 16, 16);
         guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.disableBlend();
      }

      PoseStack pose = guiGraphics.pose();
      pose.pushPose();
      pose.scale(0.7F, 0.7F, 1.0F);
      if (improvementData.level > 0) {
         guiGraphics.drawString(Minecraft.getInstance().font, String.valueOf(improvementData.level), 2, 2, -5592406);
      }

      String name = this.getDisplayName(improvementData);
      pose.scale(0.64285713F, 0.64285713F, 1.0F);
      pose.translate(0.0F, 22.0F, 256.0F);
      guiGraphics.drawString(
         Minecraft.getInstance().font,
         Minecraft.getInstance().font.getSplitter().plainHeadByWidth(name, 36, Style.EMPTY),
         0,
         0,
         -1,
         false
      );
      pose.popPose();
   }

   public List<Component> getTooltip(ImprovementData improvementData, TooltipFlag tooltipFlag) {
      return List.of(Component.literal(this.getDisplayName(improvementData)));
   }

   public Class<? extends ImprovementData> getIngredientClass() {
      return ImprovementData.class;
   }
}
