package com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.scourge_of_the_sands.base.ScourgeOfTheSandsRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.entity.projectile.Ancient_Desert_Stele_Entity;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ScourgeOfTheSandsItem extends UnbreakableGeoMagicSword {
   private static ItemDisplayContext transformType;
   protected static final ScourgeOfTheSandsAbility ABILITY = new ScourgeOfTheSandsAbility();

   public ScourgeOfTheSandsItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new ScourgeOfTheSandsItem.ScourgeOfTheSandsTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_ANCIENT), imbuedSpells);
   }

   public void onUseTick(Level worldIn, LivingEntity livingEntityIn, ItemStack stack, int count) {
      int i = this.getUseDuration(stack) - count;
      if (i == 5) {
         this.massEffectParticle(worldIn, livingEntityIn, 3.0F);
      }

      if (i == 10) {
         this.massEffectParticle(worldIn, livingEntityIn, 4.5F);
      }

      if (i == 20) {
         this.massEffectParticle(worldIn, livingEntityIn, 6.0F);
         livingEntityIn.playSound((SoundEvent)ModSounds.REMNANT_ROAR.get(), 1.0F, 1.0F);
      }
   }

   protected void massEffectParticle(Level world, LivingEntity caster, float radius) {
      if (world.isClientSide) {
         for (int j = 0; j < 70; j++) {
            float angle = (float)(Math.random() * 2.0 * Math.PI);
            double distance = Math.sqrt(Math.random()) * (double)radius;
            double extraX = caster.getX() + distance * (double)Mth.cos(angle);
            double extraY = caster.getY() + 0.3F;
            double extraZ = caster.getZ() + distance * (double)Mth.sin(angle);
            world.addParticle((ParticleOptions)TravelopticsParticles.SANDSTORM.get(), extraX, extraY, extraZ, 0.0, world.random.nextGaussian() * 0.04, 0.0);
         }
      }
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      return new InteractionResultHolder(InteractionResult.SUCCESS, stack);
   }

   public void releaseUsing(ItemStack stack, Level world, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player) {
         int chargeDuration = this.getUseDuration(stack) - timeLeft;
         float power = getPowerForTime(chargeDuration);
         if (power >= 1.0F) {
            player.playSound((SoundEvent)ModSounds.REMNANT_STOMP.get(), 1.0F, 1.0F);
            this.spawnDesertStele(player, world);
            player.getCooldowns().addCooldown(this, 100);
         }
      }
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public int getUseDuration(ItemStack stack) {
      return 72000;
   }

   protected static float getPowerForTime(int charge) {
      float f = (float)charge / 20.0F;
      f = (f * f + f * 2.0F) / 3.0F;
      if (f > 1.0F) {
         f = 1.0F;
      }

      return f;
   }

   protected double getDesertSteleRange() {
      return 12.0;
   }

   protected int getDesertSteleTargetLimit() {
      return 6;
   }

   protected float getDesertSteleDamage(LivingEntity caster) {
      return 25.0F;
   }

   protected void spawnDesertStele(Player player, Level world) {
      List<LivingEntity> entities = world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(this.getDesertSteleRange()));
      entities.sort(Comparator.comparingDouble(e -> (double)e.distanceTo(player)));
      int targetsProcessed = 0;

      for (LivingEntity entity : entities) {
         if (entity != player) {
            this.spawnDesertSteleAbove(entity, world, this.getDesertSteleDamage(player), player);
            if (++targetsProcessed >= this.getDesertSteleTargetLimit()) {
               break;
            }
         }
      }
   }

   protected void spawnDesertSteleAbove(LivingEntity target, Level world, float damage, LivingEntity caster) {
      Vec3 targetPos = target.position().add(0.0, (double)target.getEyeHeight() + 3.0, 0.0);
      this.spawnDesertSteleAtPosition(targetPos, world, damage, caster);
   }

   protected void spawnDesertSteleAtPosition(Vec3 position, Level world, float damage, LivingEntity caster) {
      Ancient_Desert_Stele_Entity desertStele = new Ancient_Desert_Stele_Entity(
         world, position.x, position.y, position.z, caster.getYRot(), 10, damage, caster
      );
      desertStele.setDamage(damage);
      desertStele.setCaster(caster);
      world.addFreshEntity(desertStele);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      ABILITY.appendHoverText(stack, world, tooltip, flag, 0);
      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ScourgeOfTheSandsRenderer();
   }

   private static class ScourgeOfTheSandsTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.scourgeSandsDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.4 * (Double)WeaponConfig.scourgeSandsAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(13.0 * (Double)WeaponConfig.scourgeSandsDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModItems.ANCIENT_METAL_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.HOLY_SPELL_POWER, 0.15 * (Double)WeaponConfig.scourgeSandsEvocationSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.NATURE_SPELL_POWER, 0.05 * (Double)WeaponConfig.scourgeSandsNatureSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.COOLDOWN_REDUCTION, 0.05 * (Double)WeaponConfig.scourgeSandsCooldownReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
