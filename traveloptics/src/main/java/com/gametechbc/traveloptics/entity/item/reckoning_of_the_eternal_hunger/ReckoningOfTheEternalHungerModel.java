package com.gametechbc.traveloptics.entity.item.reckoning_of_the_eternal_hunger;

import com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ReckoningOfTheEternalHungerModel extends GeoModel<ReckoningOfTheEternalHungerItem> {
   public ResourceLocation getAnimationResource(ReckoningOfTheEternalHungerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/reckoning_of_the_eternal_hunger.animation.json");
   }

   public ResourceLocation getModelResource(ReckoningOfTheEternalHungerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/reckoning_of_the_eternal_hunger.geo.json");
   }

   public ResourceLocation getTextureResource(ReckoningOfTheEternalHungerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/reckoning_of_the_eternal_hunger/reckoning_of_the_eternal_hunger.png");
   }
}
