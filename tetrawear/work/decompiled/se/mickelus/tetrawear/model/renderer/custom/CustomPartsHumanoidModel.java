/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParseException
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.datafixers.util.Pair
 *  com.mojang.serialization.DataResult
 *  com.mojang.serialization.DynamicOps
 *  com.mojang.serialization.JsonOps
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.Resource
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.util.GsonHelper
 *  net.minecraft.world.entity.LivingEntity
 *  se.mickelus.tetra.data.DataManager
 */
package se.mickelus.tetrawear.model.renderer.custom;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.NoSuchElementException;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.LivingEntity;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetrawear.model.renderer.custom.CustomModelAsset;

public class CustomPartsHumanoidModel<T extends LivingEntity>
extends HumanoidModel<T> {
    public static ModelLayerLocation layerLocation = new ModelLayerLocation(new ResourceLocation("tetrawear", "item/armor"), "main");
    private final ModelPart root;

    public CustomPartsHumanoidModel(ModelPart pRoot) {
        super(pRoot, RenderType::m_110458_);
        this.root = pRoot;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.m_171576_();
        parts.m_171599_("head", CubeListBuilder.m_171558_(), PartPose.m_171419_((float)0.0f, (float)0.0f, (float)0.0f));
        parts.m_171599_("hat", CubeListBuilder.m_171558_(), PartPose.m_171419_((float)0.0f, (float)0.0f, (float)0.0f));
        parts.m_171599_("body", CubeListBuilder.m_171558_(), PartPose.m_171419_((float)0.0f, (float)0.0f, (float)0.0f));
        parts.m_171599_("right_arm", CubeListBuilder.m_171558_(), PartPose.m_171419_((float)-5.0f, (float)2.0f, (float)0.0f));
        parts.m_171599_("left_arm", CubeListBuilder.m_171558_(), PartPose.m_171419_((float)5.0f, (float)2.0f, (float)0.0f));
        parts.m_171599_("right_leg", CubeListBuilder.m_171558_(), PartPose.m_171419_((float)-1.9f, (float)12.0f, (float)0.0f));
        parts.m_171599_("left_leg", CubeListBuilder.m_171558_(), PartPose.m_171419_((float)1.9f, (float)12.0f, (float)0.0f));
        ResourceManager resourceManager = Minecraft.m_91087_().m_91098_();
        resourceManager.m_214159_("models/modular/wear", rl -> rl.m_135815_().endsWith(".json")).entrySet().stream().map(entry -> CustomPartsHumanoidModel.parseModel((ResourceLocation)entry.getKey(), (Resource)entry.getValue())).filter(Optional::isPresent).map(Optional::get).forEach(pair -> ((CustomModelAsset)pair.getSecond()).populatePartDefinition(CustomPartsHumanoidModel.trimResourceLocation((ResourceLocation)pair.getFirst()), parts));
        return LayerDefinition.m_171565_((MeshDefinition)mesh, (int)32, (int)32);
    }

    private static Optional<Pair<ResourceLocation, CustomModelAsset>> parseModel(ResourceLocation resourceLocation, Resource resource) {
        Optional<Pair<ResourceLocation, CustomModelAsset>> optional;
        block8: {
            BufferedReader reader = resource.m_215508_();
            try {
                optional = Optional.of(reader).map(r -> (JsonElement)GsonHelper.m_13776_((Gson)DataManager.gson, (Reader)r, JsonElement.class)).map(json -> CustomModelAsset.codec.decode((DynamicOps)JsonOps.INSTANCE, json)).map(DataResult::result).filter(Optional::isPresent).map(Optional::get).map(Pair::getFirst).map(model -> new Pair((Object)resourceLocation, model));
                if (reader == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (reader != null) {
                        try {
                            reader.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (JsonParseException | IOException throwable3) {
                    return Optional.empty();
                }
            }
            reader.close();
        }
        return optional;
    }

    private static String trimResourceLocation(ResourceLocation rl) {
        return rl.m_135827_() + ":" + rl.m_135815_().substring(20, rl.m_135815_().length() - 5);
    }

    public ModelPart getModel(String modelType) {
        try {
            return this.root.m_171324_(modelType);
        }
        catch (NoSuchElementException noSuchElementException) {
            return null;
        }
    }

    public ModelPart getRoot() {
        return this.root;
    }

    public void m_7695_(PoseStack pPoseStack, VertexConsumer pBuffer, int pPackedLight, int pPackedOverlay, float pRed, float pGreen, float pBlue, float pAlpha) {
        super.m_7695_(pPoseStack, pBuffer, pPackedLight, pPackedOverlay, pRed, pGreen, pBlue, pAlpha);
    }
}

