/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.neoforged.neoforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions
 *  net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
 *  net.minecraftforge.client.gui.overlay.IGuiOverlay
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 */
package se.mickelus.tetrawear;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import se.mickelus.tetrawear.abilities.dodge.DodgeKeyHandler;
import se.mickelus.tetrawear.gui.WearGuiStats;
import se.mickelus.tetrawear.model.ModularRenderLayer;
import se.mickelus.tetrawear.model.renderer.custom.CustomPartsHumanoidModel;
import se.mickelus.tetrawear.systems.energy.gui.EnergyOverlay;
import se.mickelus.tetrawear.systems.temperature.gui.TemperatureOverlay;
import se.mickelus.tetrawear.trim.TrimImprovementOverrides;

public class ClientSetup {
    public static void init(IEventBus modEventBus) {
        modEventBus.register(ClientSetup.class);
        modEventBus.addListener(DodgeKeyHandler::registerKeyMappings);
        DodgeKeyHandler.init();
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            try {
                WearGuiStats.init();
                TrimImprovementOverrides.init();
                ModularRenderLayer.setupReloadListener();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @SubscribeEvent
    public static void registerEntityLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CustomPartsHumanoidModel.layerLocation, CustomPartsHumanoidModel::createLayer);
    }

    @SubscribeEvent
    public static void addEntityLayers(EntityRenderersEvent.AddLayers event) {
        ModularRenderLayer.init(event.getContext(), event.getEntityModels(),
                (PlayerRenderer) event.getSkin(PlayerSkin.Model.WIDE),
                (PlayerRenderer) event.getSkin(PlayerSkin.Model.SLIM));

        // 1.21.1：盔甲架的渲染层改为在 AddLayers 阶段挂载到实际使用的渲染器上，
        // 避免在 ArmorStandRenderer 构造期烘焙自定义模型层（构造期模型层可能尚未注册/烘焙）。
        ArmorStandRenderer armorStandRenderer = event.getRenderer(EntityType.ARMOR_STAND);
        if (armorStandRenderer != null) {
            EntityModelSet modelSet = event.getEntityModels();
            armorStandRenderer.addLayer(new ModularRenderLayer<>(event.getContext().getModelManager(), armorStandRenderer,
                    new ArmorStandArmorModel(modelSet.bakeLayer(ModelLayers.ARMOR_STAND_INNER_ARMOR)),
                    new ArmorStandArmorModel(modelSet.bakeLayer(ModelLayers.ARMOR_STAND_OUTER_ARMOR)),
                    new PlayerModel<>(modelSet.bakeLayer(ModelLayers.PLAYER), false),
                    new ElytraModel<>(modelSet.bakeLayer(ModelLayers.ELYTRA)),
                    new CustomPartsHumanoidModel<>(modelSet.bakeLayer(CustomPartsHumanoidModel.layerLocation)),
                    false));
        }
    }

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiLayersEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientSetup.registerOverlay(event, "energy", new EnergyOverlay(mc));
        ClientSetup.registerOverlay(event, "temperature", new TemperatureOverlay(mc));
    }

    private static void registerOverlay(RegisterGuiLayersEvent event, String id, LayeredDraw.Layer overlay) {
        event.registerBelowAll(ResourceLocation.fromNamespaceAndPath(TetraWearMod.MOD_ID, id), overlay);
        NeoForge.EVENT_BUS.register((Object)overlay);
    }
}

