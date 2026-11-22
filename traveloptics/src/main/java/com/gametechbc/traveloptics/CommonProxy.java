package com.gametechbc.traveloptics;

import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class CommonProxy {
   public void init() {
   }

   public Player getClientSidePlayer() {
      return null;
   }

   public void playTickableSound(LivingEntity source, SoundEvent soundEvent, @Nullable Predicate<LivingEntity> keepPlaying) {
      this.playTickableSound(source, soundEvent, keepPlaying, SoundSource.PLAYERS, 1.0F, 1.0F);
   }

   public void playTickableSound(
      LivingEntity source, SoundEvent soundEvent, @Nullable Predicate<LivingEntity> keepPlaying, SoundSource category, float volume, float pitch
   ) {
   }

   public void stopTickableSound(LivingEntity source, SoundEvent soundEvent) {
   }

   public void removeBossBarRender(UUID bossBar) {
   }

   public void setBossBarRender(UUID bossBar, int renderType) {
   }

   public Object getMobEffectIconProperties(ResourceLocation icon) {
      return null;
   }
}
