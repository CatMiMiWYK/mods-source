package com.gametechbc.traveloptics.entity.item.titanlord_scepter.base;

import com.gametechbc.traveloptics.item.staff.TitanlordScepterItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TitanlordScepterModel extends GeoModel<TitanlordScepterItem> {
   public ResourceLocation getAnimationResource(TitanlordScepterItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/titanlords_scepter.animation.json");
   }

   public ResourceLocation getModelResource(TitanlordScepterItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/titanlords_scepter.geo.json");
   }

   public ResourceLocation getTextureResource(TitanlordScepterItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/titanlords_scepter.png");
   }
}
