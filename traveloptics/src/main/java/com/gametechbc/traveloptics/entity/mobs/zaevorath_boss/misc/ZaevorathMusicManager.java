package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber({Dist.CLIENT})
public class ZaevorathMusicManager {
   private static final SoundSource SOUND_SOURCE = SoundSource.RECORDS;
   private static final int INTRO_LENGTH_TICKS = 505;
   private static final int HANDOFF_LEAD_TICKS = 2;
   private static final int INTRO_FADE_IN_TICKS = 20;
   private static final int LOOP_LENGTH_TICKS = 2715;
   private static final int LOOP_CROSSFADE_TICKS = 40;
   private static final int STARTUP_GRACE_TICKS = 40;
   private static final float TRANSITION_VOLUME = 0.3F;
   @Nullable
   private static ZaevorathMusicManager INSTANCE;
   private final ZaevorathBossEntity boss;
   private final SoundManager soundManager;
   private final ZaevorathSoundInstance introMusic;
   private ZaevorathSoundInstance loopMusic;
   private boolean playingLoop;
   private boolean stopping;
   private boolean finished;
   private int managerTicks;
   private int loopTicks;

   private ZaevorathMusicManager(ZaevorathBossEntity boss) {
      this.boss = boss;
      this.soundManager = Minecraft.getInstance().getSoundManager();
      this.introMusic = new ZaevorathSoundInstance((SoundEvent)TravelopticsSounds.ZAEVORATH_MUSIC_START.get(), SOUND_SOURCE, 20);
      this.soundManager.play(this.introMusic);
   }

   public static void createOrResumeInstance(ZaevorathBossEntity boss) {
      if (INSTANCE == null || INSTANCE.finished || !INSTANCE.boss.getUUID().equals(boss.getUUID())) {
         if (INSTANCE != null) {
            INSTANCE.stopMusic();
         }

         INSTANCE = new ZaevorathMusicManager(boss);
      }
   }

   public static void stop(ZaevorathBossEntity boss) {
      if (INSTANCE != null && INSTANCE.boss.getUUID().equals(boss.getUUID())) {
         INSTANCE.stopMusic();
      }
   }

   public static void hardStop() {
      if (INSTANCE != null) {
         INSTANCE.stopMusic();
         INSTANCE = null;
      }
   }

   @SubscribeEvent
   public static void clientTick(ClientTickEvent.Post event) {
      if (INSTANCE != null && !Minecraft.getInstance().isPaused()) {
         INSTANCE.tick();
         if (INSTANCE.finished) {
            INSTANCE = null;
         }
      }
   }

   @SubscribeEvent
   public static void onLoggingOut(LoggingOut event) {
      hardStop();
   }

   private void tick() {
      this.managerTicks++;
      if (!this.stopping && (this.boss.isRemoved() || this.boss.isDeadOrDying())) {
         this.stopMusic();
      }

      if (!this.stopping) {
         if (!this.playingLoop && this.shouldHandOffToLoop()) {
            this.startLoop(0);
         }

         if (this.playingLoop) {
            this.loopTicks++;
            if (this.loopTicks >= 2675) {
               this.crossfadeIntoNextLoop();
            } else {
               this.restartLoopIfDropped();
            }
         }

         this.updateDucking();
      } else {
         if (this.introMusic.isStopped() && (this.loopMusic == null || this.loopMusic.isStopped())) {
            this.finished = true;
         }
      }
   }

   private boolean shouldHandOffToLoop() {
      return this.introMusic.getTicksPlayed() >= 503
         ? true
         : this.managerTicks > 40 && (this.introMusic.isStopped() || !this.soundManager.isActive(this.introMusic));
   }

   private void startLoop(int fadeInTicks) {
      this.loopMusic = new ZaevorathSoundInstance((SoundEvent)TravelopticsSounds.ZAEVORATH_MUSIC_LOOP.get(), SOUND_SOURCE, fadeInTicks);
      this.soundManager.play(this.loopMusic);
      this.playingLoop = true;
      this.loopTicks = 0;
   }

   private void crossfadeIntoNextLoop() {
      this.loopMusic.triggerStop();
      this.startLoop(40);
   }

   private void restartLoopIfDropped() {
      if (this.loopTicks >= 40 && !this.loopMusic.isStopping()) {
         if (this.loopMusic.isStopped() || !this.soundManager.isActive(this.loopMusic)) {
            this.startLoop(40);
         }
      }
   }

   private void updateDucking() {
      float target = this.boss.isPhaseTransitioning() ? 0.3F : 1.0F;
      if (this.playingLoop) {
         this.loopMusic.setTargetVolume(target);
      } else {
         this.introMusic.setTargetVolume(target);
      }
   }

   private void stopMusic() {
      this.stopping = true;
      this.introMusic.triggerStop();
      if (this.loopMusic != null) {
         this.loopMusic.triggerStop();
      }
   }
}
