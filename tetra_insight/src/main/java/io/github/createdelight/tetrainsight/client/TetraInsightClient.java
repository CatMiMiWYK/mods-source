package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.integration.tetra.effect.EffectApplicabilityResourceIndex;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

public final class TetraInsightClient {
   private TetraInsightClient() {
   }

   public static void init(IEventBus modBus) {
      NeoForge.EVENT_BUS.addListener(TetraInsightClientCommands::register);
      NeoForge.EVENT_BUS.addListener(MaterialTooltipHandler::onTooltip);
      NeoForge.EVENT_BUS.addListener(MaterialDossierShortcut::onKeyPressed);
      NeoForge.EVENT_BUS.addListener(PaginationRuntimeProbe::onClientTick);
      modBus.addListener(MaterialDossierShortcut::registerKeyMapping);
      modBus.addListener(PaginationRuntimeProbe::onClientSetup);
      modBus.addListener(EffectApplicabilityResourceIndex::register);
   }
}
