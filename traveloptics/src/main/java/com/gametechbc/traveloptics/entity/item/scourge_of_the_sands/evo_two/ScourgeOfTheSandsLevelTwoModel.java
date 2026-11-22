package com.gametechbc.traveloptics.entity.item.scourge_of_the_sands.evo_two;

import com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelTwoItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ScourgeOfTheSandsLevelTwoModel extends GeoModel<ScourgeOfTheSandsLevelTwoItem> {
   public ResourceLocation getAnimationResource(ScourgeOfTheSandsLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/scourge_of_the_sands.animation.json");
   }

   public ResourceLocation getModelResource(ScourgeOfTheSandsLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/scourge_of_the_sands.geo.json");
   }

   public ResourceLocation getTextureResource(ScourgeOfTheSandsLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/scourge_of_the_sands.png");
   }
}
