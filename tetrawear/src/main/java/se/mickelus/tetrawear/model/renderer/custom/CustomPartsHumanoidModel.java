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
    public static ModelLayerLocation layerLocation = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("tetrawear", "item/armor"), "main");
    private final ModelPart root;

    public CustomPartsHumanoidModel(ModelPart pRoot) {
        super(pRoot, RenderType::entityCutoutNoCull);
        this.root = pRoot;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        parts.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        parts.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        parts.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        parts.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset((float)-5.0f, (float)2.0f, (float)0.0f));
        parts.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset((float)5.0f, (float)2.0f, (float)0.0f));
        parts.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset((float)-1.9f, (float)12.0f, (float)0.0f));
        parts.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset((float)1.9f, (float)12.0f, (float)0.0f));
        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
        resourceManager.listResources("models/modular/wear", rl -> rl.getPath().endsWith(".json")).entrySet().stream().map(entry -> CustomPartsHumanoidModel.parseModel((ResourceLocation)entry.getKey(), (Resource)entry.getValue())).filter(Optional::isPresent).map(Optional::get).forEach(pair -> ((CustomModelAsset)pair.getSecond()).populatePartDefinition(CustomPartsHumanoidModel.trimResourceLocation((ResourceLocation)pair.getFirst()), parts));
        return LayerDefinition.create((MeshDefinition)mesh, (int)32, (int)32);
    }

    private static Optional<Pair<ResourceLocation, CustomModelAsset>> parseModel(ResourceLocation resourceLocation, Resource resource) {
        try (BufferedReader reader = resource.openAsReader()) {
            JsonElement json = GsonHelper.fromJson(DataManager.gson, reader, JsonElement.class);
            return CustomModelAsset.codec.parse(JsonOps.INSTANCE, json).result()
                    .map(model -> Pair.of(resourceLocation, model));
        } catch (JsonParseException | IOException e) {
            return Optional.empty();
        }
    }

    private static String trimResourceLocation(ResourceLocation rl) {
        return rl.getNamespace() + ":" + rl.getPath().substring(20, rl.getPath().length() - 5);
    }

    public ModelPart getModel(String modelType) {
        try {
            return this.root.getChild(modelType);
        }
        catch (NoSuchElementException noSuchElementException) {
            return null;
        }
    }

    public ModelPart getRoot() {
        return this.root;
    }

    public void renderToBuffer(PoseStack pPoseStack, VertexConsumer pBuffer, int pPackedLight, int pPackedOverlay, int color) {
        super.renderToBuffer(pPoseStack, pBuffer, pPackedLight, pPackedOverlay, color);
    }
}

