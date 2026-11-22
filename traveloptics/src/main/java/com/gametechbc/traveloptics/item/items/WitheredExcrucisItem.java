package com.gametechbc.traveloptics.item.items;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class WitheredExcrucisItem extends Item {
   public WitheredExcrucisItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(TravelopticsItems.RARITY_VOID));
   }
}
