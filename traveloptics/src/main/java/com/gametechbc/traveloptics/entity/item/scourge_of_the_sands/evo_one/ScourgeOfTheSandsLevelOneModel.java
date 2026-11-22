package com.gametechbc.traveloptics.entity.item.scourge_of_the_sands.evo_one;

import com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelOneItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ScourgeOfTheSandsLevelOneModel extends GeoModel<ScourgeOfTheSandsLevelOneItem> {
   public ResourceLocation getAnimationResource(ScourgeOfTheSandsLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/scourge_of_the_sands.animation.json");
   }

   public ResourceLocation getModelResource(ScourgeOfTheSandsLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/scourge_of_the_sands.geo.json");
   }

   public ResourceLocation getTextureResource(ScourgeOfTheSandsLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/scourge_of_the_sands.png");
   }
}
