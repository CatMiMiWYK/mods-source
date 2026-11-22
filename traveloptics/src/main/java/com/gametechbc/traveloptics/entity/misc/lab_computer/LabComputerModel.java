package com.gametechbc.traveloptics.entity.misc.lab_computer;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LabComputerModel extends GeoModel<LabComputerEntity> {
   public ResourceLocation getModelResource(LabComputerEntity object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/lab_computer.geo.json");
   }

   public ResourceLocation getTextureResource(LabComputerEntity object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/lab_computer/lab_computer.png");
   }

   public ResourceLocation getAnimationResource(LabComputerEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/lab_computer.animation.json");
   }
}
