package io.github.createdelight.tetrainsight.client;

import net.minecraft.client.resources.language.I18n;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiStringOutline;

public final class HoloImprovementBackButtonGui extends GuiClickable {
   private final GuiStringOutline label = new GuiStringOutline(0, 0, I18n.get("tetra_insight.holo.improvement.back", new Object[0]));

   public HoloImprovementBackButtonGui(Runnable onClick) {
      super(0, -16, 0, 10, onClick);
      this.addChild(this.label);
      this.setWidth(this.label.getWidth());
      this.setVisible(false);
   }

   protected void onFocus() {
      super.onFocus();
      this.label.setColor(16777164);
   }

   protected void onBlur() {
      super.onBlur();
      this.label.setColor(16777215);
   }
}
