package com.gametechbc.traveloptics.entity.item.lament_of_the_moon;

import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.model.GeoModel;

public class LamentOfTheMoonModel extends GeoModel<LamentOfTheMoonItem> {
   private static final ResourceLocation TEXTURE_NATURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/lament_of_the_moon/lament_of_the_moon_nature.png"
   );
   private static final ResourceLocation TEXTURE_FIRE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/lament_of_the_moon/lament_of_the_moon_fire.png"
   );
   private static final ResourceLocation TEXTURE_AQUA = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/lament_of_the_moon/lament_of_the_moon_aqua.png"
   );

   public ResourceLocation getAnimationResource(LamentOfTheMoonItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/lament_of_the_moon.animation.json");
   }

   public ResourceLocation getModelResource(LamentOfTheMoonItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/lament_of_the_moon.geo.json");
   }

   public ResourceLocation getTextureResource(LamentOfTheMoonItem animatable) {
      return TEXTURE_NATURE;
   }

   public static ResourceLocation getTextureForStack(ItemStack stack) {
      return switch (WeaponFormManager.getManifestation(stack)) {
         case 1 -> TEXTURE_FIRE;
         case 2 -> TEXTURE_AQUA;
         default -> TEXTURE_NATURE;
      };
   }
}
