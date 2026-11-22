package com.gametechbc.traveloptics.particle.reaction_text;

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

public class ReactionTextParticleOptions implements ParticleOptions {
   private final String text;
   private final int colorStart;
   private final int colorEnd;
   private final float size;
   private final int duration;
   private final float startScale;
   private final int introTicks;
   public static final MapCodec<ReactionTextParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               Codec.STRING.fieldOf("text").forGetter(ReactionTextParticleOptions::getText),
               Codec.INT.fieldOf("color_start").forGetter(ReactionTextParticleOptions::getColorStart),
               Codec.INT.fieldOf("color_end").forGetter(ReactionTextParticleOptions::getColorEnd),
               Codec.FLOAT.fieldOf("size").forGetter(ReactionTextParticleOptions::getSize),
               Codec.INT.fieldOf("duration").forGetter(ReactionTextParticleOptions::getDuration),
               Codec.FLOAT.fieldOf("start_scale").forGetter(ReactionTextParticleOptions::getStartScale),
               Codec.INT.fieldOf("intro_ticks").forGetter(ReactionTextParticleOptions::getIntroTicks)
            )
            .apply(instance, ReactionTextParticleOptions::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ReactionTextParticleOptions> STREAM_CODEC = StreamCodec.of(
      (buf, value) -> value.writeToNetwork(buf),
      buf -> new ReactionTextParticleOptions(
            buf.readUtf(), buf.readInt(), buf.readInt(), buf.readFloat(), buf.readInt(), buf.readFloat(), buf.readInt()
         )
   );

   public ReactionTextParticleOptions(String text, int colorStart, int colorEnd, float size, int duration, float startScale, int introTicks) {
      this.text = text;
      this.colorStart = colorStart;
      this.colorEnd = colorEnd;
      this.size = Math.max(0.1F, size);
      this.duration = Math.max(1, duration);
      this.startScale = Math.max(1.0F, startScale);
      this.introTicks = Math.max(1, introTicks);
   }

   public String getText() {
      return this.text;
   }

   public int getColorStart() {
      return this.colorStart;
   }

   public int getColorEnd() {
      return this.colorEnd;
   }

   public float getSize() {
      return this.size;
   }

   public int getDuration() {
      return this.duration;
   }

   public float getStartScale() {
      return this.startScale;
   }

   public int getIntroTicks() {
      return this.introTicks;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
      buffer.writeUtf(this.text);
      buffer.writeInt(this.colorStart);
      buffer.writeInt(this.colorEnd);
      buffer.writeFloat(this.size);
      buffer.writeInt(this.duration);
      buffer.writeFloat(this.startScale);
      buffer.writeInt(this.introTicks);
   }

   public String writeToString() {
      return String.format(
         Locale.ROOT,
         "%s \"%s\" %d %d %.2f %d %.2f %d",
         BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()),
         this.text,
         this.colorStart,
         this.colorEnd,
         this.size,
         this.duration,
         this.startScale,
         this.introTicks
      );
   }

   @NotNull
   public ParticleType<ReactionTextParticleOptions> getType() {
      return (ParticleType<ReactionTextParticleOptions>)TravelopticsParticles.REACTION_TEXT.get();
   }
}
