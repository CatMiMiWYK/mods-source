package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class JackpotForTheTaking {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.jackpotForTheTakingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.jackpot_for_the_taking.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.jackpot_for_the_taking.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void entityKilled(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof Player)
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("goety:obsidian_monolith")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:terrible_ten")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:ttphase_2")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:the_plauge_bringer")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:pbdowned")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:faded_king")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:doomharbor_lich")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:vessel_spawn")
         && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:vessel_of_calamity")) {
         if (event.getSource().getEntity() instanceof Player player) {
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.jackpotForTheTakingEffect);
            if (effectLevel > 0) {
               for (int i = 0; i < effectLevel; i++) {
                  Level level = player.level();
                  if (!level.isClientSide() && level.getServer() != null) {
                     LootTable loot = Objects.requireNonNull(level.getServer()).reloadableRegistries().getLootTable(event.getEntity().getType().getDefaultLootTable());
                     LootParams context = new Builder((ServerLevel)level)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(event.getEntity().blockPosition()))
                        .withParameter(LootContextParams.THIS_ENTITY, event.getEntity())
                        .withParameter(LootContextParams.DAMAGE_SOURCE, player.damageSources().playerAttack(player))
                        .create(LootContextParamSets.ENTITY);

                     for (ItemStack drop : loot.getRandomItems(context)) {
                        ItemEntity itementity = new ItemEntity(level, event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), drop);
                        itementity.setDefaultPickUpDelay();
                        itementity.setDeltaMovement(
                           itementity.getDeltaMovement()
                              .add(
                                 (double)((level.random.nextFloat() - level.random.nextFloat()) * 0.1F),
                                 (double)(level.random.nextFloat() * 0.05F),
                                 (double)((level.random.nextFloat() - level.random.nextFloat()) * 0.1F)
                              )
                        );
                        level.addFreshEntity(itementity);
                     }
                  }
               }
            }
         } else if (event.getSource().getEntity() instanceof OwnableEntity ownableEntity && ownableEntity.getOwner() instanceof Player playerx) {
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.jackpotForTheTakingEffect);
            if (effectLevel > 0) {
               for (int ix = 0; ix < effectLevel; ix++) {
                  Level level = playerx.level();
                  if (!level.isClientSide() && level.getServer() != null) {
                     LootTable loot = Objects.requireNonNull(level.getServer()).reloadableRegistries().getLootTable(event.getEntity().getType().getDefaultLootTable());
                     LootParams context = new Builder((ServerLevel)level)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(event.getEntity().blockPosition()))
                        .withParameter(LootContextParams.THIS_ENTITY, event.getEntity())
                        .withParameter(LootContextParams.DAMAGE_SOURCE, playerx.damageSources().playerAttack(playerx))
                        .create(LootContextParamSets.ENTITY);

                     for (ItemStack drop : loot.getRandomItems(context)) {
                        ItemEntity itementity = new ItemEntity(level, event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), drop);
                        itementity.setDefaultPickUpDelay();
                        itementity.setDeltaMovement(
                           itementity.getDeltaMovement()
                              .add(
                                 (double)((level.random.nextFloat() - level.random.nextFloat()) * 0.1F),
                                 (double)(level.random.nextFloat() * 0.05F),
                                 (double)((level.random.nextFloat() - level.random.nextFloat()) * 0.1F)
                              )
                        );
                        level.addFreshEntity(itementity);
                     }
                  }
               }
            }
         }
      }
   }
}
