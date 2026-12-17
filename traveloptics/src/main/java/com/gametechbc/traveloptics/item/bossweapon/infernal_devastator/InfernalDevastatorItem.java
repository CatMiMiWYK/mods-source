package com.gametechbc.traveloptics.item.bossweapon.infernal_devastator;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.IChanneledMovementItem;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedFlareBombEntity;
import com.gametechbc.traveloptics.entity.item.infernal_devastator.InfernalDevastatorRenderer;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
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
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class InfernalDevastatorItem extends UnbreakableGeoMagicSword implements UniqueItem, IChanneledMovementItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final RawAnimation DEVASTATOR_CANON_ANIMATION = RawAnimation.begin().thenPlay("canon");
   private static final RawAnimation DEVASTATOR_BLADE_ANIMATION = RawAnimation.begin().thenPlay("blade");

   public InfernalDevastatorItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new InfernalDevastatorItem.InfernalDevastatorTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_MONSTROUS), imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public float getChanneledMoveSpeed(ItemStack stack, LivingEntity user) {
      return 0.9F;
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND) {
         MobEffectInstance overloadedEffect = player.getEffect(TravelopticsEffects.OVERLOADED_EFFECT);
         if (overloadedEffect != null) {
            if (!world.isClientSide) {
               player.displayClientMessage(Component.translatable("effect.traveloptics.overloaded.warning").withStyle(ChatFormatting.RED), true);
            }

            return new InteractionResultHolder(InteractionResult.FAIL, player.getItemInHand(hand));
         } else {
            ItemStack stack = player.getItemInHand(hand);
            player.startUsingItem(hand);
            return new InteractionResultHolder(InteractionResult.SUCCESS, stack);
         }
      } else {
         return new InteractionResultHolder(InteractionResult.FAIL, player.getItemInHand(hand));
      }
   }

   public void releaseUsing(ItemStack stack, Level world, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
         int chargeDuration = this.getUseDuration(stack) - timeLeft;
         if (chargeDuration >= 7 && !world.isClientSide) {
            player.getCooldowns().addCooldown(this, 280);
         }
      }
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public int getUseDuration(ItemStack stack) {
      return 58;
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (entity instanceof Player player && level instanceof ServerLevel serverLevel) {
         MagicData magicData = MagicData.getPlayerMagicData(player);
         if (magicData.isCasting() && "traveloptics:gyro_slash".equals(magicData.getCastingSpellId())) {
            ItemStack mainHand = player.getMainHandItem();
            this.triggerAnim(player, GeoItem.getOrAssignId(mainHand, serverLevel), "devastator", "devastator_blade");
         }
      }
   }

   public void onUseTick(Level level, LivingEntity caster, ItemStack stack, int count) {
      if (caster instanceof Player player && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
         int chargeTime = this.getUseDuration(stack) - count;
         ItemStack mainHand = player.getMainHandItem();
         if (chargeTime == 7) {
            caster.addEffect(new MobEffectInstance(TravelopticsEffects.OVERLOADED_EFFECT, 80, 0, false, false, false));
            caster.playSound((SoundEvent)TravelopticsSounds.DEVASTATOR_CANON_TRANSFORM.get(), 1.0F, 1.0F);
            caster.playSound((SoundEvent)TravelopticsSounds.DEVASTATOR_CANON_TRANSFORM_OVER.get(), 1.0F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
               this.triggerAnim(player, GeoItem.getOrAssignId(mainHand, serverLevel), "devastator", "devastator_canon");
            }
         }

         if (chargeTime > 43) {
            this.makeChargeUpParticles(level, caster);
         }

         if (chargeTime == 44) {
            caster.playSound((SoundEvent)TravelopticsSounds.LASER_CHARGE.get(), 1.0F, 0.8F);
         }

         if (chargeTime == 57) {
            this.handleShooting(level, caster);
            player.getCooldowns().addCooldown(this, 160);
         }
      }
   }

   private void handleShooting(Level level, LivingEntity caster) {
      this.spawnFlareBomb(level, caster);
      caster.playSound((SoundEvent)ModSounds.MONSTROSITYSHOOT.get(), 1.2F, 1.0F);
      ScreenShake_Entity.ScreenShake(level, caster.position(), 12.0F, 0.025F, 10, 20);
   }

   private void spawnFlareBomb(Level world, LivingEntity player) {
      Vec3 lookVec = player.getLookAngle();
      int projectileCount = this.getFlareBombCount();
      double spreadAngle = Math.toRadians(this.getSpreadAngleDegrees());
      double angleBetween = spreadAngle / (double)(projectileCount - 1);
      Vec3 upVec = new Vec3(0.0, 1.0, 0.0);
      Vec3 rightVec = lookVec.cross(upVec).normalize().scale(0.2);

      for (int i = 0; i < projectileCount; i++) {
         double angle = -spreadAngle / 2.0 + angleBetween * (double)i;
         double x = lookVec.x * Math.cos(angle) - lookVec.z * Math.sin(angle);
         double z = lookVec.x * Math.sin(angle) + lookVec.z * Math.cos(angle);
         Vec3 motion = new Vec3(x, lookVec.y, z).normalize().scale(0.8);
         Vec3 spawnPos = player.getEyePosition().add(lookVec.scale(1.0)).add(rightVec);
         ExtendedFlareBombEntity flareBomb = new ExtendedFlareBombEntity(world, player);
         flareBomb.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
         flareBomb.setDeltaMovement(motion);
         flareBomb.setFlameJetDamage(this.calculateFlameDamage(player));
         world.addFreshEntity(flareBomb);
      }

      Vec3 spawnPos = player.getEyePosition().add(lookVec.scale(1.2)).add(rightVec.scale(0.3));
      float yaw = (float)Math.atan2(-lookVec.z, lookVec.x) + (float) (Math.PI / 2);
      float pitch = 0.0F;
      world.addParticle(
         new RingParticleOptions(yaw, pitch, 20, 230, 100, 16, 1.0F, 20.0F, false, 3), spawnPos.x, spawnPos.y, spawnPos.z, 0.0, 0.0, 0.0
      );
   }

   private void makeChargeUpParticles(Level level, LivingEntity caster) {
      if (!level.isClientSide) {
         Vec3 lookVec = caster.getLookAngle();
         Vec3 upVec = new Vec3(0.0, 1.0, 0.0);
         Vec3 rightVec = lookVec.cross(upVec).normalize().scale(0.22);
         Vec3 particleSpawnPos = caster.getEyePosition().add(lookVec.scale(0.6)).add(rightVec);
         MagicManager.spawnParticles(
            level,
            new LightningParticleOptions(230, 100, 16),
            particleSpawnPos.x,
            particleSpawnPos.y,
            particleSpawnPos.z,
            1,
            0.0,
            0.0,
            0.0,
            0.2,
            false
         );
      }
   }

   protected int getFlareBombCount() {
      return 3;
   }

   protected double getSpreadAngleDegrees() {
      return 50.0;
   }

   protected float calculateFlameDamage(LivingEntity player) {
      return (float)(20.0 * (Double)WeaponConfig.infernalDevastatorBlazingSalvoDamageMultiplier.get());
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.infernal_devastator.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.infernal_devastator.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip").withStyle(ChatFormatting.YELLOW));
         tooltip.add(Component.translatable("item.traveloptics.infernal_devastator.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.infernal_devastator.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.infernal_devastator.evo_three.inactive.tooltip"));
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
      return new InfernalDevastatorRenderer();
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "devastator", 0, state -> PlayState.STOP)
               .triggerableAnim("devastator_canon", DEVASTATOR_CANON_ANIMATION)
               .triggerableAnim("devastator_blade", DEVASTATOR_BLADE_ANIMATION)
         }
      );
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   private static class InfernalDevastatorTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.infernalDevastatorDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.6 * (Double)WeaponConfig.infernalDevastatorAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(16.0 * (Double)WeaponConfig.infernalDevastatorDamageMultiplier.get());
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
               AttributeRegistry.FIRE_SPELL_POWER, 0.2 * (Double)WeaponConfig.infernalDevastatorFireSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(AttributeRegistry.MAX_MANA, 0.15 * (Double)WeaponConfig.infernalDevastatorMaxManaMultiplier.get(), Operation.ADD_MULTIPLIED_BASE)
         };
      }
   }
}
