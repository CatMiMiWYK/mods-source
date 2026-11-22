package com.gametechbc.traveloptics.entity.item.the_obliterator.evo_three;

import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorLevelThreeItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TheObliteratorLevelThreeModel extends GeoModel<TheObliteratorLevelThreeItem> {
   public ResourceLocation getAnimationResource(TheObliteratorLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/the_obliterator.animation.json");
   }

   public ResourceLocation getModelResource(TheObliteratorLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/the_obliterator.geo.json");
   }

   public ResourceLocation getTextureResource(TheObliteratorLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/the_obliterator.png");
   }
}
