package com.gametechbc.traveloptics.entity.item.flames_of_eldritch.base;

import com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch.FlamesOfEldritchItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FlamesOfEldritchModel extends GeoModel<FlamesOfEldritchItem> {
   public ResourceLocation getAnimationResource(FlamesOfEldritchItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/flames_of_eldritch.animation.json");
   }

   public ResourceLocation getModelResource(FlamesOfEldritchItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/flames_of_eldritch.geo.json");
   }

   public ResourceLocation getTextureResource(FlamesOfEldritchItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/flames_of_eldritch.png");
   }
}
