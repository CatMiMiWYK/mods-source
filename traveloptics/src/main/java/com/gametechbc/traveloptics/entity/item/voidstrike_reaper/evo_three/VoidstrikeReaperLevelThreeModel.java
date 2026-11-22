package com.gametechbc.traveloptics.entity.item.voidstrike_reaper.evo_three;

import com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper.VoidstrikeReaperLevelThreeItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class VoidstrikeReaperLevelThreeModel extends GeoModel<VoidstrikeReaperLevelThreeItem> {
   public ResourceLocation getAnimationResource(VoidstrikeReaperLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/voidstrike_reaper.animation.json");
   }

   public ResourceLocation getModelResource(VoidstrikeReaperLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/voidstrike_reaper.geo.json");
   }

   public ResourceLocation getTextureResource(VoidstrikeReaperLevelThreeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/voidstrike_reaper.png");
   }
}
