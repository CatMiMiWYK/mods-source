package com.gametechbc.traveloptics.particle.jump_indicator;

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

public class JumpIndicatorParticleOptions implements ParticleOptions {
   private final float size;
   private final int lifetime;
   private final int holdTicks;
   private final float spread;
   public static final MapCodec<JumpIndicatorParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               Codec.FLOAT.fieldOf("size").forGetter(JumpIndicatorParticleOptions::getSize),
               Codec.INT.fieldOf("lifetime").forGetter(JumpIndicatorParticleOptions::getLifetime),
               Codec.INT.fieldOf("hold_ticks").forGetter(JumpIndicatorParticleOptions::getHoldTicks),
               Codec.FLOAT.fieldOf("spread").forGetter(JumpIndicatorParticleOptions::getSpread)
            )
            .apply(instance, JumpIndicatorParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, JumpIndicatorParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new JumpIndicatorParticleOptions(buf.readFloat(), buf.readInt(), buf.readInt(), buf.readFloat())
   );

   public JumpIndicatorParticleOptions(float size, int lifetime, int holdTicks, float spread) {
      this.size = Math.max(0.1F, size);
      this.lifetime = Math.max(1, lifetime);
      this.holdTicks = Math.max(1, holdTicks);
      this.spread = Math.max(0.1F, spread);
   }

   public float getSize() {
      return this.size;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public int getHoldTicks() {
      return this.holdTicks;
   }

   public float getSpread() {
      return this.spread;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeFloat(this.size);
      buffer.writeInt(this.lifetime);
      buffer.writeInt(this.holdTicks);
      buffer.writeFloat(this.spread);
   }

   public String writeToString() {
      return String.format(
         Locale.ROOT, "%s %.2f %d %d %.2f", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.size, this.lifetime, this.holdTicks, this.spread
      );
   }

   @NotNull
   public ParticleType<JumpIndicatorParticleOptions> getType() {
      return (ParticleType<JumpIndicatorParticleOptions>)TravelopticsParticles.JUMP_INDICATOR.get();
   }
}
