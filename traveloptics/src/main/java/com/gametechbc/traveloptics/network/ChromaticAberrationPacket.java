package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.shaders.ChromaticAberrationHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import com.gametechbc.traveloptics.network.compat.Context;

public class ChromaticAberrationPacket {
   private final double x;
   private final double y;
   private final double z;
   private final float radius;
   private final float intensity;
   private final int fadeInDuration;
   private final int peakDuration;
   private final int fadeOutDuration;
   private final boolean distanceFalloff;

   public ChromaticAberrationPacket(
      Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff
   ) {
      this.x = position.x;
      this.y = position.y;
      this.z = position.z;
      this.radius = radius;
      this.intensity = intensity;
      this.fadeInDuration = fadeInDuration;
      this.peakDuration = peakDuration;
      this.fadeOutDuration = fadeOutDuration;
      this.distanceFalloff = distanceFalloff;
   }

   public ChromaticAberrationPacket(FriendlyByteBuf buf) {
      this.x = buf.readDouble();
      this.y = buf.readDouble();
      this.z = buf.readDouble();
      this.radius = buf.readFloat();
      this.intensity = buf.readFloat();
      this.fadeInDuration = buf.readVarInt();
      this.peakDuration = buf.readVarInt();
      this.fadeOutDuration = buf.readVarInt();
      this.distanceFalloff = buf.readBoolean();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeDouble(this.x);
      buf.writeDouble(this.y);
      buf.writeDouble(this.z);
      buf.writeFloat(this.radius);
      buf.writeFloat(this.intensity);
      buf.writeVarInt(this.fadeInDuration);
      buf.writeVarInt(this.peakDuration);
      buf.writeVarInt(this.fadeOutDuration);
      buf.writeBoolean(this.distanceFalloff);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(
         () -> ChromaticAberrationHandler.trigger(
               new Vec3(this.x, this.y, this.z),
               this.radius,
               this.intensity,
               this.fadeInDuration,
               this.peakDuration,
               this.fadeOutDuration,
               this.distanceFalloff
            )
      );
      context.setPacketHandled(true);
      return true;
   }
}
