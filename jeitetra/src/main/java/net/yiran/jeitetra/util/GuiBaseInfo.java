package net.yiran.jeitetra.util;

import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;

public class GuiBaseInfo extends GuiElement {
   public GuiString guiString;
   public Number value;

   public GuiBaseInfo(int x, String key, Number value) {
      super(x, 0, 0, 10);
      String name = I18nWrapper.get("tetra.holo.craft.materials.stat." + key);
      this.addChild(this.guiString = new GuiString(0, 0, name + " : " + value));
      if (value.doubleValue() == 0.0) {
         this.remove();
      }
   }
}
