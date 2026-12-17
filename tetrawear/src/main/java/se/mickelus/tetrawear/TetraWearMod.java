package se.mickelus.tetrawear;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.mutil.scheduling.AbstractScheduler;
import se.mickelus.mutil.scheduling.ClientScheduler;
import se.mickelus.mutil.scheduling.ServerScheduler;
import se.mickelus.tetra.module.ItemUpgradeRegistry;
import se.mickelus.tetra.craftingeffect.CraftingEffectRegistry;
import se.mickelus.tetra.module.model.ModuleModelRegistry;
import se.mickelus.tetrawear.abilities.dodge.Dodge;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.abilities.dodge.DodgePacket;
import se.mickelus.tetrawear.attributes.AgilityAttribute;
import se.mickelus.tetrawear.craftingeffect.LootTableOutcome;
import se.mickelus.tetrawear.craftingeffect.MaterialImprovementOutcome;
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
import se.mickelus.tetrawear.effects.retreatingshot.RetreatingShotEffect;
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
import se.mickelus.tetrawear.systems.temperature.TemperatureAttributes;
import se.mickelus.tetrawear.systems.temperature.TemperatureSystem;
import se.mickelus.tetrawear.trim.TrimHelper;

@Mod(TetraWearMod.MOD_ID)
public class TetraWearMod {
    public static final String MOD_ID = "tetrawear";
    private static final Logger logger = LogManager.getLogger();
    public static TetraWearMod instance;
    public static PacketHandler packetHandler;
    public static AbstractScheduler clientScheduler = new ClientScheduler();
    public static AbstractScheduler serverScheduler = new ServerScheduler();

    public TetraWearMod(IEventBus modEventBus, ModContainer modContainer) {
        instance = this;

        TetraWearRegistries.init(modEventBus);
        ConfigHandler.setup(modContainer);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(modEventBus);
        }

        modEventBus.addListener(this::setup);
        modEventBus.addListener(this::registerPayloads);
        modEventBus.addListener(TetraWearRegistries::onEntityAttributeModification);

        NeoForge.EVENT_BUS.register(new TetraWearData());
        NeoForge.EVENT_BUS.register(AgilityAttribute.class);
        NeoForge.EVENT_BUS.register(TemperatureSystem.class);
        NeoForge.EVENT_BUS.register(StealthSystem.class);
        NeoForge.EVENT_BUS.register(EnergyMiningEffect.class);
        NeoForge.EVENT_BUS.register(EnergyAttackEffect.class);
        NeoForge.EVENT_BUS.register(EnergyDefensiveEffect.class);
        NeoForge.EVENT_BUS.register(EnergyInstantUseEffect.class);
        NeoForge.EVENT_BUS.register(EnergyContinousUseEffect.class);
        NeoForge.EVENT_BUS.register(EnergyBowEffect.class);
        NeoForge.EVENT_BUS.register(EnergyBlockEffect.class);
        NeoForge.EVENT_BUS.register(WaterBreathingEffect.class);
        NeoForge.EVENT_BUS.register(ArmorHoning.class);
        NeoForge.EVENT_BUS.register(WitheringArmorEffect.class);
        NeoForge.EVENT_BUS.register(WebbingArmorEffect.class);
        NeoForge.EVENT_BUS.register(LifestealEffect.class);
        NeoForge.EVENT_BUS.register(SkeletalSwayEffect.class);
        NeoForge.EVENT_BUS.register(DampenFallEffect.class);
        NeoForge.EVENT_BUS.register(HarvestSpeedEffect.class);
        NeoForge.EVENT_BUS.register(ChargeEffect.class);
        NeoForge.EVENT_BUS.register(EvadeEffect.class);
        NeoForge.EVENT_BUS.register(RetreatingShotEffect.class);
        NeoForge.EVENT_BUS.register(clientScheduler);
        NeoForge.EVENT_BUS.register(serverScheduler);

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
        CraftingEffectRegistry.registerEffectType("tetrawear:material_improvement", MaterialImprovementOutcome.class);
        CraftingEffectRegistry.registerEffectType("tetrawear:loot_table", LootTableOutcome.class);

        ItemUpgradeRegistry.instance.registerReplacementHook(TrimHelper::copyTrim);
        ItemUpgradeRegistry.instance.registerReplacementHook(DyeHelper::copyDye);
        ModuleModelRegistry.register(HumanoidModelData.TYPE.toString(), HumanoidModelData.class);
        ModuleModelRegistry.register(SkinModelData.TYPE.toString(), SkinModelData.class);
        ModuleModelRegistry.register(ElytraModelData.TYPE.toString(), ElytraModelData.class);
        ModuleModelRegistry.register(TrimModelData.TYPE.toString(), TrimModelData::deserialize);
        ModuleModelRegistry.register(TrimItemModelData.TYPE.toString(), TrimItemModelData::deserialize);
        ModuleModelRegistry.register(CustomModelData.TYPE.toString(), CustomModelData.class);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        packetHandler.registerPacket(UpdateTetraWearDataPacket.class, UpdateTetraWearDataPacket::new);
        packetHandler.registerPacket(SyncEnergyPacket.class, SyncEnergyPacket::new);
        packetHandler.registerPacket(MissedSwingDrainEnergyPacket.class, MissedSwingDrainEnergyPacket::new);
        packetHandler.register(event);
    }

}
