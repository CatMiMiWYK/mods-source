package com.gametechbc.traveloptics.item.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class ResonantScrapItem extends Item {
   public ResonantScrapItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(Rarity.RARE));
   }
}
