package com.gametechbc.traveloptics.entity.item.galenic_polarizer;

import com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer.GalenicPolarizerItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GalenicPolarizerModel extends GeoModel<GalenicPolarizerItem> {
   public ResourceLocation getAnimationResource(GalenicPolarizerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/galenic_polarizer.animation.json");
   }

   public ResourceLocation getModelResource(GalenicPolarizerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/galenic_polarizer.geo.json");
   }

   public ResourceLocation getTextureResource(GalenicPolarizerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/galenic_polarizer/galenic_polarizer.png");
   }
}
