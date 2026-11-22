package com.gametechbc.traveloptics.item.items;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class NeodymiumInfusedMechanizedCatalystItem extends Item {
   public NeodymiumInfusedMechanizedCatalystItem() {
      super(new Properties().stacksTo(8).rarity(TravelopticsItems.RARITY_MAGNETIC).fireResistant());
   }
}
