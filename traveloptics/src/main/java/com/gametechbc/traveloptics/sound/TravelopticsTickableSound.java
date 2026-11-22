package com.gametechbc.traveloptics.sound;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class TravelopticsTickableSound extends AbstractTickableSoundInstance {
   private static final int KEEP_ALIVE_TICKS = 3;
   private static final Map<String, TravelopticsTickableSound> ACTIVE = new HashMap<>();
   private final LivingEntity source;
   private final Predicate<LivingEntity> keepPlaying;
   private int idleTicks;

   protected TravelopticsTickableSound(
      LivingEntity source, SoundEvent soundEvent, SoundSource category, @Nullable Predicate<LivingEntity> keepPlaying, float volume, float pitch
   ) {
      super(soundEvent, category, SoundInstance.createUnseededRandom());
      this.source = source;
      this.keepPlaying = keepPlaying;
      this.volume = volume;
      this.pitch = pitch;
      this.looping = true;
      this.delay = 0;
      this.attenuation = Attenuation.LINEAR;
      this.followSource();
   }

   public static void play(LivingEntity source, SoundEvent soundEvent, @Nullable Predicate<LivingEntity> keepPlaying) {
      play(source, soundEvent, keepPlaying, SoundSource.PLAYERS, 1.0F, 1.0F);
   }

   public static void play(
      LivingEntity source, SoundEvent soundEvent, @Nullable Predicate<LivingEntity> keepPlaying, SoundSource category, float volume, float pitch
   ) {
      if (source.level().isClientSide && !source.isSilent()) {
         String key = key(source, soundEvent);
         TravelopticsTickableSound active = ACTIVE.get(key);
         if (active != null && !active.isStopped()) {
            active.idleTicks = 0;
         } else {
            TravelopticsTickableSound sound = new TravelopticsTickableSound(source, soundEvent, category, keepPlaying, volume, pitch);
            ACTIVE.put(key, sound);
            Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
         }
      }
   }

   public static void stop(LivingEntity source, SoundEvent soundEvent) {
      if (source.level().isClientSide) {
         TravelopticsTickableSound sound = ACTIVE.remove(key(source, soundEvent));
         if (sound != null) {
            sound.stop();
         }
      }
   }

   public static boolean isPlaying(LivingEntity source, SoundEvent soundEvent) {
      if (!source.level().isClientSide) {
         return false;
      } else {
         TravelopticsTickableSound sound = ACTIVE.get(key(source, soundEvent));
         return sound != null && !sound.isStopped();
      }
   }

   public static void stopAll(Entity source) {
      if (source.level().isClientSide) {
         ACTIVE.values().removeIf(sound -> {
            if (sound.source.getId() != source.getId()) {
               return false;
            } else {
               sound.stop();
               return true;
            }
         });
      }
   }

   private static String key(LivingEntity source, SoundEvent soundEvent) {
      return source.getId() + "|" + soundEvent.getLocation();
   }

   public void tick() {
      if (this.source.isAlive() && (this.keepPlaying == null || this.keepPlaying.test(this.source))) {
         if (++this.idleTicks > 3) {
            this.stop();
         } else {
            this.followSource();
         }
      } else {
         this.stop();
      }
   }

   public boolean canPlaySound() {
      return !this.source.isSilent();
   }

   public boolean canStartSilent() {
      return true;
   }

   protected void followSource() {
      this.x = this.source.getX();
      this.y = this.source.getY() + (double)this.source.getBbHeight() * 0.5;
      this.z = this.source.getZ();
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      if (true) {
         ACTIVE.values().removeIf(AbstractTickableSoundInstance::isStopped);
      }
   }

   @SubscribeEvent
   public static void onLoggingOut(LoggingOut event) {
      clearAll();
   }

   @SubscribeEvent
   public static void onLevelUnload(Unload event) {
      if (event.getLevel().isClientSide()) {
         clearAll();
      }
   }

   private static void clearAll() {
      ACTIVE.values().forEach(rec$ -> rec$.stop());
      ACTIVE.clear();
   }
}
