package com.gametechbc.traveloptics.item.items;

import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class DarkGemOfTheLivingVoidItem extends Item {
   public DarkGemOfTheLivingVoidItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(ACItemRegistry.getRarityDemonic()));
   }
}
