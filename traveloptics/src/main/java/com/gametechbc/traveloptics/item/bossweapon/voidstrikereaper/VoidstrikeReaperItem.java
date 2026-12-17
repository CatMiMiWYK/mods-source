package com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.voidstrike_reaper.base.VoidstrikeReaperRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.entity.projectile.Void_Rune_Entity;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class VoidstrikeReaperItem extends UnbreakableGeoMagicSword {
   private static ItemDisplayContext transformType;

   public VoidstrikeReaperItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new VoidstrikeReaperItem.VoidstrikeReaperTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_VOID), imbuedSpells);
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      int standingOnY = Mth.floor(player.getY()) - 1;
      double headY = player.getY() + 1.0;
      boolean hasSucceeded = false;
      int numRings = 8;
      double baseRadius = 3.0;
      int baseEntitiesPerRing = this.getBaseEntitiesPerRing();
      int baseWarmup = 0;

      for (int ring = 0; ring < numRings; ring++) {
         double radius = baseRadius + (double)ring * 1.5;
         int entitiesInRing = baseEntitiesPerRing + ring * 4;
         int warmup = baseWarmup + ring * this.getWarmupIncrement();

         for (int i = 0; i < entitiesInRing; i++) {
            double angle = (Math.PI * 2) * (double)i / (double)entitiesInRing;
            double x = player.getX() + (double)Mth.cos((float)angle) * radius;
            double z = player.getZ() + (double)Mth.sin((float)angle) * radius;
            if (this.spawnFangs(x, headY, z, standingOnY, (float)angle, warmup, world, player)) {
               hasSucceeded = true;
            }
         }
      }

      ItemStack stack = player.getItemInHand(hand);
      if (hasSucceeded) {
         int cooldownTime = this.getCooldownTime();
         player.getCooldowns().addCooldown(this, cooldownTime);
         this.applyCrossLevelCooldown(player, cooldownTime);
         return InteractionResultHolder.success(stack);
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }

   protected int getBaseEntitiesPerRing() {
      return 8;
   }

   protected int getWarmupIncrement() {
      return 15;
   }

   protected int getCooldownTime() {
      return 160;
   }

   protected void applyCrossLevelCooldown(Player player, int cooldownTime) {
      List<Item> itemsToCooldown = List.of(
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER_LEVEL_ONE.get(),
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER_LEVEL_TWO.get(),
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER_LEVEL_THREE.get()
      );

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack invStack = player.getInventory().getItem(i);
         if (!invStack.isEmpty() && itemsToCooldown.contains(invStack.getItem())) {
            player.getCooldowns().addCooldown(invStack.getItem(), cooldownTime);
         }
      }
   }

   protected boolean spawnFangs(double x, double y, double z, int lowestYCheck, float yRot, int warmupDelayTicks, Level world, Player player) {
      BlockPos blockpos = BlockPos.containing(x, y, z);
      boolean flag = false;
      double d0 = 0.0;

      do {
         BlockPos blockpos1 = blockpos.below();
         BlockState blockstate = world.getBlockState(blockpos1);
         if (blockstate.isFaceSturdy(world, blockpos1, Direction.UP)) {
            if (!world.isEmptyBlock(blockpos)) {
               BlockState blockstate1 = world.getBlockState(blockpos);
               VoxelShape voxelshape = blockstate1.getCollisionShape(world, blockpos);
               if (!voxelshape.isEmpty()) {
                  d0 = voxelshape.max(Axis.Y);
               }
            }

            flag = true;
            break;
         }

         blockpos = blockpos.below();
      } while (blockpos.getY() >= lowestYCheck);

      if (flag) {
         world.addFreshEntity(new Void_Rune_Entity(world, x, (double)blockpos.getY() + d0, z, yRot, warmupDelayTicks, 10.0F, player));
         return true;
      } else {
         return false;
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Rune Surge"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_zero").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.literal(
               "§fRight-click to summon Void Runes in a circular pattern around you. The runes spawn in §b8 waves §fin §b15 ticks §fof delay between each wave ring, damaging all entities caught in their path."
            )
         );
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§7☆ [Evo 1] Decreases delay between each wave ring by §3-10 ticks."));
         tooltip.add(Component.literal("§7☆ [Evo 2] Gain additional bonus damage scaled by §3Ender §7spell power."));
         tooltip.add(Component.literal("§7☆ [Evo 3] Increases bonus damage scaling by §32.0x §7and adds §32 §7additional base runes to each wave."));
      } else {
         tooltip.add(Component.literal("§7☆☆☆"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new VoidstrikeReaperRenderer();
   }

   private static class VoidstrikeReaperTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.voidstrikeReaperDurability.get();
      }

      public float getSpeed() {
         return (float)(-3.0 * (Double)WeaponConfig.voidstrikeReaperAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(19.0 * (Double)WeaponConfig.voidstrikeReaperDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.ABYSSAL_SPELLWEAVE_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.ENDER_SPELL_POWER, 0.2 * (Double)WeaponConfig.voidstrikeReaperEnderSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(AttributeRegistry.MAX_MANA, 0.15 * (Double)WeaponConfig.voidstrikeReaperMaxManaMultiplier.get(), Operation.ADD_MULTIPLIED_BASE)
         };
      }
   }
}
