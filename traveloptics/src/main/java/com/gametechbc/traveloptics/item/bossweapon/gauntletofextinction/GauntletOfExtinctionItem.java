package com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.gauntlet_of_extinction.GauntletOfExtinctionItemRenderer;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.DinosaurSpiritEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.DinosaurSpiritEntity.DinosaurType;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GauntletOfExtinctionItem extends UnbreakableGeoMagicSword implements UniqueItem {
   private static ItemDisplayContext transformType;
   private static final RawAnimation EXTINCTION_CAST_ANIMATION = RawAnimation.begin().thenPlay("spell");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public GauntletOfExtinctionItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new GauntletOfExtinctionItem.GauntletOfExtinctionTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_TECTONIC), imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (entity instanceof Player player && level instanceof ServerLevel serverLevel) {
         MagicData magicData = MagicData.getPlayerMagicData(player);
         if (magicData.isCasting() && "traveloptics:extinction".equals(magicData.getCastingSpellId())) {
            ItemStack mainHand = player.getMainHandItem();
            this.triggerAnim(player, GeoItem.getOrAssignId(mainHand, serverLevel), "extinction", "spell");
         }
      }
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity hurtEntity, LivingEntity player) {
      RandomSource random = player.level().getRandom();
      if (random.nextFloat() < this.getDinosaurSpiritTriggerChance()) {
         DinosaurSpiritEntity dinosaurSpirit = (DinosaurSpiritEntity)((EntityType)ACEntityRegistry.DINOSAUR_SPIRIT.get()).create(player.level());
         if (dinosaurSpirit != null) {
            Vec3 midpoint = player.position().add(hurtEntity.position()).scale(0.5);
            dinosaurSpirit.setPos(midpoint.x, player.getY() + 1.0, midpoint.z);
            dinosaurSpirit.setDinosaurType(DinosaurType.TREMORSAURUS);
            dinosaurSpirit.setPlayerUUID(player.getUUID());
            dinosaurSpirit.setAttackingEntityId(hurtEntity.getId());
            dinosaurSpirit.lookAt(Anchor.EYES, hurtEntity.getEyePosition());
            dinosaurSpirit.setDelaySpawn(5);
            player.level().addFreshEntity(dinosaurSpirit);
            int amplifier = this.calculateSpiritDamageAmplifier(player);
            player.addEffect(new MobEffectInstance(TravelopticsEffects.SPIRIT_DAMAGE_HELPER, 12, amplifier, false, false, false));
         }
      }

      return super.hurtEnemy(stack, hurtEntity, player);
   }

   protected float getDinosaurSpiritTriggerChance() {
      return 0.45F;
   }

   protected int calculateSpiritDamageAmplifier(LivingEntity player) {
      return (int)(3.0 * (Double)WeaponConfig.gauntletOfExtinctionPrimevalDevourDamageMultiplier.get());
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.evo_three.inactive.tooltip"));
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
      return new GauntletOfExtinctionItemRenderer();
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      controllers.add(
         new AnimationController[]{new AnimationController(this, "extinction", 5, state -> PlayState.STOP).triggerableAnim("spell", EXTINCTION_CAST_ANIMATION)}
      );
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   private static class GauntletOfExtinctionTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.gauntletOfExtinctionDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.6 * (Double)WeaponConfig.gauntletOfExtinctionAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(15.0 * (Double)WeaponConfig.gauntletOfExtinctionDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.TECTONIC_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.FIRE_SPELL_POWER, 0.2 * (Double)WeaponConfig.gauntletOfExtinctionFireSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.CAST_TIME_REDUCTION, 0.1 * (Double)WeaponConfig.gauntletOfExtinctionCastTimeReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
