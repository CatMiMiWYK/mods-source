package com.gametechbc.traveloptics.entity.item.thorns_of_oblivion.evo_two;

import com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion.ThornsOfOblivionLevelTwoItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ThornsOfOblivionLevelTwoModel extends GeoModel<ThornsOfOblivionLevelTwoItem> {
   public ResourceLocation getAnimationResource(ThornsOfOblivionLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/thorns_of_oblivion.animation.json");
   }

   public ResourceLocation getModelResource(ThornsOfOblivionLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/thorns_of_oblivion.geo.json");
   }

   public ResourceLocation getTextureResource(ThornsOfOblivionLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/thorns_of_oblivion.png");
   }
}
