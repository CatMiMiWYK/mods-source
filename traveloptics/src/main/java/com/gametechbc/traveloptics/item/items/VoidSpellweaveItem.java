package com.gametechbc.traveloptics.item.items;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class VoidSpellweaveItem extends Item {
   public VoidSpellweaveItem() {
      super(new Properties().stacksTo(64).rarity(TravelopticsItems.RARITY_VOID));
   }
}
