package com.gametechbc.traveloptics.entity.item.voidstrike_reaper.evo_one;

import com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper.VoidstrikeReaperLevelOneItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class VoidstrikeReaperLevelOneModel extends GeoModel<VoidstrikeReaperLevelOneItem> {
   public ResourceLocation getAnimationResource(VoidstrikeReaperLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/voidstrike_reaper.animation.json");
   }

   public ResourceLocation getModelResource(VoidstrikeReaperLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/voidstrike_reaper.geo.json");
   }

   public ResourceLocation getTextureResource(VoidstrikeReaperLevelOneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/voidstrike_reaper.png");
   }
}
