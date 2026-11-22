package com.gametechbc.traveloptics.entity.mobs.fading_mage;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import io.redspace.ironsspellbooks.render.RenderHelper;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.util.Color;

public class FadingMageRenderer extends AbstractSpellCastingMobRenderer {
   public FadingMageRenderer(Context renderManager) {
      super(renderManager, new FadingMageModel());
   }

   public void render(AbstractSpellCastingMob entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (entity instanceof AbstractFadingMageEntity fadingMage) {
         float scale = 1.35F;
         poseStack.pushPose();
         poseStack.scale(scale, scale, scale);
         this.getGeoModel().getBone("wings").ifPresent(bone -> bone.setHidden(true));
         this.getGeoModel().getBone("weapon").ifPresent(bone -> bone.setHidden(false));
         super.render(fadingMage, entityYaw, partialTick, poseStack, bufferSource, packedLight);
         poseStack.popPose();
      } else {
         super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      }
   }

   public RenderType getRenderType(AbstractSpellCastingMob animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      if (animatable instanceof AbstractFadingMageEntity fadingMage && fadingMage.isDespawnTriggered()) {
         return RenderType.entityTranslucent(texture);
      }

      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }

   public Color getRenderColor(AbstractSpellCastingMob animatable, float partialTick, int packedLight) {
      Color color = super.getRenderColor(animatable, partialTick, packedLight);
      if (animatable instanceof AbstractFadingMageEntity fadingMage && fadingMage.isDespawnTriggered()) {
         float alpha = fadingMage.getFadeOpacity();
         return new Color(RenderHelper.colorf(1.0F, 1.0F, 1.0F, alpha));
      }

      return color;
   }
}
