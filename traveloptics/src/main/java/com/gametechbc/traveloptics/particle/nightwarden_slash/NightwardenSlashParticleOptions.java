package com.gametechbc.traveloptics.particle.nightwarden_slash;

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
import org.jetbrains.annotations.NotNull;

public class NightwardenSlashParticleOptions implements ParticleOptions {
   public final float scale;
   public final float xf;
   public final float yf;
   public final float zf;
   public final boolean mirror;
   public final boolean vertical;
   public final int lifetime;
   public static MapCodec<NightwardenSlashParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      object -> object.group(
               Codec.FLOAT.fieldOf("xf").forGetter(p -> p.xf),
               Codec.FLOAT.fieldOf("yf").forGetter(p -> p.yf),
               Codec.FLOAT.fieldOf("zf").forGetter(p -> p.zf),
               Codec.BOOL.fieldOf("mirror").forGetter(p -> p.mirror),
               Codec.BOOL.fieldOf("vertical").forGetter(p -> p.vertical),
               Codec.FLOAT.fieldOf("scale").forGetter(p -> p.scale),
               Codec.INT.fieldOf("lifetime").forGetter(p -> p.lifetime)
            )
            .apply(object, NightwardenSlashParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, NightwardenSlashParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new NightwardenSlashParticleOptions(
            buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readBoolean(), buf.readFloat(), buf.readInt()
         )
   );

   public NightwardenSlashParticleOptions(float xf, float yf, float zf, boolean mirror, boolean vertical, float scale, int lifetime) {
      this.scale = scale;
      this.xf = xf;
      this.yf = yf;
      this.zf = zf;
      this.mirror = mirror;
      this.vertical = vertical;
      this.lifetime = lifetime;
   }

   @NotNull
   public ParticleType<?> getType() {
      return (ParticleType<?>)TravelopticsParticles.NIGHTWARDEN_SLASH_PARTICLE.get();
   }

   public void writeToNetwork(FriendlyByteBuf buf) {
      buf.writeFloat(this.xf);
      buf.writeFloat(this.yf);
      buf.writeFloat(this.zf);
      buf.writeBoolean(this.mirror);
      buf.writeBoolean(this.vertical);
      buf.writeFloat(this.scale);
      buf.writeInt(this.lifetime);
   }

   public String writeToString() {
      return "";
   }
}
