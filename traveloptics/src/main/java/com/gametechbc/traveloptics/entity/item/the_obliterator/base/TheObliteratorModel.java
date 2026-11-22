package com.gametechbc.traveloptics.entity.item.the_obliterator.base;

import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TheObliteratorModel extends GeoModel<TheObliteratorItem> {
   public ResourceLocation getAnimationResource(TheObliteratorItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/the_obliterator.animation.json");
   }

   public ResourceLocation getModelResource(TheObliteratorItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/the_obliterator.geo.json");
   }

   public ResourceLocation getTextureResource(TheObliteratorItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/the_obliterator.png");
   }
}
