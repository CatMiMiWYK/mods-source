/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ArmorStandArmorModel
 *  net.minecraft.client.model.ElytraModel
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.ModelLayers
 *  net.minecraft.client.renderer.entity.ArmorStandRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package se.mickelus.tetrawear.mixin;

import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetrawear.model.ModularRenderLayer;
import se.mickelus.tetrawear.model.renderer.custom.CustomPartsHumanoidModel;

@Mixin(value={ArmorStandRenderer.class})
public class ArmorStandRendererMixin {
    @Inject(at={@At(value="RETURN")}, method={"<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V"})
    private void addModelLayers(EntityRendererProvider.Context context, CallbackInfo ci) {
        this.getInstance().m_115326_(new ModularRenderLayer(context.m_266367_(), this.getInstance(), new ArmorStandArmorModel(context.m_174023_(ModelLayers.f_171208_)), new ArmorStandArmorModel(context.m_174023_(ModelLayers.f_171261_)), new PlayerModel(context.m_174023_(ModelLayers.f_171162_), false), new ElytraModel(context.m_174023_(ModelLayers.f_171141_)), new CustomPartsHumanoidModel(context.m_174023_(CustomPartsHumanoidModel.layerLocation)), false));
    }

    private ArmorStandRenderer getInstance() {
        return (ArmorStandRenderer)this;
    }
}

