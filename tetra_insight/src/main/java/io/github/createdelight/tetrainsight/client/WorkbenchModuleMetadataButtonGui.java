package io.github.createdelight.tetrainsight.client;

import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiStringOutline;

public final class WorkbenchModuleMetadataButtonGui extends GuiClickable {
   private static final int ICON_WIDTH = 11;
   private final GuiStringOutline label;
   private final IntConsumer iconColor;
   private List<Component> tooltip = List.of();
   private int baseColor = 8355711;
   private boolean active;

   public WorkbenchModuleMetadataButtonGui(int x, int y, int width, Runnable onClick, IntConsumer iconColor) {
      super(x, y, width, 10, onClick);
      this.iconColor = iconColor;
      this.label = new GuiStringOutline(11, 0, "");
      this.addChild(this.label);
      this.updateStyling();
   }

   public void update(String text, int color, List<Component> tooltip) {
      String clipped = Minecraft.getInstance().font.plainSubstrByWidth(text, Math.max(0, this.getWidth() - 11));
      this.label.setString(clipped);
      this.baseColor = color;
      this.tooltip = List.copyOf(tooltip);
      this.updateStyling();
   }

   public void setActive(boolean active) {
      this.active = active;
      this.updateStyling();
   }

   protected void onFocus() {
      this.updateStyling();
   }

   protected void onBlur() {
      this.updateStyling();
   }

   public List<Component> getTooltipLines() {
      return this.hasFocus() ? this.tooltip : null;
   }

   private void updateStyling() {
      int color = this.hasFocus() ? 16777164 : (this.active ? 16777215 : this.baseColor);
      this.label.setColor(color);
      this.iconColor.accept(color);
   }
}
