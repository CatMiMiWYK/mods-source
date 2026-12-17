/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions
 *  net.minecraftforge.client.event.RegisterGuiOverlaysEvent
 *  net.minecraftforge.client.gui.overlay.IGuiOverlay
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 */
package se.mickelus.tetrawear;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import se.mickelus.tetrawear.abilities.dodge.DodgeKeyHandler;
import se.mickelus.tetrawear.gui.WearGuiStats;
import se.mickelus.tetrawear.model.ModularRenderLayer;
import se.mickelus.tetrawear.model.renderer.custom.CustomPartsHumanoidModel;
import se.mickelus.tetrawear.systems.energy.gui.EnergyOverlay;
import se.mickelus.tetrawear.systems.temperature.gui.TemperatureOverlay;
import se.mickelus.tetrawear.trim.TrimImprovementOverrides;

public class ClientSetup {
    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().register(ClientSetup.class);
        MinecraftForge.EVENT_BUS.register(ClientSetup.class);
        FMLJavaModLoadingContext.get().getModEventBus().register(DodgeKeyHandler.class);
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
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientSetup.registerOverlay(event, "energy", new EnergyOverlay(mc));
        ClientSetup.registerOverlay(event, "temperature", new TemperatureOverlay(mc));
    }

    private static void registerOverlay(RegisterGuiOverlaysEvent event, String id, IGuiOverlay overlay) {
        event.registerBelowAll(id, overlay);
        MinecraftForge.EVENT_BUS.register((Object)overlay);
    }
}

