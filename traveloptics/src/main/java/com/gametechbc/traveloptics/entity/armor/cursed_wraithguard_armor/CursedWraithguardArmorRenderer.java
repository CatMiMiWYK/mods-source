package com.gametechbc.traveloptics.entity.armor.cursed_wraithguard_armor;

import com.gametechbc.traveloptics.item.armor.CursedWraithguardArmorItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class CursedWraithguardArmorRenderer extends GeoArmorRenderer<CursedWraithguardArmorItem> {
   public CursedWraithguardArmorRenderer(CursedWraithguardArmorModel abyssalHideArmorModel) {
      super(new CursedWraithguardArmorModel());
      this.addRenderLayer(new CursedWraithguardArmorLayer(this));
      this.head = new GeoBone(null, "armorHead", false, 0.0, false, false);
      this.body = new GeoBone(null, "armorBody", false, 0.0, false, false);
      this.rightArm = new GeoBone(null, "armorRightArm", false, 0.0, false, false);
      this.leftArm = new GeoBone(null, "armorLeftArm", false, 0.0, false, false);
      this.rightLeg = new GeoBone(null, "armorRightLeg", false, 0.0, false, false);
      this.leftLeg = new GeoBone(null, "armorLeftLeg", false, 0.0, false, false);
      this.rightBoot = new GeoBone(null, "armorRightBoot", false, 0.0, false, false);
      this.leftBoot = new GeoBone(null, "armorLeftBoot", false, 0.0, false, false);
   }

   public RenderType getRenderType(CursedWraithguardArmorItem animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
