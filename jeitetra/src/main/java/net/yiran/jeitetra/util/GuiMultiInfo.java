package net.yiran.jeitetra.util;

import com.google.common.collect.Multimap;
import java.util.Map;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;

public class GuiMultiInfo extends GuiElement {
   public Number value;

   public GuiMultiInfo(int x, String key, Map<String, String> data) {
      super(x, 0, 0, 10);
      String name = I18nWrapper.get("tetra.holo.craft.materials.stat." + key);
      this.addChild(new GuiString(0, 0, name));
      data.forEach((k, v) -> this.addChild(new GuiString(5, 0, k + " : " + v)));
      if (data.isEmpty()) {
         this.remove();
      }

      this.setHeight(this.getChildButton());
   }

   public GuiMultiInfo(int x, String key, Multimap<String, String> data) {
      super(x, 0, 0, 10);
      String name = I18nWrapper.get("tetra.holo.craft.materials.stat." + key);
      this.addChild(new GuiString(0, 0, name));
      data.forEach((k, v) -> this.addChild(new GuiString(5, 0, k + " : " + v)));
      if (data.isEmpty()) {
         this.remove();
      }

      this.setHeight(this.getChildButton());
   }

   public int getChildButton() {
      if (this.getNumChildren() != 0) {
         GuiElement lastChild = this.getChild(this.getNumChildren() - 1);
         return lastChild.getHeight() + lastChild.getY();
      } else {
         return 0;
      }
   }

   public void addChild(GuiElement child) {
      if (!child.shouldRemove()) {
         child.setY(this.getChildButton());
         super.addChild(child);
      }
   }
}
