package com.gametechbc.traveloptics.entity.item.infernal_devastator;

import com.gametechbc.traveloptics.item.bossweapon.infernal_devastator.InfernalDevastatorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class InfernalDevastatorModel extends GeoModel<InfernalDevastatorItem> {
   public ResourceLocation getAnimationResource(InfernalDevastatorItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/infernal_devastator.animation.json");
   }

   public ResourceLocation getModelResource(InfernalDevastatorItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/infernal_devastator.geo.json");
   }

   public ResourceLocation getTextureResource(InfernalDevastatorItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/infernal_devastator.png");
   }
}
