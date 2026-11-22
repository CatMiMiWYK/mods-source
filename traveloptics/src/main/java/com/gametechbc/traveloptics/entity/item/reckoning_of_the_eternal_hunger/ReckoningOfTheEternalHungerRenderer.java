package com.gametechbc.traveloptics.entity.item.reckoning_of_the_eternal_hunger;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoItemRenderer;

@OnlyIn(Dist.CLIENT)
public class ReckoningOfTheEternalHungerRenderer extends GeoItemRenderer<ReckoningOfTheEternalHungerItem> {
   private static final ResourceLocation LAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/reckoning_of_the_eternal_hunger/reckoning_of_the_eternal_hunger_layer.png"
   );
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected ReckoningOfTheEternalHungerItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public ReckoningOfTheEternalHungerRenderer() {
      super(new ReckoningOfTheEternalHungerModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER_TEXTURE), 1.0F, 0.8F, 0.8F, 0.8F));
   }

   public void renderByItem(
      ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay
   ) {
      this.transformType = displayContext;
      if (displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
         LivingEntity holder = Minecraft.getInstance().player;
         if (holder != null && holder.isUsingItem()) {
            poseStack.pushPose();
            poseStack.translate(0.0, 0.6, 0.0);
            poseStack.mulPose(Axis.XP.rotationDegrees(-55.0F));
            poseStack.translate(0.0, -1.35, 0.15);
            super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
            poseStack.popPose();
            return;
         }
      }

      super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
   }
}
