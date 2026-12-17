/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.player.PlayerRenderer
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.EntityRenderersEvent$AddLayers
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  se.mickelus.mutil.network.PacketHandler
 *  se.mickelus.mutil.scheduling.AbstractScheduler
 *  se.mickelus.mutil.scheduling.ClientScheduler
 *  se.mickelus.mutil.scheduling.ServerScheduler
 *  se.mickelus.tetra.module.ItemUpgradeRegistry
 *  se.mickelus.tetra.module.model.ModuleModelRegistry
 */
package se.mickelus.tetrawear;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.mutil.scheduling.AbstractScheduler;
import se.mickelus.mutil.scheduling.ClientScheduler;
import se.mickelus.mutil.scheduling.ServerScheduler;
import se.mickelus.tetra.module.ItemUpgradeRegistry;
import se.mickelus.tetra.module.model.ModuleModelRegistry;
import se.mickelus.tetrawear.ClientSetup;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetraWearRegistries;
import se.mickelus.tetrawear.abilities.dodge.Dodge;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.attributes.AgilityAttribute;
import se.mickelus.tetrawear.data.TetraWearData;
import se.mickelus.tetrawear.data.UpdateTetraWearDataPacket;
import se.mickelus.tetrawear.dye.DyeHelper;
import se.mickelus.tetrawear.effects.ArmorHoning;
import se.mickelus.tetrawear.effects.DampenFallEffect;
import se.mickelus.tetrawear.effects.HarvestSpeedEffect;
import se.mickelus.tetrawear.effects.LifestealEffect;
import se.mickelus.tetrawear.effects.SkeletalSwayEffect;
import se.mickelus.tetrawear.effects.WaterBreathingEffect;
import se.mickelus.tetrawear.effects.WebbingArmorEffect;
import se.mickelus.tetrawear.effects.WitheringArmorEffect;
import se.mickelus.tetrawear.effects.charge.ChargeEffect;
import se.mickelus.tetrawear.effects.evade.EvadeEffect;
import se.mickelus.tetrawear.effects.inertia.InertiaEffect;
import se.mickelus.tetrawear.effects.retreatingshot.RetreatingShotEffect;
import se.mickelus.tetrawear.model.ModularRenderLayer;
import se.mickelus.tetrawear.model.data.CustomModelData;
import se.mickelus.tetrawear.model.data.ElytraModelData;
import se.mickelus.tetrawear.model.data.HumanoidModelData;
import se.mickelus.tetrawear.model.data.SkinModelData;
import se.mickelus.tetrawear.model.data.TrimItemModelData;
import se.mickelus.tetrawear.model.data.TrimModelData;
import se.mickelus.tetrawear.systems.energy.EnergyAttributes;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.SyncEnergyPacket;
import se.mickelus.tetrawear.systems.energy.effects.EnergyAttackEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyBlockEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyBowEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyContinousUseEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyDefensiveEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyInstantUseEffect;
import se.mickelus.tetrawear.systems.energy.effects.EnergyMiningEffect;
import se.mickelus.tetrawear.systems.energy.effects.MissedSwingDrainEnergyPacket;
import se.mickelus.tetrawear.systems.stealth.StealthAttribute;
import se.mickelus.tetrawear.systems.stealth.StealthSystem;
import se.mickelus.tetrawear.systems.temperature.IPlayerTemperature;
import se.mickelus.tetrawear.systems.temperature.TemperatureAttributes;
import se.mickelus.tetrawear.systems.temperature.TemperatureSystem;
import se.mickelus.tetrawear.trim.TrimHelper;

@Mod.EventBusSubscriber(bus=Mod.EventBusSubscriber.Bus.MOD)
@Mod(value="tetrawear")
public class TetraWearMod {
    public static final String MOD_ID = "tetrawear";
    private static final Logger logger = LogManager.getLogger();
    public static TetraWearMod instance;
    public static PacketHandler packetHandler;
    public static AbstractScheduler clientScheduler;
    public static AbstractScheduler serverScheduler;

    public TetraWearMod() {
        TetraWearRegistries.init(FMLJavaModLoadingContext.get().getModEventBus());
        ConfigHandler.setup();
        DistExecutor.safeRunWhenOn((Dist)Dist.CLIENT, () -> ClientSetup::init);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(TetraWearRegistries::onEntityAttributeModification);
        MinecraftForge.EVENT_BUS.register((Object)this);
        MinecraftForge.EVENT_BUS.register((Object)new TetraWearData());
        MinecraftForge.EVENT_BUS.register(AgilityAttribute.class);
        MinecraftForge.EVENT_BUS.register(EnergySystem.class);
        MinecraftForge.EVENT_BUS.register(TemperatureSystem.class);
        MinecraftForge.EVENT_BUS.register(StealthSystem.class);
        MinecraftForge.EVENT_BUS.register(EnergyMiningEffect.class);
        MinecraftForge.EVENT_BUS.register(EnergyAttackEffect.class);
        MinecraftForge.EVENT_BUS.register(EnergyDefensiveEffect.class);
        MinecraftForge.EVENT_BUS.register(EnergyInstantUseEffect.class);
        MinecraftForge.EVENT_BUS.register(EnergyContinousUseEffect.class);
        MinecraftForge.EVENT_BUS.register(EnergyBowEffect.class);
        MinecraftForge.EVENT_BUS.register(EnergyBlockEffect.class);
        MinecraftForge.EVENT_BUS.register(WaterBreathingEffect.class);
        MinecraftForge.EVENT_BUS.register(ArmorHoning.class);
        MinecraftForge.EVENT_BUS.register(WitheringArmorEffect.class);
        MinecraftForge.EVENT_BUS.register(WebbingArmorEffect.class);
        MinecraftForge.EVENT_BUS.register(LifestealEffect.class);
        MinecraftForge.EVENT_BUS.register(SkeletalSwayEffect.class);
        MinecraftForge.EVENT_BUS.register(DampenFallEffect.class);
        MinecraftForge.EVENT_BUS.register(HarvestSpeedEffect.class);
        MinecraftForge.EVENT_BUS.register(ChargeEffect.class);
        MinecraftForge.EVENT_BUS.register(EvadeEffect.class);
        MinecraftForge.EVENT_BUS.register(InertiaEffect.class);
        MinecraftForge.EVENT_BUS.register(RetreatingShotEffect.class);
        MinecraftForge.EVENT_BUS.register((Object)clientScheduler);
        MinecraftForge.EVENT_BUS.register((Object)serverScheduler);
        packetHandler = new PacketHandler(MOD_ID, "main", "1");
        Dodge.init(packetHandler);
        AgilityAttribute.init();
        TemperatureAttributes.init();
        StealthAttribute.init();
        DodgeAttributes.init();
        EnergyAttributes.init();
        EnergyAttackEffect.init(packetHandler);
    }

    public void setup(FMLCommonSetupEvent event) {
        ItemUpgradeRegistry.instance.registerReplacementHook(TrimHelper::copyTrim);
        ItemUpgradeRegistry.instance.registerReplacementHook(DyeHelper::copyDye);
        ModuleModelRegistry.register((String)HumanoidModelData.TYPE.toString(), HumanoidModelData.class);
        ModuleModelRegistry.register((String)SkinModelData.TYPE.toString(), SkinModelData.class);
        ModuleModelRegistry.register((String)ElytraModelData.TYPE.toString(), ElytraModelData.class);
        ModuleModelRegistry.register((String)TrimModelData.TYPE.toString(), TrimModelData.class);
        ModuleModelRegistry.register((String)TrimItemModelData.TYPE.toString(), TrimItemModelData.class);
        ModuleModelRegistry.register((String)CustomModelData.TYPE.toString(), CustomModelData.class);
        packetHandler.registerPacket(UpdateTetraWearDataPacket.class, UpdateTetraWearDataPacket::new);
        packetHandler.registerPacket(SyncEnergyPacket.class, SyncEnergyPacket::new);
        packetHandler.registerPacket(MissedSwingDrainEnergyPacket.class, MissedSwingDrainEnergyPacket::new);
    }

    @SubscribeEvent
    @OnlyIn(value=Dist.CLIENT)
    public static void provideTextures(EntityRenderersEvent.AddLayers event) {
        ModularRenderLayer.init(event.getContext(), event.getEntityModels(), (PlayerRenderer)event.getSkin("default"), (PlayerRenderer)event.getSkin("slim"));
    }

    @SubscribeEvent
    @OnlyIn(value=Dist.CLIENT)
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
    }

    @SubscribeEvent
    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(IPlayerTemperature.class);
    }

    static {
        clientScheduler = new ClientScheduler();
        serverScheduler = new ServerScheduler();
    }
}

