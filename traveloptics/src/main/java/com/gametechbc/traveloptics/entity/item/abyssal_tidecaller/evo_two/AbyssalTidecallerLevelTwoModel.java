package com.gametechbc.traveloptics.entity.item.abyssal_tidecaller.evo_two;

import com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller.AbyssalTidecallerLevelTwoItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AbyssalTidecallerLevelTwoModel extends GeoModel<AbyssalTidecallerLevelTwoItem> {
   public ResourceLocation getAnimationResource(AbyssalTidecallerLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/abyssal_tidecaller.animation.json");
   }

   public ResourceLocation getModelResource(AbyssalTidecallerLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/abyssal_tidecaller.geo.json");
   }

   public ResourceLocation getTextureResource(AbyssalTidecallerLevelTwoItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/abyssal_tidecaller.png");
   }
}
