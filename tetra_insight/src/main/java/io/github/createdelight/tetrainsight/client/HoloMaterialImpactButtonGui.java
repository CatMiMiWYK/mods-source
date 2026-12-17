package io.github.createdelight.tetrainsight.client;

import java.util.List;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.tetra.gui.GuiTextures;

public final class HoloMaterialImpactButtonGui extends GuiClickable {
   private final GuiTexture icon;
   private final GuiStringOutline label;
   private boolean enabled = true;
   private boolean active;

   public HoloMaterialImpactButtonGui(Runnable onClick) {
      super(0, 0, 0, 9, onClick);
      this.icon = new GuiTexture(0, 0, 9, 9, 224, 0, GuiTextures.workbench);
      this.addChild(this.icon);
      this.label = new GuiStringOutline(12, 0, I18n.get("tetra_insight.holo.material_impact.button", new Object[0]));
      this.addChild(this.label);
      this.setWidth(12 + this.label.getWidth());
      this.updateStyling();
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
      this.updateStyling();
   }

   public void setActive(boolean active) {
      this.active = active;
      this.updateStyling();
   }

   public boolean onMouseClick(int mouseX, int mouseY, int button) {
      return this.enabled && super.onMouseClick(mouseX, mouseY, button);
   }

   protected void onFocus() {
      this.updateStyling();
   }

   protected void onBlur() {
      this.updateStyling();
   }

   public List<Component> getTooltipLines() {
      return !this.enabled && this.hasFocus() ? List.of(Component.translatable("tetra_insight.holo.material_impact.unavailable")) : null;
   }

   private void updateStyling() {
      int color;
      if (!this.enabled) {
         color = 4210752;
      } else if (this.hasFocus()) {
         color = 16777164;
      } else if (this.active) {
         color = 16777215;
      } else {
         color = 8355711;
      }

      this.icon.setColor(color);
      this.label.setColor(color);
   }
}
