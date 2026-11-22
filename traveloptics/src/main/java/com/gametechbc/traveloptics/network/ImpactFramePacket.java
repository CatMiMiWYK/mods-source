package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.shaders.ImpactFrameHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class ImpactFramePacket {
   private final List<ImpactFramePacket.Frame> frames;

   public ImpactFramePacket(List<ImpactFramePacket.Frame> frames) {
      this.frames = frames;
   }

   public ImpactFramePacket(FriendlyByteBuf buf) {
      int count = buf.readVarInt();
      this.frames = new ArrayList<>(count);

      for (int i = 0; i < count; i++) {
         this.frames.add(new ImpactFramePacket.Frame(buf));
      }
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeVarInt(this.frames.size());

      for (ImpactFramePacket.Frame frame : this.frames) {
         frame.write(buf);
      }
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> ImpactFrameHandler.trigger(this.frames));
      context.setPacketHandled(true);
      return true;
   }

   public static class Frame {
      private final int highlight;
      private final int shadow;
      private float threshold = 0.5F;
      private float softness = 0.05F;
      private float colorBleed = 0.0F;
      private float aberration = 0.0F;
      private float streak = 0.0F;
      private float effectMix = 1.0F;

      private Frame(int highlight, int shadow) {
         this.highlight = highlight;
         this.shadow = shadow;
      }

      Frame(FriendlyByteBuf buf) {
         this.highlight = buf.readInt();
         this.shadow = buf.readInt();
         this.threshold = buf.readFloat();
         this.softness = buf.readFloat();
         this.colorBleed = buf.readFloat();
         this.aberration = buf.readFloat();
         this.streak = buf.readFloat();
         this.effectMix = buf.readFloat();
      }

      public static ImpactFramePacket.Frame of(int highlight, int shadow) {
         return new ImpactFramePacket.Frame(highlight, shadow);
      }

      void write(FriendlyByteBuf buf) {
         buf.writeInt(this.highlight);
         buf.writeInt(this.shadow);
         buf.writeFloat(this.threshold);
         buf.writeFloat(this.softness);
         buf.writeFloat(this.colorBleed);
         buf.writeFloat(this.aberration);
         buf.writeFloat(this.streak);
         buf.writeFloat(this.effectMix);
      }

      public ImpactFramePacket.Frame threshold(float threshold) {
         this.threshold = threshold;
         return this;
      }

      public ImpactFramePacket.Frame softness(float softness) {
         this.softness = softness;
         return this;
      }

      public ImpactFramePacket.Frame colorBleed(float colorBleed) {
         this.colorBleed = colorBleed;
         return this;
      }

      public ImpactFramePacket.Frame aberration(float aberration) {
         this.aberration = aberration;
         return this;
      }

      public ImpactFramePacket.Frame streak(float streak) {
         this.streak = streak;
         return this;
      }

      public ImpactFramePacket.Frame effectMix(float effectMix) {
         this.effectMix = effectMix;
         return this;
      }

      public int highlight() {
         return this.highlight;
      }

      public int shadow() {
         return this.shadow;
      }

      public float threshold() {
         return this.threshold;
      }

      public float softness() {
         return this.softness;
      }

      public float colorBleed() {
         return this.colorBleed;
      }

      public float aberration() {
         return this.aberration;
      }

      public float streak() {
         return this.streak;
      }

      public float effectMix() {
         return this.effectMix;
      }
   }
}
