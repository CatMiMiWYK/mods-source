package com.gametechbc.traveloptics.entity.item.thorns_of_oblivion.evo_three;

import com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion.ThornsOfOblivionLevelThreeItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ThornsOfOblivionLevelThreeModel extends GeoModel<ThornsOfOblivionLevelThreeItem> {
   public ResourceLocation getAnimationResource(ThornsOfOblivionLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/thorns_of_oblivion.animation.json");
   }

   public ResourceLocation getModelResource(ThornsOfOblivionLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/thorns_of_oblivion.geo.json");
   }

   public ResourceLocation getTextureResource(ThornsOfOblivionLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/thorns_of_oblivion.png");
   }
}
