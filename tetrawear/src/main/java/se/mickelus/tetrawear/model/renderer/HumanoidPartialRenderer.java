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
        int light = model.getEmission() != null && model.getEmission() >= 0 && model.getEmission() < 16 ? LightTexture.pack((int)model.getEmission(), (int)model.getEmission()) : packedLight;
        VertexConsumer vertexBuilder = ItemRenderer.getArmorFoilBuffer((MultiBufferSource)buffer, (RenderType)RenderType.entityTranslucent((ResourceLocation)HumanoidPartialRenderer.fixResourceLocation(model.getTexture())), (boolean)hasGlint);
        switch (model.getLayer()) {
            case outer: {
                parentModel.copyPropertiesTo(this.outerLayer);
                this.setPartVisiblity(this.outerLayer, model.getParts());
                this.outerLayer.renderToBuffer(matrixStack, vertexBuilder, light, OverlayTexture.NO_OVERLAY, net.minecraft.util.FastColor.ARGB32.colorFromFloat(a, r, g, b));
                break;
            }
            case inner: {
                parentModel.copyPropertiesTo(this.innerLayer);
                this.setPartVisiblity(this.innerLayer, model.getParts());
                this.innerLayer.renderToBuffer(matrixStack, vertexBuilder, light, OverlayTexture.NO_OVERLAY, net.minecraft.util.FastColor.ARGB32.colorFromFloat(a, r, g, b));
            }
        }
    }

    private void setPartVisiblity(M model, HumanoidModelPartType[] parts) {
        model.setAllVisible(false);
        Arrays.stream(parts).forEach(part -> {
            ModelPartLookup.getPart((HumanoidModelPartType)part, (HumanoidModel<? extends LivingEntity>)model).visible = true;
        });
    }

    private static ResourceLocation fixResourceLocation(ResourceLocation rl) {
        return ResourceLocation.fromNamespaceAndPath(rl.getNamespace(), "textures/" + rl.getPath() + ".png");
    }
}

