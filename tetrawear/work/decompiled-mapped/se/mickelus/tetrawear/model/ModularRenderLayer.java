/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.cache.Cache
 *  com.google.common.cache.CacheBuilder
 *  com.google.common.collect.ImmutableList
 *  com.google.common.collect.Maps
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.model.ElytraModel
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.EntityModelSet
 *  net.minecraft.client.model.geom.ModelLayers
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.Sheets
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.entity.player.PlayerRenderer
 *  net.minecraft.client.resources.model.ModelManager
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  se.mickelus.tetra.data.DataManager
 *  se.mickelus.tetra.module.model.IModuleModel
 */
package se.mickelus.tetrawear.model;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetrawear.item.ModularArmor;
import se.mickelus.tetrawear.model.data.CustomModelData;
import se.mickelus.tetrawear.model.data.ElytraModelData;
import se.mickelus.tetrawear.model.data.HumanoidModelData;
import se.mickelus.tetrawear.model.data.SkinModelData;
import se.mickelus.tetrawear.model.data.TrimModelData;
import se.mickelus.tetrawear.model.renderer.CustomPartialRenderer;
import se.mickelus.tetrawear.model.renderer.ElytraPartialRenderer;
import se.mickelus.tetrawear.model.renderer.HumanoidPartialRenderer;
import se.mickelus.tetrawear.model.renderer.SkinPartialRenderer;
import se.mickelus.tetrawear.model.renderer.TrimPartialRenderer;
import se.mickelus.tetrawear.model.renderer.custom.CustomPartsHumanoidModel;

@OnlyIn(value=Dist.CLIENT)
public class ModularRenderLayer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>>
extends RenderLayer<T, M> {
    private static final Cache<String, ImmutableList<IModuleModel>> modelCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
    private static final Map<String, ResourceLocation> ARMOR_TEXTURE_RES_MAP = Maps.newHashMap();
    private final HumanoidPartialRenderer<T, M, A> humanoidRenderer;
    private final SkinPartialRenderer<T, M> skinRenderer;
    private final ElytraPartialRenderer<T, M> elytraRenderer;
    private final TrimPartialRenderer<T, M, A> trimRenderer;
    private final CustomPartialRenderer<T, M> customRenderer;

    public ModularRenderLayer(ModelManager modelManager, RenderLayerParent<T, M> renderer, A innerLayer, A outerLayer, PlayerModel<T> skinLayer, ElytraModel<T> elytraLayer, CustomPartsHumanoidModel<T> customPartsLayer, boolean slim) {
        super(renderer);
        this.humanoidRenderer = new HumanoidPartialRenderer(innerLayer, outerLayer);
        this.skinRenderer = new SkinPartialRenderer(skinLayer, slim);
        this.elytraRenderer = new ElytraPartialRenderer(elytraLayer);
        this.trimRenderer = new TrimPartialRenderer(innerLayer, outerLayer, modelManager.getAtlas(Sheets.ARMOR_TRIMS_SHEET));
        this.customRenderer = new CustomPartialRenderer(customPartsLayer);
    }

    public static void init(EntityRendererProvider.Context context, EntityModelSet entityModelSet, PlayerRenderer defaultRenderer, PlayerRenderer slimRenderer) {
        ModularRenderLayer.clearCache();
        defaultRenderer.addLayer(new ModularRenderLayer(context.getModelManager(), defaultRenderer, new HumanoidModel(entityModelSet.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidModel(entityModelSet.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), new PlayerModel(entityModelSet.bakeLayer(ModelLayers.PLAYER), false), new ElytraModel(entityModelSet.bakeLayer(ModelLayers.ELYTRA)), new CustomPartsHumanoidModel(entityModelSet.bakeLayer(CustomPartsHumanoidModel.layerLocation)), false));
        slimRenderer.addLayer(new ModularRenderLayer(context.getModelManager(), slimRenderer, new HumanoidModel(entityModelSet.bakeLayer(ModelLayers.PLAYER_SLIM_INNER_ARMOR)), new HumanoidModel(entityModelSet.bakeLayer(ModelLayers.PLAYER_SLIM_OUTER_ARMOR)), new PlayerModel(entityModelSet.bakeLayer(ModelLayers.PLAYER_SLIM), true), new ElytraModel(entityModelSet.bakeLayer(ModelLayers.ELYTRA)), new CustomPartsHumanoidModel(entityModelSet.bakeLayer(CustomPartsHumanoidModel.layerLocation)), true));
    }

    public static void setupReloadListener() {
        DataManager.instance.moduleData.onReload(ModularRenderLayer::clearCache);
    }

    public static void clearCache() {
        modelCache.invalidateAll();
    }

    public void render(PoseStack matrixStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        this.renderSlot(matrixStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, EquipmentSlot.LEGS);
        this.renderSlot(matrixStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, EquipmentSlot.CHEST);
        this.renderSlot(matrixStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, EquipmentSlot.FEET);
        this.renderSlot(matrixStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, EquipmentSlot.HEAD);
    }

    private void renderSlot(PoseStack matrixStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, EquipmentSlot slot) {
        ModularArmor item;
        ItemStack itemStack = entity.getItemBySlot(slot);
        Item item2 = itemStack.getItem();
        if (item2 instanceof ModularArmor && (item = (ModularArmor)item2).getEquipmentSlot() == slot) {
            boolean hasGlint = itemStack.hasFoil();
            try {
                ImmutableList models = (ImmutableList)modelCache.get((Object)item.getModelCacheKey(itemStack, (LivingEntity)entity), () -> item.getModels(itemStack, (LivingEntity)entity));
                boolean hasCoreTrim = models.stream().filter(moduleModel -> moduleModel.getType().equals((Object)TrimModelData.TYPE)).anyMatch(moduleModel -> ((TrimModelData)moduleModel).isCore());
                models.forEach(moduleModel -> {
                    if (moduleModel.getType().equals((Object)HumanoidModelData.TYPE)) {
                        this.humanoidRenderer.renderModel((HumanoidModelData)moduleModel, (M)((HumanoidModel)this.getParentModel()), matrixStack, buffer, packedLight, (LivingEntity)entity, hasGlint);
                    } else if (moduleModel.getType().equals((Object)SkinModelData.TYPE)) {
                        this.skinRenderer.renderModel((SkinModelData)moduleModel, (M)((HumanoidModel)this.getParentModel()), matrixStack, buffer, packedLight, (LivingEntity)entity, hasGlint);
                    } else if (moduleModel.getType().equals((Object)ElytraModelData.TYPE)) {
                        this.elytraRenderer.renderModel((ElytraModelData)moduleModel, (HumanoidModel)this.getParentModel(), matrixStack, buffer, packedLight, (LivingEntity)entity, hasGlint, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                    } else if (moduleModel.getType().equals((Object)TrimModelData.TYPE) && hasCoreTrim) {
                        this.trimRenderer.renderModel((LivingEntity)entity, (TrimModelData)moduleModel, (M)((HumanoidModel)this.getParentModel()), matrixStack, buffer, packedLight, itemStack);
                    } else if (moduleModel.getType().equals((Object)CustomModelData.TYPE)) {
                        this.customRenderer.renderModel((CustomModelData)moduleModel, (M)((HumanoidModel)this.getParentModel()), matrixStack, buffer, packedLight, (LivingEntity)entity, hasGlint);
                    }
                });
            }
            catch (ExecutionException e) {
                e.printStackTrace();
            }
        }
    }
}

