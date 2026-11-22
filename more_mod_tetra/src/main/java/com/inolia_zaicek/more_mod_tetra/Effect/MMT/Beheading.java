package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.mojang.authlib.GameProfile;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class Beheading {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.beheadingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.beheading.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.beheading.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void drop(LivingDropsEvent event) {
      LivingEntity target = event.getEntity();
      if (event.getSource().getEntity() instanceof LivingEntity attacker) {
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.beheadingEffect);
         if (effectLevel > 0) {
            ItemStack headDrop = ItemStack.EMPTY;
            if (target instanceof Zombie) {
               headDrop = new ItemStack(Items.ZOMBIE_HEAD);
            } else if (target instanceof Creeper) {
               headDrop = new ItemStack(Items.CREEPER_HEAD);
            } else if (target instanceof Skeleton) {
               headDrop = new ItemStack(Items.SKELETON_SKULL);
            } else if (target instanceof Piglin || target instanceof PiglinBrute) {
               headDrop = new ItemStack(Items.PIGLIN_HEAD);
            } else if (target instanceof WitherSkeleton || target instanceof WitherBoss) {
               headDrop = new ItemStack(Items.WITHER_SKELETON_SKULL);
            } else if (target instanceof EnderDragon) {
               headDrop = new ItemStack(Items.DRAGON_HEAD);
            } else if (target instanceof Player player) {
               headDrop = new ItemStack(Items.PLAYER_HEAD);
               GameProfile profile = player.getGameProfile();
               CompoundTag ownerTag = new CompoundTag();
               ownerTag.putString("Name", profile.getName());
               MMTItemTagHelper.getOrCreateTag(headDrop).put("SkullOwner", ownerTag);
            }

            if (!headDrop.isEmpty() && new Random().nextInt(100) <= effectLevel) {
               ItemEntity itemDrop = new ItemEntity(target.level(), target.getX(), target.getY(), target.getZ(), headDrop);
               itemDrop.setDefaultPickUpDelay();
               event.getDrops().add(itemDrop);
            }
         }
      }
   }
}
