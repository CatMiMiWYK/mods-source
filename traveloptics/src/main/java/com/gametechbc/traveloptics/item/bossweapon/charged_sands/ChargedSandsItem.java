package com.gametechbc.traveloptics.item.bossweapon.charged_sands;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.charged_sands.ChargedSandsItemRenderer;
import com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile.LightningSandstormPierceProjectileEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.L_Ender.cataclysm.items.ILeftClick;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.NeoForgeMod;

public class ChargedSandsItem extends UnbreakableGeoMagicSword implements ILeftClick {
   private static ItemDisplayContext transformType;

   public ChargedSandsItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new ChargedSandsItem.ChargedSandsTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_SCYLLA), imbuedSpells);
   }

   private boolean isCharged(Player player, ItemStack stack) {
      return player.getAttackStrengthScale(0.5F) > 0.9F;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity entity, LivingEntity player) {
      if (player instanceof Player player1 && this.isCharged(player1, stack)) {
         this.launchLightningSandstorm(stack, player);
      }

      return true;
   }

   public boolean onLeftClick(ItemStack stack, LivingEntity playerIn) {
      return !(stack.getItem() instanceof ChargedSandsItem)
            || !(playerIn.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ChargedSandsItem)
            || playerIn instanceof Player && !this.isCharged((Player)playerIn, stack)
         ? false
         : this.launchLightningSandstorm(stack, playerIn);
   }

   public boolean launchLightningSandstorm(ItemStack stack, LivingEntity playerIn) {
      Level worldIn = playerIn.level();
      if (!worldIn.isClientSide) {
         float d7 = playerIn.getYRot();
         float d = playerIn.getXRot();
         float d1 = -Mth.sin(d7 * (float) (Math.PI / 180.0)) * Mth.cos(d * (float) (Math.PI / 180.0));
         float d2 = -Mth.sin(d * (float) (Math.PI / 180.0));
         float d3 = Mth.cos(d7 * (float) (Math.PI / 180.0)) * Mth.cos(d * (float) (Math.PI / 180.0));
         this.spawnProjectiles(worldIn, playerIn, d1, d2, d3);
         return true;
      } else {
         return false;
      }
   }

   protected void spawnProjectiles(Level world, LivingEntity owner, float dirX, float dirY, float dirZ) {
      double theta = (double)owner.getYRot() * (Math.PI / 180.0);
      double vecX = Math.cos(++theta);
      double vecZ = Math.sin(theta);
      double x = owner.getX() + vecX;
      double z = owner.getZ() + vecZ;
      LightningSandstormPierceProjectileEntity projectile = new LightningSandstormPierceProjectileEntity(
         world, owner, (double)dirX, (double)dirY, (double)dirZ, this.getProjectileDamage(owner)
      );
      projectile.setPos(x, owner.getEyeY() - 0.5, z);
      projectile.setMaxLife(this.getProjectileLifetime());
      this.configureProjectile(projectile, owner);
      world.addFreshEntity(projectile);
   }

   protected float getProjectileDamage(LivingEntity owner) {
      return 6.0F * ((Double)WeaponConfig.chargedSandsArcStormDamageMultiplier.get()).floatValue();
   }

   protected int getProjectileLifetime() {
      return 200;
   }

   protected void configureProjectile(LightningSandstormPierceProjectileEntity projectile, LivingEntity owner) {
      projectile.setHomingEnabled(false);
   }

   @Nullable
   protected LivingEntity getPlayerLookTarget(Level level, LivingEntity living) {
      LivingEntity pointedEntity = null;
      double range = 40.0;
      Vec3 srcVec = living.getEyePosition();
      Vec3 lookVec = living.getViewVector(1.0F);
      Vec3 destVec = srcVec.add(lookVec.x * range, lookVec.y * range, lookVec.z * range);
      float var9 = 2.0F;
      List<Entity> possibleList = level.getEntities(
         living,
         living.getBoundingBox()
            .expandTowards(lookVec.x * range, lookVec.y * range, lookVec.z * range)
            .inflate((double)var9, (double)var9, (double)var9)
      );
      double hitDist = 0.0;

      for (Entity possibleEntity : possibleList) {
         if (possibleEntity instanceof LivingEntity) {
            AABB collisionBB = possibleEntity.getBoundingBox().inflate(1.0, 1.0, 1.0);
            Optional<Vec3> interceptPos = collisionBB.clip(srcVec, destVec);
            if (collisionBB.contains(srcVec)) {
               if (0.0 < hitDist || hitDist == 0.0) {
                  pointedEntity = (LivingEntity)possibleEntity;
                  hitDist = 0.0;
               }
            } else if (interceptPos.isPresent()) {
               double possibleDist = srcVec.distanceTo(interceptPos.get());
               if (possibleDist < hitDist || hitDist == 0.0) {
                  pointedEntity = (LivingEntity)possibleEntity;
                  hitDist = possibleDist;
               }
            }
         }
      }

      return pointedEntity;
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ChargedSandsItemRenderer();
   }

   public void appendHoverText(ItemStack stack, TooltipContext worldIn, List<Component> tooltip, TooltipFlag flagIn) {
      tooltip.add(Component.translatable("item.traveloptics.charged_sands.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.charged_sands.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip").withStyle(ChatFormatting.YELLOW));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      super.appendHoverText(stack, worldIn, tooltip, flagIn);
   }

   private static class ChargedSandsTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.chargedSandsDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.6 * (Double)WeaponConfig.chargedSandsAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(13.0 * (Double)WeaponConfig.chargedSandsDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModItems.LACRIMA.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(Attributes.ENTITY_INTERACTION_RANGE, 1.0, Operation.ADD_VALUE),
            new AttributeContainer(
               AttributeRegistry.LIGHTNING_SPELL_POWER, 0.1 * (Double)WeaponConfig.chargedSandsLightningSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.HOLY_SPELL_POWER, 0.1 * (Double)WeaponConfig.chargedSandsHolySpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(AttributeRegistry.MAX_MANA, 0.15 * (Double)WeaponConfig.chargedSandsMaxManaMultiplier.get(), Operation.ADD_MULTIPLIED_BASE)
         };
      }
   }
}
