package com.gametechbc.traveloptics.particle.colorful_bubble;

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

public class ColorfulBubbleParticleOptions implements ParticleOptions {
   private final Vector3f color;
   private final int lifetime;
   private final float quadSize;
   private final boolean shouldGlow;
   public static final MapCodec<ColorfulBubbleParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(o -> o.color),
               Codec.FLOAT.fieldOf("quad_size").forGetter(o -> o.quadSize),
               Codec.INT.fieldOf("lifetime").forGetter(o -> o.lifetime),
               Codec.BOOL.fieldOf("should_glow").forGetter(o -> o.shouldGlow)
            )
            .apply(instance, ColorfulBubbleParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ColorfulBubbleParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new ColorfulBubbleParticleOptions(new Vector3f(buf.readFloat(), buf.readFloat(), buf.readFloat()), buf.readFloat(), buf.readInt(), buf.readBoolean())
   );

   public ColorfulBubbleParticleOptions(Vector3f color, float quadSize, int lifetime, boolean shouldGlow) {
      this.color = color;
      this.lifetime = Math.max(1, lifetime);
      this.quadSize = quadSize;
      this.shouldGlow = shouldGlow;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public float getScale() {
      return this.quadSize;
   }

   public float getQuadSize() {
      return this.quadSize;
   }

   public boolean shouldGlow() {
      return this.shouldGlow;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeFloat(this.color.x());
      buffer.writeFloat(this.color.y());
      buffer.writeFloat(this.color.z());
      buffer.writeFloat(this.quadSize);
      buffer.writeInt(this.lifetime);
      buffer.writeBoolean(this.shouldGlow);
   }

   @NotNull
   public Vector3f getColor() {
      return this.color;
   }

   public ParticleType<ColorfulBubbleParticleOptions> getType() {
      return (ParticleType<ColorfulBubbleParticleOptions>)TravelopticsParticles.COLORFUL_BUBBLE.get();
   }
}
