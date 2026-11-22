package com.gametechbc.traveloptics.item.items;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class FlameTemperedHandguardItem extends Item {
   public FlameTemperedHandguardItem() {
      super(new Properties().stacksTo(64).rarity(TravelopticsItems.RARITY_IGNIS));
   }
}
