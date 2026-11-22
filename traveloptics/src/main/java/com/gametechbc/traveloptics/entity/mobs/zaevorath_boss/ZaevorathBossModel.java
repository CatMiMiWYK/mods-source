package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ZaevorathBossModel extends GeoModel<ZaevorathBossEntity> {
   public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/zaevorath.geo.json");
   public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/zaevorath.animation.json");
   private static final ResourceLocation TEXTURE_NATURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_nature.png"
   );
   private static final ResourceLocation TEXTURE_FIRE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/zaevorath/zaevorath_fire.png");
   private static final ResourceLocation TEXTURE_AQUA = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/zaevorath/zaevorath_aqua.png");
   private static final ResourceLocation TEXTURE_LUNAR = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/zaevorath/zaevorath_lunar.png");
   private static final ResourceLocation TEXTURE_LUNAR_DEATH = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_lunar_death.png"
   );
   private static final float HEAD_ROTATION_SPEED = 0.15F;
   private float prevHeadRotX = 0.0F;
   private float prevHeadRotY = 0.0F;

   public ResourceLocation getModelResource(ZaevorathBossEntity object) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(ZaevorathBossEntity object) {
      if (object.isLunarDeathTexture()) {
         return TEXTURE_LUNAR_DEATH;
      } else if (object.isLunarColor()) {
         return TEXTURE_LUNAR;
      } else {
         return switch (object.getShieldElement()) {
            case NATURE -> TEXTURE_NATURE;
            case FIRE -> TEXTURE_FIRE;
            case AQUA -> TEXTURE_AQUA;
         };
      }
   }

   public ResourceLocation getAnimationResource(ZaevorathBossEntity animatable) {
      return ANIMATION;
   }

   public void setCustomAnimations(ZaevorathBossEntity animatable, long instanceId, AnimationState<ZaevorathBossEntity> animationState) {
      GeoBone head = this.getAnimationProcessor().getBone("Head");
      if (head != null && animatable.shouldAlwaysAnimateHead()) {
         EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
         float targetRotX = entityData.headPitch() * (float) (Math.PI / 180.0);
         float targetRotY = entityData.netHeadYaw() * (float) (Math.PI / 180.0);
         this.prevHeadRotX = Mth.lerp(0.15F, this.prevHeadRotX, targetRotX);
         this.prevHeadRotY = Mth.lerp(0.15F, this.prevHeadRotY, targetRotY);
         head.setRotX(this.prevHeadRotX);
         head.setRotY(this.prevHeadRotY);
      } else {
         this.prevHeadRotX = 0.0F;
         this.prevHeadRotY = 0.0F;
      }
   }
}
