package com.gametechbc.traveloptics.item.items;

import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class DarknessClothItem extends Item {
   public DarknessClothItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(ACItemRegistry.getRarityDemonic()));
   }
}
