package com.gametechbc.traveloptics.item.curios;

import com.gametechbc.traveloptics.api.compat.Curios;
import com.gametechbc.traveloptics.api.item.curio.AttributeDescriptiveCurio;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class PocketBlackHoleBeltItem extends AttributeDescriptiveCurio {
   public PocketBlackHoleBeltItem() {
      super(
         new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_VOID),
         Curios.BELT_SLOT,
         new AttributeContainer(AttributeRegistry.ENDER_SPELL_POWER, 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (entity instanceof Player player) {
         if (player.tickCount % 2 == 0 && TOCurioUtils.getWearingCurio(player, this)) {
            double radius = 8.0;

            for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, player.getBoundingBox().inflate(radius))) {
               if (!orb.isRemoved()) {
                  this.pullEntityToward(player, orb, 0.45);
               }
            }
         }
      }
   }

   private void pullEntityToward(LivingEntity target, Entity entity, double strength) {
      double dx = target.getX() - entity.getX();
      double dy = target.getY() + 0.75 - entity.getY();
      double dz = target.getZ() - entity.getZ();
      double distanceSq = dx * dx + dy * dy + dz * dz;
      if (!(distanceSq < 0.1)) {
         double factor = strength / (distanceSq + 0.1);
         entity.setDeltaMovement(entity.getDeltaMovement().add(dx * factor, dy * factor, dz * factor));
      }
   }

   @Override
   public List<Component> getDescriptionLines(ItemStack stack) {
      return List.of(Component.translatable("item.traveloptics.pocket_black_hole.desc").withStyle(ChatFormatting.BLUE));
   }
}
