package com.gametechbc.traveloptics.entity.item.the_obliterator.evo_two;

import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorLevelTwoItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TheObliteratorLevelTwoModel extends GeoModel<TheObliteratorLevelTwoItem> {
   public ResourceLocation getAnimationResource(TheObliteratorLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/the_obliterator.animation.json");
   }

   public ResourceLocation getModelResource(TheObliteratorLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/the_obliterator.geo.json");
   }

   public ResourceLocation getTextureResource(TheObliteratorLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/the_obliterator.png");
   }
}
