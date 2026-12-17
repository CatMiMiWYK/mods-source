package com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.data_manager.GalenaChargeManager;
import com.gametechbc.traveloptics.entity.item.galenic_polarizer.GalenicPolarizerRenderer;
import com.gametechbc.traveloptics.entity.misc.stack_entity.StackEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

public class GalenicPolarizerItem extends UnbreakableGeoMagicSword {
   public static final String AZURE_CHARGED_STACK = "azure_charged";
   public static final String SCARLET_CHARGED_STACK = "scarlet_charged";
   private static final int MAX_STACKS_PER_ENTITY = 30;
   private static final int AZURE_COLOR = 24815;
   private static final int SCARLET_COLOR = 16711722;
   private static ItemDisplayContext transformType;

   public GalenicPolarizerItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new GalenicPolarizerItem.GalenicPolarizerTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_MAGNETIC), imbuedSpells);
   }

   protected int getMaxStacksPerUse() {
      return 10;
   }

   protected boolean shouldGrantBonusCharge(LivingEntity attacker) {
      return false;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      super.hurtEnemy(stack, target, attacker);
      if (!target.level().isClientSide) {
         this.applyMagneticCharge(stack, target, attacker);
      }

      return true;
   }

   public InteractionResult useOn(UseOnContext context) {
      ItemStack stack = context.getItemInHand();
      Player player = context.getPlayer();
      if (player != null && player.getMainHandItem() == stack && !player.level().isClientSide) {
         int azureCharge = GalenaChargeManager.getAzureCharge(stack);
         int scarletCharge = GalenaChargeManager.getScarletCharge(stack);
         if (azureCharge > 0 || scarletCharge > 0) {
            this.magneticFieldDischarge(context, azureCharge, scarletCharge);
            player.level().playSound(null, player.blockPosition(), (SoundEvent)ModSounds.EMP_ACTIVATED.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
            TOScreenShakeEntity.createScreenShake(player.level(), player.position(), 12.0F, 0.018F, 10, 5, 0, false);
            player.getCooldowns().addCooldown(this, 140);
            return InteractionResult.SUCCESS;
         }
      }

      return super.useOn(context);
   }

   private void applyMagneticCharge(ItemStack weaponStack, LivingEntity target, LivingEntity attacker) {
      int azureStacks = StackEntity.getStackCountFromEntity(target, "azure_charged");
      int scarletStacks = StackEntity.getStackCountFromEntity(target, "scarlet_charged");
      boolean hasAzure = azureStacks > 0;
      boolean hasScarlet = scarletStacks > 0;
      if (hasAzure) {
         if (azureStacks < 30) {
            StackEntity.addStacksToEntity(target, "azure_charged", 1, 24815, 0.5F);
            GalenaChargeManager.addAzureCharge(weaponStack, target, 1);
            if (this.shouldGrantBonusCharge(attacker)) {
               GalenaChargeManager.addAzureCharge(weaponStack, target, 1);
            }
         }
      } else if (hasScarlet) {
         if (scarletStacks < 30) {
            StackEntity.addStacksToEntity(target, "scarlet_charged", 1, 16711722, 0.5F);
            GalenaChargeManager.addScarletCharge(weaponStack, target, 1);
            if (this.shouldGrantBonusCharge(attacker)) {
               GalenaChargeManager.addScarletCharge(weaponStack, target, 1);
            }
         }
      } else if (target.level().random.nextBoolean()) {
         StackEntity.addStacksToEntity(target, "azure_charged", 1, 24815, 0.5F);
      } else {
         StackEntity.addStacksToEntity(target, "scarlet_charged", 1, 16711722, 0.5F);
      }
   }

   private void magneticFieldDischarge(UseOnContext context, int azureCharge, int scarletCharge) {
      Player player = context.getPlayer();
      Level world = context.getLevel();
      ItemStack stack = context.getItemInHand();
      Vec3 clickedPos = Vec3.atCenterOf(context.getClickedPos());

      assert player != null;

      Vec3 blastwavePos = new Vec3(clickedPos.x, player.getY(), clickedPos.z);
      double radius = 12.0;
      this.spawnRadiusBlastwave(world, blastwavePos, radius);
      List<Entity> entities = world.getEntities(
         player,
         new AABB(
            clickedPos.x - radius,
            clickedPos.y - radius,
            clickedPos.z - radius,
            clickedPos.x + radius,
            clickedPos.y + radius,
            clickedPos.z + radius
         ),
         entityx -> entityx instanceof LivingEntity
      );
      if (!entities.isEmpty()) {
         int maxAzureUsed = 0;
         int maxScarletUsed = 0;
         int maxStacksPerUse = this.getMaxStacksPerUse();

         for (Entity entity : entities) {
            if (entity instanceof LivingEntity) {
               LivingEntity target = (LivingEntity)entity;
               int azureStacks = StackEntity.getStackCountFromEntity(target, "azure_charged");
               int scarletStacks = StackEntity.getStackCountFromEntity(target, "scarlet_charged");
               boolean hasAzure = azureStacks > 0;
               boolean hasScarlet = scarletStacks > 0;
               if (hasAzure) {
                  if (azureCharge > 0) {
                     int canAddTotal = 30 - azureStacks;
                     int canAddThisUse = Math.min(canAddTotal, maxStacksPerUse);
                     int toAdd = Math.min(canAddThisUse, azureCharge);
                     if (toAdd > 0) {
                        StackEntity.addStacksToEntity(target, "azure_charged", toAdd, 24815, 0.5F);
                        this.spawnLightningToTarget(world, clickedPos, target.position(), true);
                        maxAzureUsed = Math.max(maxAzureUsed, toAdd);
                     }
                  }
               } else if (hasScarlet) {
                  if (scarletCharge > 0) {
                     int canAddTotal = 30 - scarletStacks;
                     int canAddThisUse = Math.min(canAddTotal, maxStacksPerUse);
                     int toAdd = Math.min(canAddThisUse, scarletCharge);
                     if (toAdd > 0) {
                        StackEntity.addStacksToEntity(target, "scarlet_charged", toAdd, 16711722, 0.5F);
                        this.spawnLightningToTarget(world, clickedPos, target.position(), false);
                        maxScarletUsed = Math.max(maxScarletUsed, toAdd);
                     }
                  }
               } else {
                  boolean shouldApplyAzure;
                  if (azureCharge > 0 && scarletCharge > 0) {
                     shouldApplyAzure = world.random.nextBoolean();
                  } else {
                     shouldApplyAzure = azureCharge > 0;
                  }

                  if (shouldApplyAzure && azureCharge > 0) {
                     int toAdd = Math.min(maxStacksPerUse, azureCharge);
                     StackEntity.addStacksToEntity(target, "azure_charged", toAdd, 24815, 0.5F);
                     this.spawnLightningToTarget(world, clickedPos, target.position(), true);
                     maxAzureUsed = Math.max(maxAzureUsed, toAdd);
                  } else if (!shouldApplyAzure && scarletCharge > 0) {
                     int toAdd = Math.min(maxStacksPerUse, scarletCharge);
                     StackEntity.addStacksToEntity(target, "scarlet_charged", toAdd, 16711722, 0.5F);
                     this.spawnLightningToTarget(world, clickedPos, target.position(), false);
                     maxScarletUsed = Math.max(maxScarletUsed, toAdd);
                  }
               }
            }
         }

         GalenaChargeManager.setAzureCharge(stack, azureCharge - maxAzureUsed);
         GalenaChargeManager.setScarletCharge(stack, scarletCharge - maxScarletUsed);
      }
   }

   private void spawnRadiusBlastwave(Level world, Vec3 position, double radius) {
      Vector3f colorVec = TOGeneralUtils.hexToVector3f(15331071);
      BlastwaveParticleOptions blastwaveOptions = new BlastwaveParticleOptions(colorVec, (float)radius);
      MagicManager.spawnParticles(world, blastwaveOptions, position.x, position.y + 0.1, position.z, 1, 0.0, 0.0, 0.0, 0.0, true);
   }

   private void spawnLightningToTarget(Level world, Vec3 from, Vec3 to, boolean isAzure) {
      int color = isAzure ? 24815 : 16711722;
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      MagicManager.spawnParticles(
         world,
         new CircleLightningParticleOptions(0.1F, r, g, b),
         from.x,
         from.y + 0.5,
         from.z,
         0,
         to.x,
         to.y + 0.5,
         to.z,
         1.0,
         true
      );
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.tooltip1"));
      tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.tooltip2"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
      }

      int scarletCharge = GalenaChargeManager.getScarletCharge(stack);
      int azureCharge = GalenaChargeManager.getAzureCharge(stack);
      tooltip.add(
         Component.literal("⚡ Galena Power: ")
            .withStyle(ChatFormatting.GOLD)
            .append(Component.literal("Scarlet " + scarletCharge).withStyle(style -> style.withColor(16711722)))
            .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal("Azure " + azureCharge).withStyle(style -> style.withColor(24815)))
      );
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new GalenicPolarizerRenderer();
   }

   private static class GalenicPolarizerTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.galenicPolarizerDurability.get();
      }

      public float getSpeed() {
         return (float)(-3.0 * (Double)WeaponConfig.galenicPolarizerAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(19.0 * (Double)WeaponConfig.galenicPolarizerDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModItems.IGNITIUM_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.LIGHTNING_SPELL_POWER, 0.2 * (Double)WeaponConfig.galenicPolarizerLightningSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.COOLDOWN_REDUCTION, 0.05 * (Double)WeaponConfig.galenicPolarizerCooldownReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
