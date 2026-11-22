package com.gametechbc.traveloptics.particle.glowing_enchantment;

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

public class GlowingEnchantmentParticleOptions implements ParticleOptions {
   private final Vector3f color;
   private final float scale;
   private final boolean fallAtEnd;
   private final int lifespan;
   public static final MapCodec<GlowingEnchantmentParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(o -> o.color),
               Codec.FLOAT.fieldOf("scale").forGetter(o -> o.scale),
               Codec.BOOL.fieldOf("fall_at_end").forGetter(o -> o.fallAtEnd),
               Codec.INT.fieldOf("lifespan").forGetter(o -> o.lifespan)
            )
            .apply(instance, GlowingEnchantmentParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, GlowingEnchantmentParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new GlowingEnchantmentParticleOptions(new Vector3f(buf.readFloat(), buf.readFloat(), buf.readFloat()), buf.readFloat(), buf.readBoolean(), buf.readInt())
   );

   public GlowingEnchantmentParticleOptions(Vector3f color, float scale, boolean fallAtEnd, int lifespan) {
      this.color = color;
      this.scale = scale;
      this.fallAtEnd = fallAtEnd;
      this.lifespan = Math.max(1, lifespan);
   }

   public float getScale() {
      return this.scale;
   }

   public boolean shouldFallAtEnd() {
      return this.fallAtEnd;
   }

   public int getLifespan() {
      return this.lifespan;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeFloat(this.color.x());
      buffer.writeFloat(this.color.y());
      buffer.writeFloat(this.color.z());
      buffer.writeFloat(this.scale);
      buffer.writeBoolean(this.fallAtEnd);
      buffer.writeInt(this.lifespan);
   }

   @NotNull
   public Vector3f getColor() {
      return this.color;
   }

   public ParticleType<GlowingEnchantmentParticleOptions> getType() {
      return (ParticleType<GlowingEnchantmentParticleOptions>)TravelopticsParticles.GLOWING_ENCHANT.get();
   }
}
