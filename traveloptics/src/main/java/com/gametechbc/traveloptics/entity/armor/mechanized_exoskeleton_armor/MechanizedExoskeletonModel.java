package com.gametechbc.traveloptics.entity.armor.mechanized_exoskeleton_armor;

import com.gametechbc.traveloptics.item.armor.MechanizedExoskeletonArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MechanizedExoskeletonModel extends GeoModel<MechanizedExoskeletonArmorItem> {
   public ResourceLocation getAnimationResource(MechanizedExoskeletonArmorItem object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/mechanized_exoskeleton.animation.json");
   }

   public ResourceLocation getModelResource(MechanizedExoskeletonArmorItem object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/mechanized_exoskeleton.geo.json");
   }

   public ResourceLocation getTextureResource(MechanizedExoskeletonArmorItem object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/armor/mechanized_exoskeleton.png");
   }
}
