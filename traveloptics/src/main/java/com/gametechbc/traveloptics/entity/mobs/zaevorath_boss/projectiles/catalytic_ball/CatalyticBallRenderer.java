package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_ball;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class CatalyticBallRenderer extends EntityRenderer<CatalyticBallEntity> {
   public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_ball_model"), "main"
   );
   public static final ResourceLocation ACID_BASE_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_crack.png");
   public static final ResourceLocation[] ACID_TEXTURES = new ResourceLocation[]{
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_0.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_1.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_2.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_3.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_4.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_5.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_6.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/acidic_ball/acid_7.png")
   };
   public static final ResourceLocation FIRE_BASE_TEXTURE = IronsSpellbooks.id("textures/entity/fireball/magma.png");
   public static final ResourceLocation[] FIRE_TEXTURES = new ResourceLocation[]{
      IronsSpellbooks.id("textures/entity/fireball/fire_0.png"),
      IronsSpellbooks.id("textures/entity/fireball/fire_1.png"),
      IronsSpellbooks.id("textures/entity/fireball/fire_2.png"),
      IronsSpellbooks.id("textures/entity/fireball/fire_3.png"),
      IronsSpellbooks.id("textures/entity/fireball/fire_4.png"),
      IronsSpellbooks.id("textures/entity/fireball/fire_5.png"),
      IronsSpellbooks.id("textures/entity/fireball/fire_6.png"),
      IronsSpellbooks.id("textures/entity/fireball/fire_7.png")
   };
   public static final ResourceLocation AQUA_BASE_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_crack.png");
   public static final ResourceLocation[] AQUA_TEXTURES = new ResourceLocation[]{
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_0.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_1.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_2.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_3.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_4.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_5.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_6.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/aqua_ball/water_7.png")
   };
   protected final ModelPart body;
   protected final ModelPart outline;

   public CatalyticBallRenderer(Context context) {
      super(context);
      ModelPart modelpart = context.bakeLayer(MODEL_LAYER_LOCATION);
      this.body = modelpart.getChild("body");
      this.outline = modelpart.getChild("outline");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      partdefinition.addOrReplaceChild("outline", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 16.0F), PartPose.ZERO);
      return LayerDefinition.create(meshdefinition, 48, 24);
   }

   public void render(CatalyticBallEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
      float scale = entity.getScale();
      poseStack.pushPose();
      poseStack.translate(0.0, entity.getBoundingBox().getYsize() * 0.5, 0.0);
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) + 180.0F));
      poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
      VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(entity)));
      this.body.render(poseStack, consumer, 15728880, OverlayTexture.NO_OVERLAY);
      consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.getAnimatedTextureLocation(entity)));
      poseStack.scale(1.15F, 1.15F, 1.15F);
      this.outline.render(poseStack, consumer, 15728880, OverlayTexture.NO_OVERLAY);
      poseStack.popPose();
      super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
   }

   public ResourceLocation getTextureLocation(CatalyticBallEntity entity) {
      return switch (entity.getElement()) {
         case 0 -> ACID_BASE_TEXTURE;
         case 1 -> FIRE_BASE_TEXTURE;
         case 2 -> AQUA_BASE_TEXTURE;
         default -> ACID_BASE_TEXTURE;
      };
   }

   public ResourceLocation getAnimatedTextureLocation(CatalyticBallEntity entity) {
      int frame = entity.tickCount % 8;

      return switch (entity.getElement()) {
         case 0 -> ACID_TEXTURES[frame];
         case 1 -> FIRE_TEXTURES[frame];
         case 2 -> AQUA_TEXTURES[frame];
         default -> ACID_TEXTURES[frame];
      };
   }
}
