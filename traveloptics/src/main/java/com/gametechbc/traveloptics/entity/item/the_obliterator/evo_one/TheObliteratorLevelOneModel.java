package com.gametechbc.traveloptics.entity.item.the_obliterator.evo_one;

import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorLevelOneItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TheObliteratorLevelOneModel extends GeoModel<TheObliteratorLevelOneItem> {
   public ResourceLocation getAnimationResource(TheObliteratorLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/the_obliterator.animation.json");
   }

   public ResourceLocation getModelResource(TheObliteratorLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/the_obliterator.geo.json");
   }

   public ResourceLocation getTextureResource(TheObliteratorLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/the_obliterator.png");
   }
}
