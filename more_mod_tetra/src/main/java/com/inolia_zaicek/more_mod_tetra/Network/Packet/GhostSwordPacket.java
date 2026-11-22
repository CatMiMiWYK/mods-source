package com.inolia_zaicek.more_mod_tetra.Network.Packet;

import com.iafenvoy.iceandfire.entity.GhostSwordEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GhostSwordPacket(int nEffectLevel, int ubwEffectLevel) implements CustomPacketPayload {
   public static final Type<GhostSwordPacket> TYPE = new Type<>(
      ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "ghost_sword")
   );
   public static final StreamCodec<FriendlyByteBuf, GhostSwordPacket> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> {
         buf.writeInt(packet.nEffectLevel);
         buf.writeInt(packet.ubwEffectLevel);
      },
      buf -> new GhostSwordPacket(buf.readInt(), buf.readInt())
   );

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SuppressWarnings("unchecked")
   public static void handle(GhostSwordPacket msg, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (!ModList.get().isLoaded("iceandfire")) {
            return;
         }

         if (!(context.player() instanceof ServerPlayer player)) {
            return;
         }

         ItemStack mainHandItem = player.getMainHandItem();
         int effectLevel = msg.nEffectLevel;
         int ubwEffectLevel = msg.ubwEffectLevel;
         double power = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
         float speed = (float)player.getAttributeValue(Attributes.ATTACK_SPEED);
         player.playSound(SoundEvents.ZOMBIE_INFECT, 1.0F, 1.0F);
         EntityType<?> ghostSwordType = BuiltInRegistries.ENTITY_TYPE.get(
            ResourceLocation.fromNamespaceAndPath("iceandfire", "ghost_sword")
         );
         ItemStack ghostSwordItem = new ItemStack(
            BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("iceandfire", "ghost_sword"))
         );
         GhostSwordEntity shot = new GhostSwordEntity(
            (EntityType<? extends GhostSwordEntity>)ghostSwordType,
            player.level(),
            player,
            power * (effectLevel / 100.0),
            ghostSwordItem
         );
         if (ubwEffectLevel > 1) {
            shot.shootFromRotation(
               player,
               player.getXRot(),
               player.getYRot(),
               0.0F,
               1.0F + effectLevel / 600.0F + speed / 3.0F,
               Math.max(0.0F, 0.5F - effectLevel / 300.0F)
            );
         } else {
            shot.shootFromRotation(
               player, player.getXRot(), player.getYRot(), 0.0F, 1.0F + effectLevel / 600.0F, Math.max(0.0F, 0.5F - effectLevel / 300.0F)
            );
         }

         player.level().addFreshEntity(shot);
         mainHandItem.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
         int cooldown = (int)Math.min(12.0F, speed * 4.0F);
         if (ubwEffectLevel > 1) {
            player.getCooldowns().addCooldown(mainHandItem.getItem(), 20 - cooldown);
         } else {
            player.getCooldowns().addCooldown(mainHandItem.getItem(), 20);
         }
      });
   }
}
