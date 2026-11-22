package com.gametechbc.traveloptics.entity.item.thorns_of_oblivion.base;

import com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion.ThornsOfOblivionItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ThornsOfOblivionModel extends GeoModel<ThornsOfOblivionItem> {
   public ResourceLocation getAnimationResource(ThornsOfOblivionItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/thorns_of_oblivion.animation.json");
   }

   public ResourceLocation getModelResource(ThornsOfOblivionItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/thorns_of_oblivion.geo.json");
   }

   public ResourceLocation getTextureResource(ThornsOfOblivionItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/thorns_of_oblivion.png");
   }
}
