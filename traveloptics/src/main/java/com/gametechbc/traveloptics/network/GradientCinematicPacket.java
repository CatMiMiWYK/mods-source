package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.shaders.GradientCinematicHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import com.gametechbc.traveloptics.network.compat.Context;

public class GradientCinematicPacket {
   private final double x;
   private final double y;
   private final double z;
   private final float radius;
   private final float intensity;
   private final int introDuration;
   private final int peakDuration;
   private final int outroDuration;

   public GradientCinematicPacket(Vec3 position, float radius, float intensity, int introDuration, int peakDuration, int outroDuration) {
      this.x = position.x;
      this.y = position.y;
      this.z = position.z;
      this.radius = radius;
      this.intensity = intensity;
      this.introDuration = introDuration;
      this.peakDuration = peakDuration;
      this.outroDuration = outroDuration;
   }

   public GradientCinematicPacket(FriendlyByteBuf buf) {
      this.x = buf.readDouble();
      this.y = buf.readDouble();
      this.z = buf.readDouble();
      this.radius = buf.readFloat();
      this.intensity = buf.readFloat();
      this.introDuration = buf.readVarInt();
      this.peakDuration = buf.readVarInt();
      this.outroDuration = buf.readVarInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeDouble(this.x);
      buf.writeDouble(this.y);
      buf.writeDouble(this.z);
      buf.writeFloat(this.radius);
      buf.writeFloat(this.intensity);
      buf.writeVarInt(this.introDuration);
      buf.writeVarInt(this.peakDuration);
      buf.writeVarInt(this.outroDuration);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(
         () -> GradientCinematicHandler.trigger(
               new Vec3(this.x, this.y, this.z), this.radius, this.intensity, this.introDuration, this.peakDuration, this.outroDuration
            )
      );
      context.setPacketHandled(true);
      return true;
   }
}
