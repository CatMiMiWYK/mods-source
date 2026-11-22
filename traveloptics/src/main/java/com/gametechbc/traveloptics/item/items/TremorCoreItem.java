package com.gametechbc.traveloptics.item.items;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class TremorCoreItem extends Item {
   public TremorCoreItem() {
      super(new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_TOXIC));
   }
}
