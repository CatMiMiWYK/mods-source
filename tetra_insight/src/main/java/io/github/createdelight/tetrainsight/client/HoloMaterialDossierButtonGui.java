package io.github.createdelight.tetrainsight.client;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiStringOutline;

public final class HoloMaterialDossierButtonGui extends GuiClickable {
   private final GuiStringOutline label;
   private boolean active;
   private boolean enabled = true;

   public HoloMaterialDossierButtonGui(int x, int y, Runnable onClick) {
      super(x, y, 52, 11, onClick);
      this.label = new GuiStringOutline(1, 1, "");
      this.addChild(this.label);
      this.refreshColor();
   }

   public void update(int usageCount) {
      this.label.setString(Component.translatable("tetra_insight.material.dossier.button", new Object[]{usageCount}).getString());
      this.setWidth(Math.max(52, this.label.getWidth() + 2));
   }

   public void setActive(boolean active) {
      this.active = active;
      this.refreshColor();
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
      this.refreshColor();
   }

   public boolean onMouseClick(int mouseX, int mouseY, int button) {
      return this.enabled && super.onMouseClick(mouseX, mouseY, button);
   }

   public List<Component> getTooltipLines() {
      return !this.hasFocus()
         ? null
         : List.of(
            Component.translatable(this.enabled ? "tetra_insight.material.dossier.button.tooltip" : "tetra_insight.material.dossier.unavailable")
               .withStyle(this.enabled ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY)
         );
   }

   protected void onFocus() {
      this.refreshColor();
   }

   protected void onBlur() {
      this.refreshColor();
   }

   private void refreshColor() {
      this.label.setColor(!this.enabled ? 4210752 : (!this.active && !this.hasFocus() ? 11184810 : 16777215));
   }
}
