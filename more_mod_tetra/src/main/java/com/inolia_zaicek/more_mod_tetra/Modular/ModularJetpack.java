package com.inolia_zaicek.more_mod_tetra.Modular;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.common.NeoForge;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Network.Packet.MMTPlayerFlyPacketS2C;
import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriousHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.ModularItem;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemUpgradeRegistry;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class ModularJetpack extends ModularItem implements ICurioItem {
   public static final String mmt_jetpackShell = "mmt_jetpack/shell";
   public static final String mmt_jetpackBattery = "mmt_jetpack/battery";
   public static final String identifier = "modular_mmt_jetpack";
   private static final GuiModuleOffsets majorOffsets = new GuiModuleOffsets(new int[]{-13, -1, 3, 19});
   private static final GuiModuleOffsets minorOffsets = new GuiModuleOffsets(new int[]{6, 1});
   public static ModularJetpack instance;

   public boolean canEquip(SlotContext slotContext, ItemStack stack) {
      return MMTUtil.noSameCurio(slotContext.entity(), (Item)MoreModTetraItemRegister.MODULAR_Jetpack.get());
   }

   public ModularJetpack() {
      super(new Properties().stacksTo(1).fireResistant());
      this.canHone = false;
      this.majorModuleKeys = new String[]{"mmt_jetpack/shell", "mmt_jetpack/battery"};
      this.minorModuleKeys = new String[0];
      this.requiredModules = new String[]{"mmt_jetpack/shell", "mmt_jetpack/battery"};
   }

   public Collection<ItemModule> getAllModules(ItemStack stack) {
      CompoundTag stackTag = MMTItemTagHelper.getTag(stack);
      return stackTag != null
         ? Stream.concat(Arrays.stream(this.getMajorModuleKeys(stack)), Arrays.stream(this.getMinorModuleKeys(stack)))
            .map(stackTag::getString)
            .<ItemModule>map(ItemUpgradeRegistry.instance::getModule)
            .filter(Objects::nonNull)
            .collect(Collectors.toList())
         : Collections.emptyList();
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
      return majorOffsets;
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMinorGuiOffsets(ItemStack itemStack) {
      return minorOffsets;
   }

   public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
      Multimap<Attribute, AttributeModifier> result = ArrayListMultimap.create();
      if (!this.isBroken(stack)) {
         result.putAll(this.getAttributeModifiersCached(stack));
      }

      return MMTCuriousHelper.Curios$toHolders(MMTCuriousHelper.Curios$fixIdentifiers(slotContext, result));
   }

   public void onEquip(SlotContext slotContext, ItemStack oldStack, ItemStack newStack) {
      ICurioItem.super.onEquip(slotContext, oldStack, newStack);
      if (slotContext.entity() instanceof ServerPlayer serverPlayer) {
         IModularItem item = (IModularItem)newStack.getItem();
         int time = item.getEffectLevel(newStack, EffectGuiStats.curiosFlyEffect) * 20;
         float speed = item.getEffectEfficiency(newStack, EffectGuiStats.curiosFlyEffect) / 100.0F;
         PacketDistributor.sendToPlayer(serverPlayer, new MMTPlayerFlyPacketS2C(time, (double)speed));
      }
   }

   public void curioTick(SlotContext slotContext, ItemStack newStack) {
      ICurioItem.super.curioTick(slotContext, newStack);
      if (slotContext.entity() instanceof ServerPlayer serverPlayer && serverPlayer.tickCount % 20 == 0) {
         IModularItem item = (IModularItem)newStack.getItem();
         int time = item.getEffectLevel(newStack, EffectGuiStats.curiosFlyEffect) * 20;
         float speed = item.getEffectEfficiency(newStack, EffectGuiStats.curiosFlyEffect) / 100.0F;
         PacketDistributor.sendToPlayer(serverPlayer, new MMTPlayerFlyPacketS2C(time, (double)speed));
      }
   }

   public void onUnequip(SlotContext slotContext, ItemStack oldStack, ItemStack newStack) {
      ICurioItem.super.onUnequip(slotContext, oldStack, newStack);
      if (slotContext.entity() instanceof ServerPlayer serverPlayer) {
         PacketDistributor.sendToPlayer(serverPlayer, new MMTPlayerFlyPacketS2C(0, 0.0));
      }
   }
}
