package com.gametechbc.traveloptics.entity.item.lament_of_the_moon;

import net.minecraft.util.FastColor;

import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

@OnlyIn(Dist.CLIENT)
public class LamentOfTheMoonRenderer extends GeoItemRenderer<LamentOfTheMoonItem> {
   private static final ResourceLocation LAYER_NATURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/lament_of_the_moon/lament_of_the_moon_nature_layer.png"
   );
   private static final ResourceLocation LAYER_FIRE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/lament_of_the_moon/lament_of_the_moon_fire_layer.png"
   );
   private static final ResourceLocation LAYER_AQUA = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/lament_of_the_moon/lament_of_the_moon_aqua_layer.png"
   );
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected LamentOfTheMoonItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public LamentOfTheMoonRenderer() {
      super(new LamentOfTheMoonModel());
      this.addRenderLayer(new LamentOfTheMoonRenderer.LamentOfTheMoonLayer(this));
   }

   public ResourceLocation getTextureLocation(LamentOfTheMoonItem animatable) {
      return LamentOfTheMoonModel.getTextureForStack(this.currentItemStack != null ? this.currentItemStack : ItemStack.EMPTY);
   }

   private static ResourceLocation getLayerForStack(ItemStack stack) {
      return switch (WeaponFormManager.getManifestation(stack)) {
         case 1 -> LAYER_FIRE;
         case 2 -> LAYER_AQUA;
         default -> LAYER_NATURE;
      };
   }

   public void renderByItem(
      ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay
   ) {
      this.transformType = displayContext;
      if (displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
         LivingEntity holder = Minecraft.getInstance().player;
         if (holder != null && holder.isUsingItem()) {
            poseStack.pushPose();
            poseStack.translate(0.0, -0.7, 0.5);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.translate(0.0, -0.5, 0.0);
            super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
            poseStack.popPose();
            return;
         }
      }

      super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
   }

   private class LamentOfTheMoonLayer extends GeoRenderLayer<LamentOfTheMoonItem> {
      public LamentOfTheMoonLayer(GeoItemRenderer<LamentOfTheMoonItem> renderer) {
         super(renderer);
      }

      public void render(
         PoseStack poseStack,
         LamentOfTheMoonItem animatable,
         BakedGeoModel bakedModel,
         RenderType renderType,
         MultiBufferSource bufferSource,
         VertexConsumer buffer,
         float partialTick,
         int packedLight,
         int packedOverlay
      ) {
         ResourceLocation layerTex = LamentOfTheMoonRenderer.getLayerForStack(
            LamentOfTheMoonRenderer.this.currentItemStack != null ? LamentOfTheMoonRenderer.this.currentItemStack : ItemStack.EMPTY
         );
         RenderType eyesType = RenderType.eyes(layerTex);
         VertexConsumer layerBuffer = bufferSource.getBuffer(eyesType);
         this.getRenderer()
            .reRender(bakedModel, poseStack, bufferSource, animatable, eyesType, layerBuffer, partialTick, packedLight, packedOverlay, FastColor.ARGB32.colorFromFloat(0.8F, 1.0F, 0.8F, 0.8F));
      }
   }
}
