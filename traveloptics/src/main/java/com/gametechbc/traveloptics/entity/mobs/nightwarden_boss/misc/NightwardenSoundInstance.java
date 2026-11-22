package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class NightwardenSoundInstance extends AbstractTickableSoundInstance {
   private boolean starting = false;
   private boolean triggerEnd = false;
   private int transitionTicks;
   private static final int START_TRANSITION_TIME = 40;
   private static final int END_TRANSITION_TIME = 40;
   private static final float FADE_SPEED = 0.05F;
   private float targetVolume = 1.0F;

   protected NightwardenSoundInstance(SoundEvent soundEvent, SoundSource source, boolean loop) {
      super(soundEvent, source, SoundInstance.createUnseededRandom());
      this.attenuation = Attenuation.NONE;
      this.looping = loop;
      this.delay = 0;
      this.volume = 1.0F;
   }

   public void tick() {
      if (this.transitionTicks > 0) {
         this.transitionTicks--;
      }

      if (this.starting) {
         this.volume = 1.0F - (float)this.transitionTicks / 40.0F;
         if (this.transitionTicks == 0) {
            this.starting = false;
         }
      }

      if (this.triggerEnd) {
         this.volume = (float)this.transitionTicks / 40.0F;
         if (this.transitionTicks == 0) {
            this.stop();
         }
      }

      if (!this.starting && !this.triggerEnd) {
         if (Math.abs(this.volume - this.targetVolume) > 0.01F) {
            this.volume = this.volume + (this.targetVolume - this.volume) * 0.05F;
         } else {
            this.volume = this.targetVolume;
         }
      }
   }

   public boolean canStartSilent() {
      return true;
   }

   public void triggerStop() {
      this.triggerEnd = true;
      this.transitionTicks = (int)(40.0F * this.volume);
   }

   public void triggerStart() {
      this.triggerEnd = false;
      this.transitionTicks = (int)(40.0F * this.volume);
      this.starting = true;
   }

   public void setTargetVolume(float volume) {
      this.targetVolume = volume;
   }

   public float getTargetVolume() {
      return this.targetVolume;
   }
}
