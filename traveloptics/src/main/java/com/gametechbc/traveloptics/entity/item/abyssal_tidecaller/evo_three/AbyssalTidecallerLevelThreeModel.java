package com.gametechbc.traveloptics.entity.item.abyssal_tidecaller.evo_three;

import com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller.AbyssalTidecallerLevelThreeItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AbyssalTidecallerLevelThreeModel extends GeoModel<AbyssalTidecallerLevelThreeItem> {
   public ResourceLocation getAnimationResource(AbyssalTidecallerLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/abyssal_tidecaller.animation.json");
   }

   public ResourceLocation getModelResource(AbyssalTidecallerLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/abyssal_tidecaller.geo.json");
   }

   public ResourceLocation getTextureResource(AbyssalTidecallerLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/abyssal_tidecaller.png");
   }
}
