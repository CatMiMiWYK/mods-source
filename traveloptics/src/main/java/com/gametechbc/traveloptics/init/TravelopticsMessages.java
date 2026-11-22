package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.network.AcidicExplosionParticlesPacket;
import com.gametechbc.traveloptics.network.AquaExplosionParticlesPacket;
import com.gametechbc.traveloptics.network.ArmorKeyPacket;
import com.gametechbc.traveloptics.network.BossBreakPacket;
import com.gametechbc.traveloptics.network.BossMessagePacket;
import com.gametechbc.traveloptics.network.ChallengeCompletePacket;
import com.gametechbc.traveloptics.network.ChromaticAberrationPacket;
import com.gametechbc.traveloptics.network.ClientboundSpawnChargingTrailParticle;
import com.gametechbc.traveloptics.network.DialoguePacket;
import com.gametechbc.traveloptics.network.ElectricalGlitchPacket;
import com.gametechbc.traveloptics.network.ExplosionBurstPacket;
import com.gametechbc.traveloptics.network.ForceLookAtPacket;
import com.gametechbc.traveloptics.network.GradientCinematicPacket;
import com.gametechbc.traveloptics.network.HeatHazePacket;
import com.gametechbc.traveloptics.network.ImpactFramePacket;
import com.gametechbc.traveloptics.network.ImplosionBurstPacket;
import com.gametechbc.traveloptics.network.LabComputerVerifyPacket;
import com.gametechbc.traveloptics.network.LetterboxPacket;
import com.gametechbc.traveloptics.network.MessageSwingArm;
import com.gametechbc.traveloptics.network.MessageUpdateBossBar;
import com.gametechbc.traveloptics.network.OpenBossScreenPacket;
import com.gametechbc.traveloptics.network.OpenLabComputerPacket;
import com.gametechbc.traveloptics.network.ParryEffectPacket;
import com.gametechbc.traveloptics.network.RadialBlurPacket;
import com.gametechbc.traveloptics.network.RequestStoryProgressionSyncPacket;
import com.gametechbc.traveloptics.network.ReversalOverlayPacket;
import com.gametechbc.traveloptics.network.SpectralBlinkActivationPacket;
import com.gametechbc.traveloptics.network.SpectralBlinkTeleportPacket;
import com.gametechbc.traveloptics.network.StartBossBattlePacket;
import com.gametechbc.traveloptics.network.SyncStoryProgressionPacket;
import com.gametechbc.traveloptics.network.SyncSystemHackProgressPacket;
import com.gametechbc.traveloptics.network.SystemHackCompletePacket;
import com.gametechbc.traveloptics.network.SystemHackLootPreviewPacket;
import com.gametechbc.traveloptics.network.SystemHackLootRequestPacket;
import com.gametechbc.traveloptics.network.WaterDistortionPacket;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.gametechbc.traveloptics.network.compat.NetworkDirection;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import com.gametechbc.traveloptics.network.compat.ChannelBuilder;
import com.gametechbc.traveloptics.network.compat.SimpleChannel;

public class TravelopticsMessages {
   public static SimpleChannel INSTANCE;
   private static int packetId = 0;

   private static int id() {
      return packetId++;
   }

   public static void register() {
      if (INSTANCE != null) {
         return;
      }
      SimpleChannel net = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath("traveloptics", "messages"))
         .networkProtocolVersion(() -> "1.0")
         .clientAcceptedVersions(s -> true)
         .serverAcceptedVersions(s -> true)
         .simpleChannel();
      INSTANCE = net;
      net.messageBuilder(ArmorKeyPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
         .decoder(ArmorKeyPacket::new)
         .encoder(ArmorKeyPacket::toBytes)
         .consumerMainThread(ArmorKeyPacket::handle)
         .add();
      net.messageBuilder(MessageSwingArm.class, id(), NetworkDirection.PLAY_TO_SERVER)
         .decoder(MessageSwingArm::read)
         .encoder(MessageSwingArm::write)
         .consumerMainThread(MessageSwingArm.Handler::handle)
         .add();
      net.messageBuilder(MessageUpdateBossBar.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(MessageUpdateBossBar::read)
         .encoder(MessageUpdateBossBar::write)
         .consumerMainThread(MessageUpdateBossBar::handle)
         .add();
      net.messageBuilder(BossMessagePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(BossMessagePacket::new)
         .encoder(BossMessagePacket::toBytes)
         .consumerMainThread(BossMessagePacket::handle)
         .add();
      net.messageBuilder(SpectralBlinkTeleportPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(SpectralBlinkTeleportPacket::new)
         .encoder(SpectralBlinkTeleportPacket::toBytes)
         .consumerMainThread(SpectralBlinkTeleportPacket::handle)
         .add();
      net.messageBuilder(SpectralBlinkActivationPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(SpectralBlinkActivationPacket::new)
         .encoder(SpectralBlinkActivationPacket::toBytes)
         .consumerMainThread(SpectralBlinkActivationPacket::handle)
         .add();
      net.messageBuilder(OpenBossScreenPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(OpenBossScreenPacket::new)
         .encoder(OpenBossScreenPacket::toBytes)
         .consumerMainThread(OpenBossScreenPacket::handle)
         .add();
      net.messageBuilder(StartBossBattlePacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
         .decoder(StartBossBattlePacket::new)
         .encoder(StartBossBattlePacket::toBytes)
         .consumerMainThread(StartBossBattlePacket::handle)
         .add();
      net.messageBuilder(ForceLookAtPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(ForceLookAtPacket::new)
         .encoder(ForceLookAtPacket::toBytes)
         .consumerMainThread(ForceLookAtPacket::handle)
         .add();
      net.messageBuilder(AcidicExplosionParticlesPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(AcidicExplosionParticlesPacket::new)
         .encoder(AcidicExplosionParticlesPacket::toBytes)
         .consumerMainThread(AcidicExplosionParticlesPacket::handle)
         .add();
      net.messageBuilder(AquaExplosionParticlesPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(AquaExplosionParticlesPacket::new)
         .encoder(AquaExplosionParticlesPacket::toBytes)
         .consumerMainThread(AquaExplosionParticlesPacket::handle)
         .add();
      net.messageBuilder(ReversalOverlayPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .encoder(ReversalOverlayPacket::toBytes)
         .decoder(ReversalOverlayPacket::new)
         .consumerMainThread(ReversalOverlayPacket::handle)
         .add();
      net.messageBuilder(ParryEffectPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .encoder(ParryEffectPacket::toBytes)
         .decoder(ParryEffectPacket::new)
         .consumerMainThread(ParryEffectPacket::handle)
         .add();
      net.messageBuilder(ClientboundSpawnChargingTrailParticle.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(ClientboundSpawnChargingTrailParticle::new)
         .encoder(ClientboundSpawnChargingTrailParticle::toBytes)
         .consumerMainThread(ClientboundSpawnChargingTrailParticle::handle)
         .add();
      net.messageBuilder(DialoguePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(DialoguePacket::new)
         .encoder(DialoguePacket::toBytes)
         .consumerMainThread(DialoguePacket::handle)
         .add();
      net.messageBuilder(SyncStoryProgressionPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(SyncStoryProgressionPacket::new)
         .encoder(SyncStoryProgressionPacket::toBytes)
         .consumerMainThread(SyncStoryProgressionPacket::handle)
         .add();
      net.messageBuilder(RequestStoryProgressionSyncPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
         .decoder(RequestStoryProgressionSyncPacket::new)
         .encoder(RequestStoryProgressionSyncPacket::toBytes)
         .consumerMainThread(RequestStoryProgressionSyncPacket::handle)
         .add();
      net.messageBuilder(LetterboxPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(LetterboxPacket::new)
         .encoder(LetterboxPacket::toBytes)
         .consumerMainThread(LetterboxPacket::handle)
         .add();
      net.messageBuilder(OpenLabComputerPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(OpenLabComputerPacket::new)
         .encoder(OpenLabComputerPacket::toBytes)
         .consumerMainThread(OpenLabComputerPacket::handle)
         .add();
      net.messageBuilder(LabComputerVerifyPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
         .decoder(LabComputerVerifyPacket::new)
         .encoder(LabComputerVerifyPacket::toBytes)
         .consumerMainThread(LabComputerVerifyPacket::handle)
         .add();
      net.messageBuilder(OpenLabComputerPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(OpenLabComputerPacket::new)
         .encoder(OpenLabComputerPacket::toBytes)
         .consumerMainThread(OpenLabComputerPacket::handle)
         .add();
      net.messageBuilder(SystemHackCompletePacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
         .decoder(SystemHackCompletePacket::new)
         .encoder(SystemHackCompletePacket::toBytes)
         .consumerMainThread(SystemHackCompletePacket::handle)
         .add();
      net.messageBuilder(SyncSystemHackProgressPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(SyncSystemHackProgressPacket::new)
         .encoder(SyncSystemHackProgressPacket::toBytes)
         .consumerMainThread(SyncSystemHackProgressPacket::handle)
         .add();
      net.messageBuilder(SystemHackLootRequestPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
         .decoder(SystemHackLootRequestPacket::new)
         .encoder(SystemHackLootRequestPacket::toBytes)
         .consumerMainThread(SystemHackLootRequestPacket::handle)
         .add();
      net.messageBuilder(SystemHackLootPreviewPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(SystemHackLootPreviewPacket::new)
         .encoder(SystemHackLootPreviewPacket::toBytes)
         .consumerMainThread(SystemHackLootPreviewPacket::handle)
         .add();
      net.messageBuilder(ImpactFramePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .encoder(ImpactFramePacket::toBytes)
         .decoder(ImpactFramePacket::new)
         .consumerMainThread(ImpactFramePacket::handle)
         .add();
      net.messageBuilder(BossBreakPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .encoder(BossBreakPacket::toBytes)
         .decoder(BossBreakPacket::new)
         .consumerMainThread(BossBreakPacket::handle)
         .add();
      net.messageBuilder(ChallengeCompletePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .encoder(ChallengeCompletePacket::toBytes)
         .decoder(ChallengeCompletePacket::new)
         .consumerMainThread(ChallengeCompletePacket::handle)
         .add();
      net.messageBuilder(ChromaticAberrationPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(ChromaticAberrationPacket::new)
         .encoder(ChromaticAberrationPacket::toBytes)
         .consumerMainThread(ChromaticAberrationPacket::handle)
         .add();
      net.messageBuilder(GradientCinematicPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(GradientCinematicPacket::new)
         .encoder(GradientCinematicPacket::toBytes)
         .consumerMainThread(GradientCinematicPacket::handle)
         .add();
      net.messageBuilder(ElectricalGlitchPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(ElectricalGlitchPacket::new)
         .encoder(ElectricalGlitchPacket::toBytes)
         .consumerMainThread(ElectricalGlitchPacket::handle)
         .add();
      net.messageBuilder(HeatHazePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(HeatHazePacket::new)
         .encoder(HeatHazePacket::toBytes)
         .consumerMainThread(HeatHazePacket::handle)
         .add();
      net.messageBuilder(RadialBlurPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(RadialBlurPacket::new)
         .encoder(RadialBlurPacket::toBytes)
         .consumerMainThread(RadialBlurPacket::handle)
         .add();
      net.messageBuilder(WaterDistortionPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .decoder(WaterDistortionPacket::new)
         .encoder(WaterDistortionPacket::toBytes)
         .consumerMainThread(WaterDistortionPacket::handle)
         .add();
      net.messageBuilder(ExplosionBurstPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .encoder(ExplosionBurstPacket::toBytes)
         .decoder(ExplosionBurstPacket::new)
         .consumerMainThread(ExplosionBurstPacket::handle)
         .add();
      net.messageBuilder(ImplosionBurstPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
         .encoder(ImplosionBurstPacket::toBytes)
         .decoder(ImplosionBurstPacket::new)
         .consumerMainThread(ImplosionBurstPacket::handle)
         .add();
   }

   public static <MSG> void sendToServer(MSG message) {
      INSTANCE.sendToServer(message);
   }

   public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
      INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
   }

   public static <MSG> void sendToAllPlayers(MSG message) {
      INSTANCE.send(PacketDistributor.ALL.noArg(), message);
   }

   public static <MSG> void sendMSGToAll(MSG message) {
      sendToAllPlayers(message);
   }

   public static <MSG> void sendNonLocal(MSG message, ServerPlayer player) {
      sendToPlayer(message, player);
   }

   public static <MSG> void sendMSGToServer(MSG message) {
      sendToServer(message);
   }

   public static <MSG> void sendToPlayersTrackingEntity(Entity entity, MSG message) {
      INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), message);
   }

   public static <MSG> void sendToPlayersTrackingEntityAndSelf(Entity entity, MSG message) {
      sendToPlayersTrackingEntity(entity, message);
      if (entity instanceof ServerPlayer serverPlayer) {
         sendToPlayer(message, serverPlayer);
      }
   }

   public static void sendBossMessage(ServerPlayer player, Component message, int backgroundColor, int duration, boolean refresh, boolean forceIntroAnimation) {
      BossMessagePacket packet = new BossMessagePacket(message, backgroundColor, duration, refresh, forceIntroAnimation);
      sendToPlayer(packet, player);
   }

   public static void sendBossMessageToRange(
      Entity source, Component message, int backgroundColor, int duration, double radius, boolean refresh, boolean forceIntroAnimation
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius))
            .forEach(player -> sendBossMessage(player, message, backgroundColor, duration, refresh, forceIntroAnimation));
      }
   }

   public static void sendBossMessage(ServerPlayer player, Component message, int backgroundColor, int duration, boolean refresh) {
      sendBossMessage(player, message, backgroundColor, duration, refresh, false);
   }

   public static void sendBossMessageToRange(Entity source, Component message, int backgroundColor, int duration, double radius, boolean refresh) {
      sendBossMessageToRange(source, message, backgroundColor, duration, radius, refresh, false);
   }

   public static void sendDialogue(ServerPlayer player, String characterId, Component message, int durationTicks) {
      sendToPlayer(new DialoguePacket(characterId, message, durationTicks), player);
   }

   public static void sendDialogueToRange(Entity source, String characterId, Component message, int durationTicks, double radius) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius))
            .forEach(player -> sendDialogue(player, characterId, message, durationTicks));
      }
   }

   public static void sendLetterbox(ServerPlayer player, int intro, int hold, int outro, float fill) {
      sendToPlayer(new LetterboxPacket(intro, hold, outro, fill), player);
   }

   public static void sendLetterboxToRange(Entity source, int intro, int hold, int outro, float fill, double radius) {
      if (!source.level().isClientSide) {
         source.level().getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius)).forEach(player -> sendLetterbox(player, intro, hold, outro, fill));
      }
   }

   public static void sendBossBreak(ServerPlayer player, float intensity) {
      sendToPlayer(new BossBreakPacket(intensity), player);
   }

   public static void sendBossBreakToRange(Entity source, float intensity, double radius) {
      if (!source.level().isClientSide) {
         source.level().getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius)).forEach(player -> sendBossBreak(player, intensity));
      }
   }

   public static void sendChallengeComplete(ServerPlayer player, Component leftWord, Component rightWord, int timeTicks, int accentColor, int duration) {
      sendToPlayer(new ChallengeCompletePacket(leftWord, rightWord, timeTicks, accentColor, duration), player);
   }

   public static void sendChallengeCompleteToRange(
      Entity source, Component leftWord, Component rightWord, int timeTicks, int accentColor, int duration, double radius
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius))
            .forEach(player -> sendChallengeComplete(player, leftWord, rightWord, timeTicks, accentColor, duration));
      }
   }

   public static void sendImpactFrame(ServerPlayer player, List<ImpactFramePacket.Frame> frames) {
      sendToPlayer(new ImpactFramePacket(frames), player);
   }

   public static void sendImpactFrameToRange(Entity source, float radius, List<ImpactFramePacket.Frame> frames) {
      if (!source.level().isClientSide) {
         source.level().getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate((double)radius)).forEach(player -> sendImpactFrame(player, frames));
      }
   }

   public static void sendChromaticAberration(
      ServerPlayer player, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      sendToPlayer(new ChromaticAberrationPacket(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff), player);
   }

   public static void sendChromaticAberrationToRange(
      Entity source, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate((double)radius))
            .forEach(player -> sendChromaticAberration(player, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff));
      }
   }

   public static void sendGradientCinematic(
      ServerPlayer player, Vec3 position, float radius, float intensity, int introDuration, int peakDuration, int outroDuration
   ) {
      sendToPlayer(new GradientCinematicPacket(position, radius, intensity, introDuration, peakDuration, outroDuration), player);
   }

   public static void sendGradientCinematicToRange(
      Entity source, Vec3 position, float radius, float intensity, int introDuration, int peakDuration, int outroDuration
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate((double)radius))
            .forEach(player -> sendGradientCinematic(player, position, radius, intensity, introDuration, peakDuration, outroDuration));
      }
   }

   public static void sendElectricalGlitch(
      ServerPlayer player,
      Vec3 position,
      float radius,
      float intensity,
      int fadeInDuration,
      int peakDuration,
      int fadeOutDuration,
      boolean distanceFalloff,
      float flickerIntensity
   ) {
      sendToPlayer(
         new ElectricalGlitchPacket(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, flickerIntensity), player
      );
   }

   public static void sendElectricalGlitchToRange(
      Entity source,
      Vec3 position,
      float radius,
      float intensity,
      int fadeInDuration,
      int peakDuration,
      int fadeOutDuration,
      boolean distanceFalloff,
      float flickerIntensity
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate((double)radius))
            .forEach(
               player -> sendElectricalGlitch(
                     player, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, flickerIntensity
                  )
            );
      }
   }

   public static void sendHeatHaze(
      ServerPlayer player, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      sendToPlayer(new HeatHazePacket(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff), player);
   }

   public static void sendHeatHazeToRange(
      Entity source, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate((double)radius))
            .forEach(player -> sendHeatHaze(player, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff));
      }
   }

   public static void sendRadialBlur(
      ServerPlayer player,
      Vec3 position,
      float radius,
      float intensity,
      int fadeInDuration,
      int peakDuration,
      int fadeOutDuration,
      boolean distanceFalloff,
      float waveSpeed,
      float waveCount
   ) {
      sendToPlayer(
         new RadialBlurPacket(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, waveSpeed, waveCount), player
      );
   }

   public static void sendRadialBlur(
      ServerPlayer player, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      sendRadialBlur(player, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, 2.5F, 3.0F);
   }

   public static void sendRadialBlurToRange(
      Entity source,
      Vec3 position,
      float radius,
      float intensity,
      int fadeInDuration,
      int peakDuration,
      int fadeOutDuration,
      boolean distanceFalloff,
      float waveSpeed,
      float waveCount
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate((double)radius))
            .forEach(
               player -> sendRadialBlur(
                     player, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, waveSpeed, waveCount
                  )
            );
      }
   }

   public static void sendRadialBlurToRange(
      Entity source, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      sendRadialBlurToRange(source, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, 2.5F, 3.0F);
   }

   public static void sendWaterDistortion(
      ServerPlayer player, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      sendToPlayer(new WaterDistortionPacket(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff), player);
   }

   public static void sendWaterDistortionToRange(
      Entity source, Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate((double)radius))
            .forEach(player -> sendWaterDistortion(player, position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff));
      }
   }

   public static void sendExplosionBurst(
      ServerPlayer player, Vec3 position, float radius, int durationTicks, int color, boolean flash, float flashRadius, int flashColor
   ) {
      sendToPlayer(new ExplosionBurstPacket(position, radius, durationTicks, color, flash, flashRadius, flashColor), player);
   }

   public static void sendExplosionBurstToRange(Level level, Vec3 position, double trackRange, float radius, int durationTicks, int color) {
      if (!level.isClientSide) {
         level.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(position, trackRange * 2.0, trackRange * 2.0, trackRange * 2.0))
            .forEach(player -> sendExplosionBurst(player, position, radius, durationTicks, color, false, 0.0F, 0));
      }
   }

   public static void sendExplosionBurstToRange(
      Level level, Vec3 position, double trackRange, float radius, int durationTicks, int color, boolean flash, float flashRadius, int flashColor
   ) {
      if (!level.isClientSide) {
         level.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(position, trackRange * 2.0, trackRange * 2.0, trackRange * 2.0))
            .forEach(player -> sendExplosionBurst(player, position, radius, durationTicks, color, flash, flashRadius, flashColor));
      }
   }

   public static void sendImplosionBurst(
      ServerPlayer player, Vec3 position, float radius, int durationTicks, int color, boolean flash, float flashRadius, int flashColor
   ) {
      sendToPlayer(new ImplosionBurstPacket(position, radius, durationTicks, color, flash, flashRadius, flashColor), player);
   }

   public static void sendImplosionBurstToRange(Level level, Vec3 position, double trackRange, float radius, int durationTicks, int color) {
      if (!level.isClientSide) {
         level.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(position, trackRange * 2.0, trackRange * 2.0, trackRange * 2.0))
            .forEach(player -> sendImplosionBurst(player, position, radius, durationTicks, color, false, 0.0F, 0));
      }
   }

   public static void sendImplosionBurstToRange(
      Level level, Vec3 position, double trackRange, float radius, int durationTicks, int color, boolean flash, float flashRadius, int flashColor
   ) {
      if (!level.isClientSide) {
         level.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(position, trackRange * 2.0, trackRange * 2.0, trackRange * 2.0))
            .forEach(player -> sendImplosionBurst(player, position, radius, durationTicks, color, flash, flashRadius, flashColor));
      }
   }
   public static void registerPayloads(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
      if (INSTANCE != null) {
         INSTANCE.registerPayloads(event);
      }
   }
}
