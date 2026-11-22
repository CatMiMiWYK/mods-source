package com.gametechbc.traveloptics.api.render.tooltip;

import com.gametechbc.traveloptics.api.tooltip.TalentCurioTooltip;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;

public class ClientTalentCurioTooltip implements ClientTooltipComponent {
   private static final ResourceLocation FRAME_LOCATION = ResourceLocation.fromNamespaceAndPath(
      "irons_spellbooks", "textures/gui/eldritch_research_screen/spell_frame.png"
   );
   private static final int FRAME_SIZE = 32;
   private static final int ICON_SIZE = 16;
   private static final int ICON_INSET = 8;
   private static final int FRAME_STEP = 28;
   private final List<ResourceLocation> icons;

   public ClientTalentCurioTooltip(TalentCurioTooltip tooltip) {
      this.icons = tooltip.icons();
   }

   public int getHeight() {
      return 36;
   }

   public int getWidth(Font font) {
      return (this.icons.size() - 1) * 28 + 32;
   }

   public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
      for (int i = 0; i < this.icons.size(); i++) {
         int frameX = x + i * 28;
         int frameY = y + 2;
         graphics.blit(this.icons.get(i), frameX + 8, frameY + 8, 0.0F, 0.0F, 16, 16, 16, 16);
         graphics.blit(FRAME_LOCATION, frameX, frameY, 0.0F, 0.0F, 32, 32, 64, 32);
      }
   }
}
