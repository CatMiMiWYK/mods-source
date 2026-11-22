package com.gametechbc.traveloptics.entity.armor.forlorn_harbinger;

import com.gametechbc.traveloptics.item.armor.ForlornHarbingerArmorItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class ForlornHarbingerArmorRenderer extends GeoArmorRenderer<ForlornHarbingerArmorItem> {
   public ForlornHarbingerArmorRenderer(ForlornHarbingerArmorModel forlornHarbingerArmorModel) {
      super(new ForlornHarbingerArmorModel());
      this.addRenderLayer(new ForlornHarbingerArmorLayer(this));
      this.head = new GeoBone(null, "armorHead", false, 0.0, false, false);
      this.body = new GeoBone(null, "armorBody", false, 0.0, false, false);
      this.rightArm = new GeoBone(null, "armorRightArm", false, 0.0, false, false);
      this.leftArm = new GeoBone(null, "armorLeftArm", false, 0.0, false, false);
      this.rightLeg = new GeoBone(null, "armorRightLeg", false, 0.0, false, false);
      this.leftLeg = new GeoBone(null, "armorLeftLeg", false, 0.0, false, false);
      this.rightBoot = new GeoBone(null, "armorRightBoot", false, 0.0, false, false);
      this.leftBoot = new GeoBone(null, "armorLeftBoot", false, 0.0, false, false);
   }

   public RenderType getRenderType(ForlornHarbingerArmorItem animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
