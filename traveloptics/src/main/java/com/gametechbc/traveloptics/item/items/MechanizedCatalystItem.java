package com.gametechbc.traveloptics.item.items;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class MechanizedCatalystItem extends Item {
   public MechanizedCatalystItem() {
      super(new Properties().stacksTo(8).rarity(TravelopticsItems.RARITY_MECHANIZED).fireResistant());
   }
}
