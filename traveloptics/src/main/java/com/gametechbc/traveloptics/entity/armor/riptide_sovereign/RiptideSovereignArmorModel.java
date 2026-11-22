package com.gametechbc.traveloptics.entity.armor.riptide_sovereign;

import com.gametechbc.traveloptics.item.armor.RiptideSovereignArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RiptideSovereignArmorModel extends GeoModel<RiptideSovereignArmorItem> {
   public ResourceLocation getAnimationResource(RiptideSovereignArmorItem object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/riptide_sovereign.animation.json");
   }

   public ResourceLocation getModelResource(RiptideSovereignArmorItem object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/riptide_sovereign.geo.json");
   }

   public ResourceLocation getTextureResource(RiptideSovereignArmorItem object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/armor/riptide_sovereign.png");
   }
}
