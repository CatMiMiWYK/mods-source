package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.shaders.ExplosionBurstHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import com.gametechbc.traveloptics.network.compat.Context;

public class ExplosionBurstPacket {
   private final double x;
   private final double y;
   private final double z;
   private final float radius;
   private final int durationTicks;
   private final int color;
   private final boolean flash;
   private final float flashRadius;
   private final int flashColor;

   public ExplosionBurstPacket(Vec3 position, float radius, int durationTicks, int color, boolean flash, float flashRadius, int flashColor) {
      this.x = position.x;
      this.y = position.y;
      this.z = position.z;
      this.radius = radius;
      this.durationTicks = durationTicks;
      this.color = color;
      this.flash = flash;
      this.flashRadius = flashRadius;
      this.flashColor = flashColor;
   }

   public ExplosionBurstPacket(FriendlyByteBuf buf) {
      this.x = buf.readDouble();
      this.y = buf.readDouble();
      this.z = buf.readDouble();
      this.radius = buf.readFloat();
      this.durationTicks = buf.readVarInt();
      this.color = buf.readInt();
      this.flash = buf.readBoolean();
      this.flashRadius = buf.readFloat();
      this.flashColor = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeDouble(this.x);
      buf.writeDouble(this.y);
      buf.writeDouble(this.z);
      buf.writeFloat(this.radius);
      buf.writeVarInt(this.durationTicks);
      buf.writeInt(this.color);
      buf.writeBoolean(this.flash);
      buf.writeFloat(this.flashRadius);
      buf.writeInt(this.flashColor);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(
         () -> ExplosionBurstHandler.trigger(
               new Vec3(this.x, this.y, this.z), this.radius, this.durationTicks, this.color, this.flash, this.flashRadius, this.flashColor
            )
      );
      context.setPacketHandled(true);
      return true;
   }
}
