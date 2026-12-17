/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.renderer.LightTexture
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.ItemRenderer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 */
package se.mickelus.tetrawear.model.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;
import se.mickelus.tetrawear.model.data.SkinModelData;
import se.mickelus.tetrawear.model.renderer.ModelPartLookup;

public class SkinPartialRenderer<T extends LivingEntity, P extends HumanoidModel<T>> {
    private final PlayerModel<T> skinLayer;
    private final boolean slim;

    public SkinPartialRenderer(PlayerModel<T> skinLayer, boolean slim) {
        this.skinLayer = skinLayer;
        this.slim = slim;
    }

    public void renderModel(SkinModelData model, P parentModel, PoseStack matrixStack, MultiBufferSource buffer, int packedLight, T entity, boolean hasGlint) {
        float r = model.getTint().getRedFloat();
        float g = model.getTint().getGreenFloat();
        float b = model.getTint().getBlueFloat();
        float a = Optional.of(Float.valueOf(model.getTint().getAlphaFloat())).filter(value -> value.floatValue() > 0.0f).orElse(Float.valueOf(1.0f)).floatValue();
        int light = model.getEmission() != null && model.getEmission() >= 0 && model.getEmission() < 16 ? LightTexture.m_109885_((int)model.getEmission(), (int)model.getEmission()) : packedLight;
        ResourceLocation texture = this.slim ? model.getSlimTexture() : model.getTexture();
        VertexConsumer vertexBuilder = ItemRenderer.m_115184_((MultiBufferSource)buffer, (RenderType)RenderType.m_110473_((ResourceLocation)SkinPartialRenderer.fixResourceLocation(texture)), (boolean)false, (boolean)hasGlint);
        parentModel.m_102872_(this.skinLayer);
        this.copyPlayerProperties(this.skinLayer);
        this.setPartVisiblity(this.skinLayer, model.getParts());
        this.skinLayer.m_7695_(matrixStack, vertexBuilder, light, OverlayTexture.f_118083_, r, g, b, a);
    }

    private void setPartVisiblity(PlayerModel<T> model, HumanoidModelPartType[] parts) {
        model.m_8009_(false);
        Arrays.stream(parts).forEach(part -> {
            ModelPartLookup.getPart((HumanoidModelPartType)part, (PlayerModel<? extends LivingEntity>)model).f_104207_ = true;
        });
    }

    private void copyPlayerProperties(PlayerModel<T> skinLayer) {
        skinLayer.f_103376_.m_104315_(skinLayer.f_102814_);
        skinLayer.f_103377_.m_104315_(skinLayer.f_102813_);
        skinLayer.f_103374_.m_104315_(skinLayer.f_102812_);
        skinLayer.f_103375_.m_104315_(skinLayer.f_102811_);
        skinLayer.f_103378_.m_104315_(skinLayer.f_102810_);
    }

    private static ResourceLocation fixResourceLocation(ResourceLocation rl) {
        return new ResourceLocation(rl.m_135827_(), "textures/" + rl.m_135815_() + ".png");
    }
}

