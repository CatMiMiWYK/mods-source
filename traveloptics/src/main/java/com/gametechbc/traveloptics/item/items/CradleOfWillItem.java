package com.gametechbc.traveloptics.item.items;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.L_Ender.cataclysm.entity.projectile.Eye_Of_Dungeon_Entity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.levelgen.structure.Structure;

public class CradleOfWillItem extends Item {
   private final TagKey<Structure> structureTag = TravelopticsTags.CRADLE_OF_WILL_DESTINATION;
   private final int red = TOGeneralUtils.hexToRed("#8219ff");
   private final int green = TOGeneralUtils.hexToGreen("#8219ff");
   private final int blue = TOGeneralUtils.hexToBlue("#8219ff");

   public CradleOfWillItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(TravelopticsItems.RARITY_VOID));
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack itemStack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      if (level instanceof ServerLevel serverLevel) {
         BlockPos structurePos = serverLevel.findNearestMapStructure(this.structureTag, player.blockPosition(), 100, false);
         if (structurePos != null) {
            Eye_Of_Dungeon_Entity eyeEntity = new Eye_Of_Dungeon_Entity(level, player.getX(), player.getY(0.5), player.getZ());
            eyeEntity.setItem(itemStack);
            eyeEntity.setR(this.red);
            eyeEntity.setG(this.green);
            eyeEntity.setB(this.blue);
            eyeEntity.signalTo(structurePos);
            level.gameEvent(GameEvent.PROJECTILE_SHOOT, eyeEntity.position(), Context.of(player));
            level.addFreshEntity(eyeEntity);
            if (player instanceof ServerPlayer serverPlayer) {
               CriteriaTriggers.USED_ENDER_EYE.trigger(serverPlayer, structurePos);
            }

            level.playSound(
               null,
               player.getX(),
               player.getY(),
               player.getZ(),
               (SoundEvent)TravelopticsSounds.NIGHTWARDEN_SUMMON_CLONE_1.get(),
               SoundSource.NEUTRAL,
               0.5F,
               1.0F
            );
            level.levelEvent(null, 1003, player.blockPosition(), 0);
            player.getCooldowns().addCooldown(this, 60);
            player.awardStat(Stats.ITEM_USED.get(this));
            player.swing(hand, true);
            return InteractionResultHolder.success(itemStack);
         }
      }

      return InteractionResultHolder.consume(itemStack);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.cradle_of_will.desc").withStyle(ChatFormatting.DARK_GREEN));
      tooltip.add(Component.translatable("item.traveloptics.weapon_material.desc").withStyle(ChatFormatting.DARK_GRAY));
      super.appendHoverText(stack, world, tooltip, flag);
   }
}
