package com.gametechbc.traveloptics;

import com.gametechbc.traveloptics.api.client.MobEffectIconExtension;
import com.gametechbc.traveloptics.sound.TravelopticsTickableSound;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientProxy extends CommonProxy {
   public static Map<UUID, Integer> bossBarRenderTypes = new HashMap<>();

   @Override
   public Player getClientSidePlayer() {
      return Minecraft.getInstance().player;
   }

   @Override
   public void playTickableSound(
      LivingEntity source, SoundEvent soundEvent, @Nullable Predicate<LivingEntity> keepPlaying, SoundSource category, float volume, float pitch
   ) {
      TravelopticsTickableSound.play(source, soundEvent, keepPlaying, category, volume, pitch);
   }

   @Override
   public void stopTickableSound(LivingEntity source, SoundEvent soundEvent) {
      TravelopticsTickableSound.stop(source, soundEvent);
   }

   @Override
   public void removeBossBarRender(UUID bossBar) {
      bossBarRenderTypes.remove(bossBar);
   }

   @Override
   public void setBossBarRender(UUID bossBar, int renderType) {
      bossBarRenderTypes.put(bossBar, renderType);
   }

   @Override
   public Object getMobEffectIconProperties(ResourceLocation icon) {
      return new MobEffectIconExtension(icon);
   }
}
