package io.github.createdelight.tetrainsight.client;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.tetra.gui.GuiTextures;

public final class WorkbenchMaterialInfoButtonVisual extends GuiElement {
   private final GuiTexture backdrop;
   private final GuiStringOutline label;
   private final BooleanSupplier focused;
   private final BooleanSupplier available;

   public WorkbenchMaterialInfoButtonVisual(BooleanSupplier focused, BooleanSupplier available) {
      super(0, 0, 46, 15);
      this.focused = focused;
      this.available = available;
      this.backdrop = new GuiTexture(0, 0, 46, 15, 176, 16, GuiTextures.workbench);
      this.backdrop.setAttachment(GuiAttachment.middleCenter);
      this.addChild(this.backdrop);
      this.label = new GuiStringOutline(0, 1, "");
      this.label.setAttachment(GuiAttachment.middleCenter);
      this.addChild(this.label);
   }

   public void setText(String text) {
      this.label.setString(Minecraft.getInstance().font.plainSubstrByWidth(text, 38));
   }

   public void draw(GuiGraphics graphics, int x, int y, int width, int height, int mouseX, int mouseY, float partialTicks) {
      int color;
      if (!this.available.getAsBoolean()) {
         color = 8355711;
      } else if (this.focused.getAsBoolean()) {
         color = 16777164;
      } else {
         color = 16777215;
      }

      this.backdrop.setColor(color);
      this.label.setColor(color);
      super.draw(graphics, x, y, width, height, mouseX, mouseY, partialTicks);
   }
}
