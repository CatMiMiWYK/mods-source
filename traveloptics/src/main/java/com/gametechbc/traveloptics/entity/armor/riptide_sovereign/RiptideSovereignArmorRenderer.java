package com.gametechbc.traveloptics.entity.armor.riptide_sovereign;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.gametechbc.traveloptics.item.armor.RiptideSovereignArmorItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class RiptideSovereignArmorRenderer extends GeoArmorRenderer<RiptideSovereignArmorItem> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/armor/riptide_sovereign_layer.png");

   public RiptideSovereignArmorRenderer(RiptideSovereignArmorModel riptideSovereignArmorModel) {
      super(new RiptideSovereignArmorModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER), 1.0F, 0.9F, 0.9F, 0.9F));
      this.head = new GeoBone(null, "armorHead", false, 0.0, false, false);
      this.body = new GeoBone(null, "armorBody", false, 0.0, false, false);
      this.rightArm = new GeoBone(null, "armorRightArm", false, 0.0, false, false);
      this.leftArm = new GeoBone(null, "armorLeftArm", false, 0.0, false, false);
      this.rightLeg = new GeoBone(null, "armorRightLeg", false, 0.0, false, false);
      this.leftLeg = new GeoBone(null, "armorLeftLeg", false, 0.0, false, false);
      this.rightBoot = new GeoBone(null, "armorRightBoot", false, 0.0, false, false);
      this.leftBoot = new GeoBone(null, "armorLeftBoot", false, 0.0, false, false);
   }

   public RenderType getRenderType(RiptideSovereignArmorItem animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
