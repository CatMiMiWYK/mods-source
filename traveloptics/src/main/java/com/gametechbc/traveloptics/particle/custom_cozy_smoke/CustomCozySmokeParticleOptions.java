package com.gametechbc.traveloptics.particle.custom_cozy_smoke;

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

public class CustomCozySmokeParticleOptions implements ParticleOptions {
   private final float size;
   private final float gravity;
   private final int age;
   public static final MapCodec<CustomCozySmokeParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               Codec.FLOAT.fieldOf("size").forGetter(CustomCozySmokeParticleOptions::getSize),
               Codec.FLOAT.fieldOf("gravity").forGetter(CustomCozySmokeParticleOptions::getGravity),
               Codec.INT.fieldOf("age").forGetter(CustomCozySmokeParticleOptions::getAge)
            )
            .apply(instance, CustomCozySmokeParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, CustomCozySmokeParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new CustomCozySmokeParticleOptions(buf.readFloat(), buf.readFloat(), buf.readInt())
   );

   public CustomCozySmokeParticleOptions(float size, float gravity, int age) {
      this.size = Math.max(0.1F, size);
      this.gravity = gravity;
      this.age = Math.max(1, age);
   }

   public float getSize() {
      return this.size;
   }

   public float getGravity() {
      return this.gravity;
   }

   public int getAge() {
      return this.age;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeFloat(this.size);
      buffer.writeFloat(this.gravity);
      buffer.writeInt(this.age);
   }

   public String writeToString() {
      return String.format(Locale.ROOT, "%s %.2f %.2f %d", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.size, this.gravity, this.age);
   }

   @NotNull
   public ParticleType<?> getType() {
      return (ParticleType<?>)TravelopticsParticles.CUSTOM_COZY_SMOKE.get();
   }
}
