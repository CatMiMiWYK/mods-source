package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.util.TravelopticsClientHelper;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import com.gametechbc.traveloptics.network.compat.Context;

public class AcidicExplosionParticlesPacket {
   private final Vec3 pos;
   private final float radius;

   public AcidicExplosionParticlesPacket(Vec3 pos, float radius) {
      this.pos = pos;
      this.radius = radius;
   }

   public AcidicExplosionParticlesPacket(FriendlyByteBuf buf) {
      this.pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
      this.radius = buf.readFloat();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeDouble(this.pos.x);
      buf.writeDouble(this.pos.y);
      buf.writeDouble(this.pos.z);
      buf.writeFloat(this.radius);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context ctx = supplier.get();
      ctx.enqueueWork(() -> TravelopticsClientHelper.handleClientboundAcidicExplosion(this.pos, this.radius));
      return true;
   }
}
