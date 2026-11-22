package com.gametechbc.traveloptics.particle.sleep_z;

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

public class SleepZParticleOptions implements ParticleOptions {
   public static final int DEFAULT_COLOR = 16777215;
   public static final float DEFAULT_SIZE = 1.0F;
   public static final float DEFAULT_RISE = 0.04F;
   public static final int DEFAULT_LIFETIME = 40;
   private final int color;
   private final float size;
   private final float riseSpeed;
   private final int lifetime;
   public static final MapCodec<SleepZParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               Codec.INT.fieldOf("color").forGetter(SleepZParticleOptions::getColor),
               Codec.FLOAT.fieldOf("size").forGetter(SleepZParticleOptions::getSize),
               Codec.FLOAT.fieldOf("rise_speed").forGetter(SleepZParticleOptions::getRiseSpeed),
               Codec.INT.fieldOf("lifetime").forGetter(SleepZParticleOptions::getLifetime)
            )
            .apply(instance, SleepZParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SleepZParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new SleepZParticleOptions(buf.readInt(), buf.readFloat(), buf.readFloat(), buf.readInt())
   );

   public SleepZParticleOptions(int color, float size, float riseSpeed, int lifetime) {
      this.color = color;
      this.size = Math.max(0.1F, size);
      this.riseSpeed = Math.max(0.001F, riseSpeed);
      this.lifetime = Math.max(1, lifetime);
   }

   public int getColor() {
      return this.color;
   }

   public float getSize() {
      return this.size;
   }

   public float getRiseSpeed() {
      return this.riseSpeed;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeInt(this.color);
      buffer.writeFloat(this.size);
      buffer.writeFloat(this.riseSpeed);
      buffer.writeInt(this.lifetime);
   }

   public String writeToString() {
      return String.format(
         Locale.ROOT, "%s %d %.2f %.4f %d", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.color, this.size, this.riseSpeed, this.lifetime
      );
   }

   @NotNull
   public ParticleType<SleepZParticleOptions> getType() {
      return (ParticleType<SleepZParticleOptions>)TravelopticsParticles.SLEEP_Z.get();
   }
}
