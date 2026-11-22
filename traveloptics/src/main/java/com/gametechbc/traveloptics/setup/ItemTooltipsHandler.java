package com.gametechbc.traveloptics.setup;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class ItemTooltipsHandler {
   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public static void onItemTooltip(ItemTooltipEvent event) {
      execute(event, event.getItemStack(), event.getToolTip());
   }

   public static void execute(ItemStack itemstack, List<Component> tooltip) {
      execute(null, itemstack, tooltip);
   }

   private static void execute(@Nullable Event event, ItemStack itemstack, List<Component> tooltip) {
      if (tooltip != null) {
         if (itemstack.getItem() == TravelopticsItems.ABYSSAL_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.CRIMSON_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.VERDANT_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.CELESTIAL_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.EVOKATED_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.ELDRITCH_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.PYRO_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.LIGHTNING_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.CRYO_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.TECTONIC_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.HULLBREAKER_STEEL.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.VOID_SPELLWEAVE_INGOT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.ELYTRA_JETPACK_COMPONENT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.DARK_GEM_OF_THE_LIVING_VOID.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.HULLBREAKER_SCALES.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.DARKNESS_CLOTH.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.ABYSSAL_TENTACLE.get()) {
            tooltip.add(Component.translatable("item.traveloptics.weapon_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.DESERT_JEWEL_FRAGMENT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.weapon_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.FLAME_TEMPERED_HANDGUARD.get()) {
            tooltip.add(Component.translatable("item.traveloptics.weapon_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.KYREXI_CLAWS.get()) {
            tooltip.add(Component.translatable("item.traveloptics.weapon_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.LAST_GLOW.get()) {
            tooltip.add(Component.translatable("item.traveloptics.last_glow.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.ECHO_WINGLET.get()) {
            tooltip.add(Component.translatable("item.traveloptics.weapon_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.TREMOR_CORE.get()) {
            tooltip.add(Component.translatable("item.traveloptics.tremor_core.desc").withStyle(ChatFormatting.DARK_GREEN));
         }

         if (itemstack.getItem() == TravelopticsItems.RESONANT_SCRAP.get()) {
            tooltip.add(Component.translatable("item.traveloptics.resonant_scrap.desc").withStyle(ChatFormatting.DARK_GREEN));
         }

         if (itemstack.getItem() == TravelopticsItems.OBSIDIAN_BOOKSHELF.get()) {
            tooltip.add(Component.translatable("item.traveloptics.obsidian_bookshelf.desc").withStyle(ChatFormatting.DARK_GREEN));
         }

         if (itemstack.getItem() == TravelopticsItems.EYE_OF_NOTHINGNESS.get()) {
            tooltip.add(Component.translatable("item.traveloptics.eye_of_nothingness.tooltip").withStyle(ChatFormatting.DARK_GREEN));
         }

         if (itemstack.getItem() == TravelopticsItems.MECHANIZED_CATALYST.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.NEODYMIUM_INFUSED_MECHANIZED_CATALYST.get()) {
            tooltip.add(Component.translatable("item.traveloptics.creating_material.desc").withStyle(ChatFormatting.DARK_GRAY));
         }

         if (itemstack.getItem() == TravelopticsItems.EYE_OF_MOONLIGHT.get()) {
            tooltip.add(Component.translatable("item.traveloptics.eye_of_moonlight.tooltip1").withStyle(ChatFormatting.DARK_GREEN));
            tooltip.add(Component.translatable("item.traveloptics.eye_of_moonlight.tooltip2").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
         }
      }
   }
}
