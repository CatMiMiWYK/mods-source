package com.gametechbc.traveloptics.entity.item.trident_of_the_eternal_maelstrom;

import com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom.TridentOfTheEternalMaelstromItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class EternalMaelstromTridentItemModel extends GeoModel<TridentOfTheEternalMaelstromItem> {
   public ResourceLocation getAnimationResource(TridentOfTheEternalMaelstromItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/titanlords_scepter.animation.json");
   }

   public ResourceLocation getModelResource(TridentOfTheEternalMaelstromItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/trident_of_the_eternal_maelstrom.geo.json");
   }

   public ResourceLocation getTextureResource(TridentOfTheEternalMaelstromItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/trident_of_the_eternal_maelstrom_item.png");
   }
}
