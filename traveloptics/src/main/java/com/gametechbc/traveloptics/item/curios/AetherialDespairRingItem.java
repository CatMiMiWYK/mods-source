package com.gametechbc.traveloptics.item.curios;

import com.gametechbc.traveloptics.api.item.curio.TalentCurioItem;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.compat.Curios;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class AetherialDespairRingItem extends TalentCurioItem {
   public AetherialDespairRingItem() {
      super(
         new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_CURSED),
         Curios.RING_SLOT,
         new AttributeContainer(AttributeRegistry.ICE_SPELL_POWER, 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public List<ResourceLocation> getSpellIcons(ItemStack stack) {
      return List.of(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/spell_icons/despair.png"));
   }

   @Override
   public List<Component> getDescriptionLines(ItemStack stack) {
      return List.of(
         Component.translatable("item.traveloptics.aetherial_despair_ring.desc1").withStyle(ChatFormatting.GREEN),
         Component.translatable("item.traveloptics.aetherial_despair_ring.desc").withStyle(ChatFormatting.BLUE)
      );
   }
}
