package com.gametechbc.traveloptics.particle.animated_star;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

public class AnimatedStarLunaParticleOptions implements ParticleOptions {
   private final float size;
   private final int lifetime;
   public static final MapCodec<AnimatedStarLunaParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               Codec.FLOAT.fieldOf("size").forGetter(AnimatedStarLunaParticleOptions::getSize),
               Codec.INT.fieldOf("lifetime").forGetter(AnimatedStarLunaParticleOptions::getLifetime)
            )
            .apply(instance, AnimatedStarLunaParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, AnimatedStarLunaParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new AnimatedStarLunaParticleOptions(buf.readFloat(), buf.readInt())
   );

   public AnimatedStarLunaParticleOptions(float size, int lifetime) {
      this.size = Math.max(0.1F, size);
      this.lifetime = Math.max(1, lifetime);
   }

   public float getSize() {
      return this.size;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeFloat(this.size);
      buffer.writeInt(this.lifetime);
   }

   public String writeToString() {
      return String.format(Locale.ROOT, "%s %.2f %d", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.size, this.lifetime);
   }

   @NotNull
   public ParticleType<AnimatedStarLunaParticleOptions> getType() {
      return (ParticleType<AnimatedStarLunaParticleOptions>)TravelopticsParticles.ANIMATED_STAR_LUNA.get();
   }
}
