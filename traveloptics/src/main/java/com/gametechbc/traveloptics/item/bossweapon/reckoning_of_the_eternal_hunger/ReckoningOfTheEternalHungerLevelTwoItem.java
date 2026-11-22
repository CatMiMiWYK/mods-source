package com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.ElementalAspectsManager;
import com.gametechbc.traveloptics.entity.item.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerRenderer;
import com.gametechbc.traveloptics.entity.projectiles.catalytic_sawblade_projectile.CatalyticSawbladeProjectileEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ReckoningOfTheEternalHungerLevelTwoItem extends ReckoningOfTheEternalHungerLevelOneItem implements UniqueItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public ReckoningOfTheEternalHungerLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected boolean trySawbladeProjectile(ItemStack stack, LivingEntity living) {
      if (ElementalAspectsManager.getLuna(stack) >= 5) {
         ElementalAspectsManager.removeLuna(stack, 5);
         this.spawnLunaArcSawblades(living, stack);
         this.triggerNormalAttackAnim(living, stack);
         return true;
      } else {
         return super.trySawbladeProjectile(stack, living);
      }
   }

   private void spawnLunaArcSawblades(LivingEntity living, ItemStack stack) {
      float yaw = living.getYRot();
      float pitch = living.getXRot();
      int[] elements = new int[]{1, 0, 2};
      float[] yawOffsets = new float[]{-15.0F, 0.0F, 15.0F};

      for (int i = 0; i < 3; i++) {
         float spreadYaw = yaw + yawOffsets[i];
         float dirX = -Mth.sin(spreadYaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
         float dirY = -Mth.sin(pitch * (float) (Math.PI / 180.0));
         float dirZ = Mth.cos(spreadYaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
         CatalyticSawbladeProjectileEntity sawblade = new CatalyticSawbladeProjectileEntity(
            living.level(), living, (double)dirX, (double)dirY, (double)dirZ, elements[i], this.getSawbladeWoundDamage(living, elements[i]), true
         );
         sawblade.setPlaySpawnSound(false);
         living.level().addFreshEntity(sawblade);
      }

      living.level()
         .playSound(
            null,
            living.blockPosition(),
            (SoundEvent)TravelopticsSounds.CATALYTIC_SAWBLADE_LAUNCH_ALL.get(),
            SoundSource.PLAYERS,
            1.5F,
            0.8F + living.getRandom().nextFloat() * 0.4F
         );
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.severance").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.severance1"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.grind").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.grind1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_two.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      Component label = Component.literal("Elemental Aspects: ").withStyle(style -> style.withColor(16770650));
      Component nature = Component.literal("\ud83c\udf3f " + ElementalAspectsManager.getNature(stack) + "  ").withStyle(style -> style.withColor(7591680));
      Component fire = Component.literal("\ud83d\udd25 " + ElementalAspectsManager.getFire(stack) + "  ").withStyle(style -> style.withColor(16746269));
      Component aqua = Component.literal("\ud83d\udca7 " + ElementalAspectsManager.getAqua(stack) + "  ").withStyle(style -> style.withColor(7787510));
      Component luna = Component.literal("\ud83c\udf19 " + ElementalAspectsManager.getLuna(stack)).withStyle(style -> style.withColor(12172772));
      tooltip.add(label.copy().append(nature).append(fire).append(aqua).append(luna));
      tooltip.add(Component.literal(""));
   }

   @Override
   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ReckoningOfTheEternalHungerRenderer();
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
