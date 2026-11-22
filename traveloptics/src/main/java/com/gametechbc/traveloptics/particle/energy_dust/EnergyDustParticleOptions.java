package com.gametechbc.traveloptics.particle.energy_dust;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class EnergyDustParticleOptions implements ParticleOptions {
   private final Vector3f color;
   private final float scale;
   private final int lifetime;
   public static final MapCodec<EnergyDustParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(o -> o.color),
               Codec.FLOAT.fieldOf("scale").forGetter(EnergyDustParticleOptions::getScale),
               Codec.INT.fieldOf("lifetime").forGetter(EnergyDustParticleOptions::getLifetime)
            )
            .apply(instance, EnergyDustParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, EnergyDustParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new EnergyDustParticleOptions(new Vector3f(buf.readFloat(), buf.readFloat(), buf.readFloat()), buf.readFloat(), buf.readInt())
   );

   public EnergyDustParticleOptions(Vector3f color, float scale, int lifetime) {
      this.color = color;
      this.scale = scale;
      this.lifetime = Math.max(1, lifetime);
   }

   public float getScale() {
      return this.scale;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeFloat(this.color.x());
      buffer.writeFloat(this.color.y());
      buffer.writeFloat(this.color.z());
      buffer.writeFloat(this.scale);
      buffer.writeInt(this.lifetime);
   }

   @NotNull
   public Vector3f getColor() {
      return this.color;
   }

   public ParticleType<EnergyDustParticleOptions> getType() {
      return (ParticleType<EnergyDustParticleOptions>)TravelopticsParticles.ENERGY_DUST.get();
   }
}
