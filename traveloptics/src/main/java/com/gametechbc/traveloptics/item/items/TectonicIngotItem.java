package com.gametechbc.traveloptics.item.items;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class TectonicIngotItem extends Item {
   public TectonicIngotItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(TravelopticsItems.RARITY_TECTONIC));
   }
}
