package io.github.createdelight.tetrainsight.client;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.mutil.gui.GuiStringSmall;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.tetra.gui.GuiTextures;

public final class HoloVariantGroupFoldButtonGui extends GuiClickable {
   private static final int NORMAL_COLOR = 16777215;
   private static final int HOVER_COLOR = 16777164;
   private final boolean collapseLink;
   private final GuiTexture backdrop;
   private final GuiString slotLabel;
   private final GuiStringOutline linkLabel;
   private int hiddenCount;

   private HoloVariantGroupFoldButtonGui(GuiElement reservedSlot, Runnable onClick) {
      super(0, 0, Math.max(1, reservedSlot.getWidth()), Math.max(1, reservedSlot.getHeight()), onClick);
      this.collapseLink = false;
      HoloVariantGroupFoldButtonGui.SlotVisual visual = HoloVariantGroupFoldButtonGui.SlotVisual.from(reservedSlot);
      this.backdrop = new GuiTexture(
         visual.offsetX(), visual.offsetY(), visual.width(), visual.height(), visual.textureX(), visual.textureY(), GuiTextures.workbench
      );
      this.slotLabel = (GuiString)(visual.width() <= 11 ? new GuiStringSmall(0, 0, "+0") : new HoloVariantGroupFoldButtonGui.GuiStringScaledOutline(0, 0, "+0"));
      this.linkLabel = null;
      this.addChild(this.backdrop);
      this.addChild(this.slotLabel);
      this.updateStyling();
   }

   private HoloVariantGroupFoldButtonGui(Runnable onClick) {
      super(0, 0, 1, 7, onClick);
      this.collapseLink = true;
      this.backdrop = null;
      this.slotLabel = null;
      this.linkLabel = new GuiStringOutline(0, 0, I18n.get("tetra_insight.holo.material_group.collapse_short", new Object[0]));
      this.addChild(this.linkLabel);
      this.setWidth(this.linkLabel.getWidth());
      this.updateStyling();
   }

   public static HoloVariantGroupFoldButtonGui expandSlot(GuiElement reservedSlot, Runnable onClick) {
      return new HoloVariantGroupFoldButtonGui(reservedSlot, onClick);
   }

   public static HoloVariantGroupFoldButtonGui collapseLink(Runnable onClick) {
      return new HoloVariantGroupFoldButtonGui(onClick);
   }

   public void placeExpandSlot(int x, int y, int hiddenCount) {
      this.hiddenCount = Math.max(0, hiddenCount);
      this.setX(x);
      this.setY(y);
      this.slotLabel.setString("+" + this.hiddenCount);
      this.slotLabel.setX((this.getWidth() - this.slotLabel.getWidth()) / 2);
      this.slotLabel.setY((this.getHeight() - this.slotLabel.getHeight()) / 2);
      this.setVisible(true);
      this.updateStyling();
   }

   public void placeCollapseLink(int x, int y) {
      this.setX(x);
      this.setY(y);
      this.setVisible(true);
      this.updateStyling();
   }

   protected void onFocus() {
      super.onFocus();
      this.updateStyling();
   }

   protected void onBlur() {
      super.onBlur();
      this.updateStyling();
   }

   public List<Component> getTooltipLines() {
      if (!this.hasFocus()) {
         return null;
      } else {
         Component tooltip = this.collapseLink
            ? Component.translatable("tetra_insight.holo.material_group.collapse")
            : Component.translatable("tetra_insight.holo.material_group.more", new Object[]{this.hiddenCount});
         return List.of(tooltip.copy().withStyle(ChatFormatting.GRAY));
      }
   }

   private void updateStyling() {
      if (this.collapseLink) {
         this.linkLabel.setColor(this.hasFocus() ? 16777164 : 16777215);
      } else {
         this.backdrop.setColor(this.hasFocus() ? 16777164 : 16777215);
         this.slotLabel.setColor(this.hasFocus() ? 16777215 : 16777164);
      }
   }

   private static final class GuiStringScaledOutline extends GuiStringOutline {
      private static final float SCALE = 0.75F;

      private GuiStringScaledOutline(int x, int y, String value) {
         super(scaleUp(x), scaleUp(y), value);
      }

      public void setX(int x) {
         super.setX(scaleUp(x));
      }

      public void setY(int y) {
         super.setY(scaleUp(y));
      }

      public int getX() {
         return Math.round((float)super.getX() * 0.75F);
      }

      public int getY() {
         return Math.round((float)super.getY() * 0.75F);
      }

      public int getWidth() {
         return (int)Math.ceil((double)((float)super.getWidth() * 0.75F));
      }

      public int getHeight() {
         return (int)Math.ceil((double)((float)super.getHeight() * 0.75F));
      }

      public void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY, int guiLeft, int guiTop, float partialTicks) {
         graphics.pose().pushPose();

         try {
            graphics.pose().scale(0.75F, 0.75F, 1.0F);
            super.draw(graphics, scaleUp(x), scaleUp(y), scaleUp(mouseX), scaleUp(mouseY), scaleUp(guiLeft), scaleUp(guiTop), partialTicks);
         } finally {
            graphics.pose().popPose();
         }
      }

      private static int scaleUp(int value) {
         return Math.round((float)value / 0.75F);
      }
   }

   private static record SlotVisual(int offsetX, int offsetY, int width, int height, int textureX, int textureY) {
      private static HoloVariantGroupFoldButtonGui.SlotVisual from(GuiElement reservedSlot) {
         if (reservedSlot.getWidth() <= 11 && reservedSlot.getHeight() <= 11) {
            return new HoloVariantGroupFoldButtonGui.SlotVisual(0, 0, 11, 11, 68, 0);
         } else {
            return reservedSlot.getClass().getSimpleName().contains("VariantMajor")
               ? new HoloVariantGroupFoldButtonGui.SlotVisual(1, 0, 15, 15, 52, 0)
               : new HoloVariantGroupFoldButtonGui.SlotVisual(0, 0, 16, 16, 52, 16);
         }
      }
   }
}
