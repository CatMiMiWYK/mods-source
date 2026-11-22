package com.gametechbc.traveloptics.entity.item.stellothorn;

import com.gametechbc.traveloptics.item.bossweapon.stellothorn.StellothornItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StellothornModel extends GeoModel<StellothornItem> {
   public ResourceLocation getAnimationResource(StellothornItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/abyssal_tidecaller.animation.json");
   }

   public ResourceLocation getModelResource(StellothornItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/stellothorn.geo.json");
   }

   public ResourceLocation getTextureResource(StellothornItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/stellothorn.png");
   }
}
