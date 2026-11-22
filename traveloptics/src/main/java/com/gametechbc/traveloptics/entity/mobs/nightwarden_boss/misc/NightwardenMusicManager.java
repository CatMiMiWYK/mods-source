package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber({Dist.CLIENT})
public class NightwardenMusicManager {
   @Nullable
   private static NightwardenMusicManager INSTANCE;
   static final SoundSource SOUND_SOURCE = SoundSource.RECORDS;
   NightwardenBossEntity boss;
   final SoundManager soundManager;
   NightwardenSoundInstance introMusic;
   NightwardenSoundInstance loopMusic;
   private boolean finishing = false;
   private boolean isPlayingLoop = false;
   private long introStartTime;
   private static final int INTRO_LENGTH_MILLIS = 3384;

   private NightwardenMusicManager(NightwardenBossEntity boss) {
      this.boss = boss;
      this.soundManager = Minecraft.getInstance().getSoundManager();
      this.introMusic = new NightwardenSoundInstance((SoundEvent)TravelopticsSounds.NIGHTWARDEN_MUSIC_START.get(), SOUND_SOURCE, false);
      this.loopMusic = new NightwardenSoundInstance((SoundEvent)TravelopticsSounds.NIGHTWARDEN_MUSIC_LOOP.get(), SOUND_SOURCE, true);
      this.startIntro();
   }

   private void startIntro() {
      this.soundManager.play(this.introMusic);
      this.introStartTime = System.currentTimeMillis();
   }

   @SubscribeEvent
   public static void clientTick(ClientTickEvent.Post event) {
      if (INSTANCE != null && !Minecraft.getInstance().isPaused()) {
         INSTANCE.tick();
      }
   }

   public static void createOrResumeInstance(NightwardenBossEntity boss) {
      if (INSTANCE == null || INSTANCE.isDone()) {
         INSTANCE = new NightwardenMusicManager(boss);
      }
   }

   public static void stop(NightwardenBossEntity boss) {
      if (INSTANCE != null && INSTANCE.boss.getUUID().equals(boss.getUUID())) {
         INSTANCE.stopMusic();
         INSTANCE.finishing = true;
      }
   }

   private void tick() {
      if (!this.isDone() && !this.finishing) {
         if (!this.boss.isDeadOrDying() && !this.boss.isRemoved()) {
            if (!this.isPlayingLoop && System.currentTimeMillis() >= this.introStartTime + 3384L) {
               this.startLoopMusic();
            }

            float phaseVolume = this.boss.isPhaseTransitioning() ? 0.3F : 1.0F;
            if (this.isPlayingLoop) {
               this.loopMusic.setTargetVolume(phaseVolume);
            } else {
               this.introMusic.setTargetVolume(phaseVolume);
            }
         } else {
            this.stopMusic();
            this.finishing = true;
         }
      }
   }

   private boolean isDone() {
      return this.isPlayingLoop && (this.loopMusic.isStopped() || !this.soundManager.isActive(this.loopMusic))
         || !this.isPlayingLoop && (this.introMusic.isStopped() || !this.soundManager.isActive(this.introMusic));
   }

   private void startLoopMusic() {
      this.soundManager.play(this.loopMusic);
      this.isPlayingLoop = true;
   }

   public void stopMusic() {
      if (this.isPlayingLoop) {
         this.loopMusic.triggerStop();
      } else {
         this.introMusic.triggerStop();
      }

      this.isPlayingLoop = false;
   }

   public static void hardStop() {
      if (INSTANCE != null) {
         INSTANCE.stopMusic();
         INSTANCE = null;
      }
   }
}
