package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.capability.ClientStoryProgressionData;
import com.gametechbc.traveloptics.effects.flames_reborn.FlamesRebornHandler;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.gametechbc.traveloptics.network.compat.Context;

public class SyncStoryProgressionPacket {
   private final Set<ResourceLocation> killedEntityTypes;
   private final int echoPullPityCount;
   private final int echoBonusSpellPityCount;
   private final boolean echoLostFiftyFifty;
   private final Map<String, Integer> cooldowns;
   private final int reversalComboStacks;
   private final boolean blinkFallImmune;
   private final FlamesRebornHandler.RecordedPosition flamesRebornAnchor;
   private final float lingeringStrainDamage;
   private final int lingeringStrainInstalments;

   public SyncStoryProgressionPacket(
      Set<ResourceLocation> killedEntityTypes,
      int echoPullPityCount,
      int echoBonusSpellPityCount,
      boolean echoLostFiftyFifty,
      Map<String, Integer> cooldowns,
      int reversalComboStacks,
      boolean blinkFallImmune,
      FlamesRebornHandler.RecordedPosition flamesRebornAnchor,
      float lingeringStrainDamage,
      int lingeringStrainInstalments
   ) {
      this.killedEntityTypes = killedEntityTypes;
      this.echoPullPityCount = echoPullPityCount;
      this.echoBonusSpellPityCount = echoBonusSpellPityCount;
      this.echoLostFiftyFifty = echoLostFiftyFifty;
      this.cooldowns = cooldowns;
      this.reversalComboStacks = reversalComboStacks;
      this.blinkFallImmune = blinkFallImmune;
      this.flamesRebornAnchor = flamesRebornAnchor;
      this.lingeringStrainDamage = lingeringStrainDamage;
      this.lingeringStrainInstalments = lingeringStrainInstalments;
   }

   public SyncStoryProgressionPacket(FriendlyByteBuf buf) {
      int count = buf.readInt();
      this.killedEntityTypes = new HashSet<>(count);

      for (int i = 0; i < count; i++) {
         this.killedEntityTypes.add(buf.readResourceLocation());
      }

      this.echoPullPityCount = buf.readInt();
      this.echoBonusSpellPityCount = buf.readInt();
      this.echoLostFiftyFifty = buf.readBoolean();
      this.cooldowns = buf.readMap(HashMap::new, FriendlyByteBuf::readUtf, FriendlyByteBuf::readVarInt);
      this.reversalComboStacks = buf.readVarInt();
      this.blinkFallImmune = buf.readBoolean();
      if (buf.readBoolean()) {
         Vec3 position = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
         this.flamesRebornAnchor = new FlamesRebornHandler.RecordedPosition(position, buf.readResourceKey(Registries.DIMENSION), buf.readFloat());
      } else {
         this.flamesRebornAnchor = null;
      }

      this.lingeringStrainDamage = buf.readFloat();
      this.lingeringStrainInstalments = buf.readVarInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.killedEntityTypes.size());

      for (ResourceLocation key : this.killedEntityTypes) {
         buf.writeResourceLocation(key);
      }

      buf.writeInt(this.echoPullPityCount);
      buf.writeInt(this.echoBonusSpellPityCount);
      buf.writeBoolean(this.echoLostFiftyFifty);
      buf.writeMap(this.cooldowns, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeVarInt);
      buf.writeVarInt(this.reversalComboStacks);
      buf.writeBoolean(this.blinkFallImmune);
      buf.writeBoolean(this.flamesRebornAnchor != null);
      if (this.flamesRebornAnchor != null) {
         buf.writeDouble(this.flamesRebornAnchor.position().x);
         buf.writeDouble(this.flamesRebornAnchor.position().y);
         buf.writeDouble(this.flamesRebornAnchor.position().z);
         buf.writeResourceKey(this.flamesRebornAnchor.dimension());
         buf.writeFloat(this.flamesRebornAnchor.health());
      }

      buf.writeFloat(this.lingeringStrainDamage);
      buf.writeVarInt(this.lingeringStrainInstalments);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context ctx = supplier.get();
      ctx.enqueueWork(
         () -> ClientStoryProgressionData.handleSync(
               this.killedEntityTypes,
               this.echoPullPityCount,
               this.echoBonusSpellPityCount,
               this.echoLostFiftyFifty,
               this.cooldowns,
               this.reversalComboStacks,
               this.blinkFallImmune,
               this.flamesRebornAnchor,
               this.lingeringStrainDamage,
               this.lingeringStrainInstalments
            )
      );
      ctx.setPacketHandled(true);
      return true;
   }
}
