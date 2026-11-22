package com.gametechbc.traveloptics.particle.charging_trail_depth;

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

public class ChargingTrailDepthParticleOptions implements ParticleOptions {
   private static final float DEFAULT_THICKNESS = 1.0F;
   private final float r;
   private final float g;
   private final float b;
   private final int lifetime;
   private final boolean curved;
   private final boolean preservePath;
   private final float thickness;
   public static final MapCodec<ChargingTrailDepthParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               Codec.FLOAT.fieldOf("r").forGetter(ChargingTrailDepthParticleOptions::getR),
               Codec.FLOAT.fieldOf("g").forGetter(ChargingTrailDepthParticleOptions::getG),
               Codec.FLOAT.fieldOf("b").forGetter(ChargingTrailDepthParticleOptions::getB),
               Codec.INT.fieldOf("lifetime").forGetter(ChargingTrailDepthParticleOptions::getLifetime),
               Codec.BOOL.fieldOf("curved").forGetter(ChargingTrailDepthParticleOptions::isCurved),
               Codec.BOOL.fieldOf("preservePath").forGetter(ChargingTrailDepthParticleOptions::isPreservePath),
               Codec.FLOAT.optionalFieldOf("thickness", 1.0F).forGetter(ChargingTrailDepthParticleOptions::getThickness)
            )
            .apply(instance, ChargingTrailDepthParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ChargingTrailDepthParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new ChargingTrailDepthParticleOptions(
         buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readBoolean(), buf.readBoolean(), buf.readFloat()
      )
   );

   public ChargingTrailDepthParticleOptions(float r, float g, float b, int lifetime, boolean curved, boolean preservePath) {
      this(r, g, b, lifetime, curved, preservePath, 1.0F);
   }

   public ChargingTrailDepthParticleOptions(float r, float g, float b, int lifetime, boolean curved, boolean preservePath, float thickness) {
      this.r = r;
      this.g = g;
      this.b = b;
      this.lifetime = Math.max(1, lifetime);
      this.curved = curved;
      this.preservePath = preservePath;
      this.thickness = Math.max(0.1F, thickness);
   }

   public float getR() {
      return this.r;
   }

   public float getG() {
      return this.g;
   }

   public float getB() {
      return this.b;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public boolean isCurved() {
      return this.curved;
   }

   public boolean isPreservePath() {
      return this.preservePath;
   }

   public float getThickness() {
      return this.thickness;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeFloat(this.r);
      buffer.writeFloat(this.g);
      buffer.writeFloat(this.b);
      buffer.writeInt(this.lifetime);
      buffer.writeBoolean(this.curved);
      buffer.writeBoolean(this.preservePath);
      buffer.writeFloat(this.thickness);
   }

   public String writeToString() {
      return String.format(
         Locale.ROOT,
         "%s %.2f %.2f %.2f %d %b %b %.2f",
         BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()),
         this.r,
         this.g,
         this.b,
         this.lifetime,
         this.curved,
         this.preservePath,
         this.thickness
      );
   }

   @NotNull
   public ParticleType<?> getType() {
      return (ParticleType<?>)TravelopticsParticles.CHARGING_TRAIL_DEPTH.get();
   }
}
