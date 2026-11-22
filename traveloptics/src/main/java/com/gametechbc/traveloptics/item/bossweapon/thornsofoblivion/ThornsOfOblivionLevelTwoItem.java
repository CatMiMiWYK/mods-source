package com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.thorns_of_oblivion.evo_two.ThornsOfOblivionLevelTwoRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.entity.projectile.Amethyst_Cluster_Projectile_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ThornsOfOblivionLevelTwoItem extends ThornsOfOblivionLevelOneItem {
   private static final int FORM_BASE = 0;
   private static final int FORM_TARGETED = 1;

   public ThornsOfOblivionLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isCrouching()) {
         WeaponFormManager.cycleForm(stack, 2);
         int newForm = WeaponFormManager.getForm(stack);
         if (newForm == 1) {
            player.displayClientMessage(Component.literal("§dManifestation: Conical"), true);
         } else {
            player.displayClientMessage(Component.literal("§dManifestation: Circular"), true);
         }

         if (!world.isClientSide()) {
            world.playSound(
               null,
               player.getX(),
               player.getY(),
               player.getZ(),
               (SoundEvent)TravelopticsSounds.MANIFESTATION_CHANGE.get(),
               SoundSource.PLAYERS,
               1.0F,
               1.0F
            );
         }

         this.applyCrossLevelCooldown(player, stack);
         player.getCooldowns().addCooldown(this, 160);
         return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }

   protected void applyCrossLevelCooldown(Player player, ItemStack stack) {
      List<Item> itemsToCooldown = List.of((Item)TravelopticsItems.THORNS_OF_OBLIVION_LEVEL_THREE.get());

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack invStack = player.getInventory().getItem(i);
         if (!invStack.isEmpty() && itemsToCooldown.contains(invStack.getItem())) {
            player.getCooldowns().addCooldown(invStack.getItem(), 160);
         }
      }
   }

   @Override
   protected void shootClusterProjectiles(ServerLevel serverLevel, LivingEntity entity, ItemStack stack) {
      int currentForm = WeaponFormManager.getForm(stack);
      if (currentForm == 0) {
         this.shootClusterProjectilesInPattern(serverLevel, entity, 360, this.getCircularProjectileCount());
      } else {
         this.shootClusterProjectilesInPattern(serverLevel, entity, 120, this.getConicalProjectileCount());
      }
   }

   protected int getCircularProjectileCount() {
      return 12;
   }

   protected int getConicalProjectileCount() {
      return 8;
   }

   protected void shootClusterProjectilesInPattern(ServerLevel serverLevel, LivingEntity entity, int angleRange, int clusterCount) {
      double angleBetween = Math.toRadians((double)angleRange) / (double)clusterCount;
      Vec3 lookDirection = entity.getLookAngle();

      for (int i = 0; i < clusterCount; i++) {
         double angle = angleBetween * (double)i - Math.toRadians((double)angleRange / 2.0);
         double xRotation = Math.sin(angle) * lookDirection.z() + Math.cos(angle) * lookDirection.x();
         double zRotation = Math.cos(angle) * lookDirection.z() - Math.sin(angle) * lookDirection.x();
         this.shootProjectile(serverLevel, entity, xRotation, zRotation);
      }
   }

   protected void shootProjectile(ServerLevel serverLevel, LivingEntity entity, double offsetX, double offsetZ) {
      double motionScale = 1.5;
      Vec3 motion = new Vec3(offsetX, 0.0, offsetZ).normalize().scale(motionScale);
      Amethyst_Cluster_Projectile_Entity amethystCluster = new Amethyst_Cluster_Projectile_Entity(
         (EntityType)ModEntities.AMETHYST_CLUSTER_PROJECTILE.get(), serverLevel, entity, 10.0F
      );
      amethystCluster.moveTo(entity.getX(), entity.getY() + 1.5, entity.getZ(), 0.0F, 0.0F);
      amethystCluster.setDeltaMovement(motion);
      serverLevel.addFreshEntity(amethystCluster);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Thorn Cascade"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_two").withStyle(ChatFormatting.YELLOW));
      int currentForm = WeaponFormManager.getForm(stack);
      if (currentForm == 1) {
         tooltip.add(Component.literal("§dManifestation: Conical [CD: 8s]"));
      } else {
         tooltip.add(Component.literal("§dManifestation: Circular [CD: 8s]"));
      }

      if (Screen.hasShiftDown()) {
         if (currentForm == 1) {
            tooltip.add(
               Component.literal(
                  "§fEvery §b5th §fhit guarantees the launch of §b8 §fAmethyst Cluster Projectiles in a 120-degree arc in front of the player."
               )
            );
         } else {
            tooltip.add(Component.literal("§fEvery §b5th §fhit guarantees §b12 §fAmethyst Cluster Projectiles, launching in all direction."));
         }

         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§e★ §f[Evo 1] Decreases swing counter to activate the ability §b-2."));
         tooltip.add(Component.literal("§e★ §f[Evo 2] Now has §b2 Manifestations, §fCircular & Conical."));
         tooltip.add(Component.literal("§7☆ [Evo 3] Increases projectile count by §3+50% §7to both Manifestations."));
         tooltip.add(Component.literal("§8[Crouch right-click to change Manifestations]"));
      } else {
         tooltip.add(Component.literal("§e★★§7☆"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ThornsOfOblivionLevelTwoRenderer();
   }
}
