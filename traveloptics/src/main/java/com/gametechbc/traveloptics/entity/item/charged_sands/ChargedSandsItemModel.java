package com.gametechbc.traveloptics.entity.item.charged_sands;

import com.gametechbc.traveloptics.item.bossweapon.charged_sands.ChargedSandsItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ChargedSandsItemModel extends GeoModel<ChargedSandsItem> {
   public ResourceLocation getAnimationResource(ChargedSandsItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/charged_sands.animation.json");
   }

   public ResourceLocation getModelResource(ChargedSandsItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/charged_sands.geo.json");
   }

   public ResourceLocation getTextureResource(ChargedSandsItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/charged_sands/charged_sands.png");
   }
}
