package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class DropEvent {
   @SubscribeEvent
   public static void entityKilled(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof Player)) {
         if (event.getSource().getEntity() instanceof Player attacker
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("goety:obsidian_monolith")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:terrible_ten")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:ttphase_2")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:the_plauge_bringer")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:pbdowned")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:faded_king")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:doomharbor_lich")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:vessel_spawn")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:vessel_of_calamity")) {
            int number = 0;
            number += (int)(MMTCuriosHelper.getInstance().getCuriosEffectEfficiency(attacker, EffectGuiStats.concept_of_substance_Effect) * 1.0F);
            if (number > 0) {
               for (int i = 0; i < number; i++) {
                  Level level = attacker.level();
                  LootTable loot = Objects.requireNonNull(level.getServer()).reloadableRegistries().getLootTable(event.getEntity().getType().getDefaultLootTable());
                  LootParams context = new Builder((ServerLevel)level)
                     .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(event.getEntity().blockPosition()))
                     .withParameter(LootContextParams.THIS_ENTITY, event.getEntity())
                     .withParameter(LootContextParams.DAMAGE_SOURCE, attacker.damageSources().playerAttack(attacker))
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

            return;
         }

         if (event.getSource().getEntity() instanceof LivingEntity attacker
            && attacker instanceof OwnableEntity ownableEntity
            && ownableEntity.getOwner() instanceof Player player
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("goety:obsidian_monolith")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:terrible_ten")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:ttphase_2")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:the_plauge_bringer")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:pbdowned")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:faded_king")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:doomharbor_lich")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:vessel_spawn")
            && !EntityType.getKey(event.getEntity().getType()).toString().equals("faded_conquest_2:vessel_of_calamity")) {
            int number = 0;
            number += (int)(MMTCuriosHelper.getInstance().getCuriosEffectEfficiency(attacker, EffectGuiStats.concept_of_substance_Effect) * 1.0F);
            if (number > 0) {
               for (int i = 0; i < number; i++) {
                  Level level = attacker.level();
                  LootTable loot = Objects.requireNonNull(level.getServer()).reloadableRegistries().getLootTable(event.getEntity().getType().getDefaultLootTable());
                  LootParams context = new Builder((ServerLevel)level)
                     .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(event.getEntity().blockPosition()))
                     .withParameter(LootContextParams.THIS_ENTITY, event.getEntity())
                     .withParameter(LootContextParams.DAMAGE_SOURCE, attacker.damageSources().playerAttack(player))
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
