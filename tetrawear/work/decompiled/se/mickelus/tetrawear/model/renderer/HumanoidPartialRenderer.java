/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.HumanoidModel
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
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import se.mickelus.tetrawear.model.data.HumanoidModelData;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;
import se.mickelus.tetrawear.model.renderer.ModelPartLookup;

public class HumanoidPartialRenderer<T extends LivingEntity, P extends HumanoidModel<T>, M extends HumanoidModel<T>> {
    private final M innerLayer;
    private final M outerLayer;

    public HumanoidPartialRenderer(M innerLayer, M outerLayer) {
        this.innerLayer = innerLayer;
        this.outerLayer = outerLayer;
    }

    public void renderModel(HumanoidModelData model, P parentModel, PoseStack matrixStack, MultiBufferSource buffer, int packedLight, T entity, boolean hasGlint) {
        float r = model.getTint().getRedFloat();
        float g = model.getTint().getGreenFloat();
        float b = model.getTint().getBlueFloat();
        float a = Optional.of(Float.valueOf(model.getTint().getAlphaFloat())).filter(value -> value.floatValue() > 0.0f).orElse(Float.valueOf(1.0f)).floatValue();
        int light = model.getEmission() != null && model.getEmission() >= 0 && model.getEmission() < 16 ? LightTexture.m_109885_((int)model.getEmission(), (int)model.getEmission()) : packedLight;
        VertexConsumer vertexBuilder = ItemRenderer.m_115184_((MultiBufferSource)buffer, (RenderType)RenderType.m_110473_((ResourceLocation)HumanoidPartialRenderer.fixResourceLocation(model.getTexture())), (boolean)false, (boolean)hasGlint);
        switch (model.getLayer()) {
            case outer: {
                parentModel.m_102872_(this.outerLayer);
                this.setPartVisiblity(this.outerLayer, model.getParts());
                this.outerLayer.m_7695_(matrixStack, vertexBuilder, light, OverlayTexture.f_118083_, r, g, b, a);
                break;
            }
            case inner: {
                parentModel.m_102872_(this.innerLayer);
                this.setPartVisiblity(this.innerLayer, model.getParts());
                this.innerLayer.m_7695_(matrixStack, vertexBuilder, light, OverlayTexture.f_118083_, r, g, b, a);
            }
        }
    }

    private void setPartVisiblity(M model, HumanoidModelPartType[] parts) {
        model.m_8009_(false);
        Arrays.stream(parts).forEach(part -> {
            ModelPartLookup.getPart((HumanoidModelPartType)part, (HumanoidModel<? extends LivingEntity>)model).f_104207_ = true;
        });
    }

    private static ResourceLocation fixResourceLocation(ResourceLocation rl) {
        return new ResourceLocation(rl.m_135827_(), "textures/" + rl.m_135815_() + ".png");
    }
}

