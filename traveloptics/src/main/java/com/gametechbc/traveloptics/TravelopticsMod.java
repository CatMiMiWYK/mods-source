package com.gametechbc.traveloptics;

import com.gametechbc.traveloptics.api.advancements.TOAdvancementTrigger;
import com.gametechbc.traveloptics.config.ArmorConfig;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.config.CommonConfig;
import com.gametechbc.traveloptics.config.DependantItemsAttributeConfig;
import com.gametechbc.traveloptics.config.EntityConfig;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.effects.AstralSenseEffect;
import com.gametechbc.traveloptics.effects.AstralSenseTreasureEffect;
import com.gametechbc.traveloptics.effects.blackout.BlackoutHandler;
import com.gametechbc.traveloptics.effects.casting.CastingHandler;
import com.gametechbc.traveloptics.effects.frozen_sight.FrozenSightClientHandler;
import com.gametechbc.traveloptics.effects.frozen_sight.FrozenSightHandler;
import com.gametechbc.traveloptics.effects.lingering_strain.LingeringStrainHandler;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsBlocks;
import com.gametechbc.traveloptics.init.TravelopticsBossScreens;
import com.gametechbc.traveloptics.init.TravelopticsCriteriaTriggers;
import com.gametechbc.traveloptics.init.TravelopticsDialogueCharacters;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.init.TravelopticsStructureProcessors;
import com.gametechbc.traveloptics.init.TravelopticsTabs;
import com.gametechbc.traveloptics.init.TravelopticsUpgradeOrbTypes;
import com.gametechbc.traveloptics.loot.TravelopticsLootModifiers;
import com.gametechbc.traveloptics.setup.TremorzillaRewardHandler;
import com.gametechbc.traveloptics.util.SummonTypes;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.render.SpellBookCurioRenderer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@Mod("traveloptics")
public class TravelopticsMod {
   public static final Logger LOGGER = LogManager.getLogger(TravelopticsMod.class);
   public static final String MODID = "traveloptics";
   public static CommonProxy PROXY = FMLLoader.getDist() == Dist.CLIENT ? new ClientProxy() : new CommonProxy();

   public TravelopticsMod(IEventBus modEventBus, ModContainer modContainer) {
      TravelopticsMessages.register();
      modEventBus.addListener(TravelopticsMessages::registerPayloads);
      TravelopticsSounds.REGISTRY.register(modEventBus);
      modEventBus.addListener(this::commonSetup);
      modEventBus.addListener(this::clientSetup);
      modEventBus.addListener(this::onLoad);
      modEventBus.addListener(this::onReload);
      TravelopticsSpells.register(modEventBus);
      TravelopticsEffects.register(modEventBus);
      TravelopticsEntities.register(modEventBus);
      TravelopticsSchools.TRAVELOPTICS_SCHOOLS.register(modEventBus);
      TravelopticsAttributes.ATTRIBUTES.register(modEventBus);
      TravelopticsParticles.register(modEventBus);
      TravelopticsLootModifiers.register(modEventBus);
      TravelopticsTabs.REGISTRY.register(modEventBus);
      TravelopticsStructureProcessors.register(modEventBus);
      TravelopticsCriteriaTriggers.register(modEventBus);
      com.gametechbc.traveloptics.api.capability.PlayerStoryProgressionProvider.register(modEventBus);

      TravelopticsItems.ITEMS.register(modEventBus);
      TravelopticsUpgradeOrbTypes.register();
      TravelopticsBlocks.register(modEventBus);
      NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);
      Path configPath = FMLPaths.CONFIGDIR.get().resolve("traveloptics");

      try {
         Files.createDirectories(configPath);
      } catch (Exception var4) {
         LOGGER.error("Failed to create config directory: " + configPath, var4);
      }

      modContainer.registerConfig(ModConfig.Type.STARTUP, WeaponConfig.WEAPON, "traveloptics/traveloptics-weapons.toml");
      modContainer.registerConfig(ModConfig.Type.STARTUP, SpellsConfig.SPELLS_SPEC, "traveloptics/traveloptics-spells.toml");
      modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.COMMON_SPEC, "traveloptics/traveloptics-common.toml");
      modContainer.registerConfig(
         ModConfig.Type.COMMON, DependantItemsAttributeConfig.DEPENDANT_CONFIG_SPEC, "traveloptics/traveloptics-dependency_items_attribute.toml"
      );
      modContainer.registerConfig(ModConfig.Type.STARTUP, ArmorConfig.ARMOR_SPEC, "traveloptics/traveloptics-armors.toml");
      modContainer.registerConfig(ModConfig.Type.COMMON, EntityConfig.ENTITY_SPEC, "traveloptics/traveloptics-entity.toml");
      if (FMLLoader.getDist() == Dist.CLIENT) {
         modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.CLIENT_SPEC, "traveloptics/traveloptics-client.toml");
      }
   }

   public static ResourceLocation id(@NotNull String path) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", path);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      SummonTypes.registerBehemothSummons();
      SummonTypes.registerEliteSummons();
      SummonTypes.registerGroupSummons();
      TravelopticsMessages.register();
   }

   private void clientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(
         () -> {
            TravelopticsBossScreens.registerAll();
            TravelopticsDialogueCharacters.registerAll();
            TravelopticsItems.getTravelopticsItems()
               .stream()
               .filter(item -> item.get() instanceof SpellBook)
               .forEach(item -> CuriosRendererRegistry.register((Item)item.get(), SpellBookCurioRenderer::new));
         }
      );
   }

   private void onAddReloadListeners(AddReloadListenerEvent event) {
   }

   private void onLoad(Loading configEvent) {
      if (configEvent.getConfig().getSpec() == WeaponConfig.WEAPON) {
      }

      if (configEvent.getConfig().getSpec() == SpellsConfig.SPELLS_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == CommonConfig.COMMON_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == DependantItemsAttributeConfig.DEPENDANT_CONFIG_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == ArmorConfig.ARMOR_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == EntityConfig.ENTITY_SPEC) {
      }
   }

   private void onReload(Reloading configEvent) {
      if (configEvent.getConfig().getSpec() == WeaponConfig.WEAPON) {
      }

      if (configEvent.getConfig().getSpec() == SpellsConfig.SPELLS_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == CommonConfig.COMMON_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == DependantItemsAttributeConfig.DEPENDANT_CONFIG_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == ArmorConfig.ARMOR_SPEC) {
      }

      if (configEvent.getConfig().getSpec() == EntityConfig.ENTITY_SPEC) {
      }
   }
}
