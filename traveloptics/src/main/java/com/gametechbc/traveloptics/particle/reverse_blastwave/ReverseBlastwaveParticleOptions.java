package com.gametechbc.traveloptics.particle.reverse_blastwave;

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

public class ReverseBlastwaveParticleOptions implements ParticleOptions {
   private final Vector3f color;
   private float scale;
   public static final MapCodec<ReverseBlastwaveParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      p_175793_ -> p_175793_.group(
               ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(p_175797_ -> p_175797_.color),
               Codec.FLOAT.fieldOf("scale").forGetter(p_175795_ -> p_175795_.scale)
            )
            .apply(p_175793_, ReverseBlastwaveParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ReverseBlastwaveParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new ReverseBlastwaveParticleOptions(new org.joml.Vector3f(buf.readFloat(), buf.readFloat(), buf.readFloat()), buf.readFloat())
   );

   public ReverseBlastwaveParticleOptions(Vector3f color, float scale) {
      this.color = color;
      this.scale = scale;
   }

   public float getScale() {
      return this.scale;
   }

   public void writeToNetwork(FriendlyByteBuf pBuffer) {
      pBuffer.writeFloat(this.color.x());
      pBuffer.writeFloat(this.color.y());
      pBuffer.writeFloat(this.color.z());
      pBuffer.writeFloat(this.scale);
   }

   @NotNull
   public Vector3f getColor() {
      return this.color;
   }

   public ParticleType<ReverseBlastwaveParticleOptions> getType() {
      return (ParticleType<ReverseBlastwaveParticleOptions>)TravelopticsParticles.REVERSE_BLASTWAVE.get();
   }
}
