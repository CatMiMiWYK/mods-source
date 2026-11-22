package com.gametechbc.traveloptics.entity.item.staff_of_the_storm_empress;

import com.gametechbc.traveloptics.item.staff.StaffOfTheStormEmpressItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StaffOfTheStormEmpressModel extends GeoModel<StaffOfTheStormEmpressItem> {
   public ResourceLocation getAnimationResource(StaffOfTheStormEmpressItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/staff_of_the_storm_empress.animation.json");
   }

   public ResourceLocation getModelResource(StaffOfTheStormEmpressItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/staff_of_the_storm_empress.geo.json");
   }

   public ResourceLocation getTextureResource(StaffOfTheStormEmpressItem animatable) {
      return ResourceLocation.fromNamespaceAndPath(
         "traveloptics", "textures/models/item/staff_of_the_storm_empress/staff_of_the_storm_empress_without_snake.png"
      );
   }
}
