package com.gametechbc.traveloptics.item.bossweapon.mechanized_wraithblade;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.IChanneledMovementItem;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.data_manager.PlasmaCoreManager;
import com.gametechbc.traveloptics.data_manager.SwingCounterManager;
import com.gametechbc.traveloptics.entity.item.mechanized_wraithblade.MechanizedWraithbladeItemRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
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

public class MechanizedWraithbladeItem extends UnbreakableGeoMagicSword implements IChanneledMovementItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final RawAnimation SHOOT_ANIMATION = RawAnimation.begin().thenPlay("attack");
   private static final RawAnimation CHARGE_ANIMATION = RawAnimation.begin().thenPlay("charge");
   private ItemStack currentStack;

   public MechanizedWraithbladeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(
         new MechanizedWraithbladeItem.MechanizedWraithbladeTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_MECHANIZED), imbuedSpells
      );
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public float getChanneledMoveSpeed(ItemStack stack, LivingEntity user) {
      return 0.75F;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker instanceof Player player) {
         int swingCounter = SwingCounterManager.getSwingCount(stack);
         PlasmaCoreManager.addPlasmaCore(stack, player, this.getPlasmaPointsForSwing(swingCounter));
         SwingCounterManager.incrementSwingCount(stack, 3);

         for (int i = 0; i < 20; i++) {
            double offsetX = (target.getRandom().nextDouble() - 0.5) * (double)target.getBbWidth();
            double offsetY = target.getRandom().nextDouble() * (double)target.getBbHeight();
            double offsetZ = (target.getRandom().nextDouble() - 0.5) * (double)target.getBbWidth();
            MagicManager.spawnParticles(
               target.level(),
               new LightningParticleOptions(255, 26, 0),
               target.getX() + offsetX,
               target.getY() + offsetY,
               target.getZ() + offsetZ,
               1,
               0.0,
               0.0,
               0.0,
               0.3,
               false
            );
         }
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
      if (handIn == InteractionHand.MAIN_HAND) {
         playerIn.startUsingItem(handIn);
         return InteractionResultHolder.consume(playerIn.getItemInHand(handIn));
      } else {
         return InteractionResultHolder.pass(playerIn.getItemInHand(handIn));
      }
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public int getUseDuration(ItemStack stack) {
      return 72000;
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      super.releaseUsing(stack, level, entity, timeLeft);
   }

   public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
      if (entity instanceof Player player && player.getMainHandItem() == stack) {
         int plasmaCore = PlasmaCoreManager.getPlasmaCore(stack);
         if (plasmaCore <= 0) {
            player.stopUsingItem();
            if (!level.isClientSide) {
               player.displayClientMessage(Component.literal("⚡ Plasma Core depleted!").withStyle(style -> style.withColor(11412276)), true);
            }

            return;
         }

         if (!level.isClientSide && plasmaCore <= 5) {
            this.consumePowerCellForRefuel(player, stack);
         }

         int chargeTime = this.getUseDuration(stack) - count;
         if (chargeTime < 8) {
            if (!level.isClientSide && chargeTime == 1) {
               player.displayClientMessage(Component.literal("⚡ Charging.").withStyle(style -> style.withColor(16476957)), true);
            }

            if (!level.isClientSide && chargeTime == 3) {
               player.displayClientMessage(Component.literal("⚡ Charging..").withStyle(style -> style.withColor(16476957)), true);
            }

            if (!level.isClientSide && chargeTime == 6) {
               player.displayClientMessage(Component.literal("⚡ Charging...").withStyle(style -> style.withColor(16476957)), true);
            }

            if (!level.isClientSide && chargeTime == 2) {
               level.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.LASER_CHARGE.get(), SoundSource.PLAYERS, 0.8F, 1.2F);
            }

            if (level instanceof ServerLevel serverLevel && chargeTime == 2) {
               this.triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "shoot", "charge_animation");
            }

            return;
         }

         if (count % 3 == 0) {
            if (level instanceof ServerLevel serverLevel) {
               this.triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "shoot", "shoot_animation");
            }

            if (!level.isClientSide) {
               float baseDamage = getLaserBaseDamage(plasmaCore);
               float finalDamage = this.calculateFinalLaserDamage(baseDamage, entity);
               this.spawnLaserBeam(level, entity, finalDamage);
               float pitch;
               if (plasmaCore < 5) {
                  pitch = 1.2F;
               } else if (plasmaCore < 15) {
                  pitch = 1.1F;
               } else {
                  pitch = 1.0F;
               }

               level.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.LASER_SHOOT.get(), SoundSource.PLAYERS, 0.7F, pitch);
               player.displayClientMessage(Component.literal("⚡ Plasma Core: " + (plasmaCore - 1)).withStyle(style -> style.withColor(11582917)), true);
            }

            entity.gameEvent(GameEvent.ITEM_INTERACT_START);
            PlasmaCoreManager.setPlasmaCore(stack, plasmaCore - 1);
         }
      }
   }

   private void consumePowerCellForRefuel(Player player, ItemStack stack) {
      Inventory inventory = player.getInventory();

      for (int i = 0; i < inventory.getContainerSize(); i++) {
         ItemStack invStack = inventory.getItem(i);
         if (invStack.getItem() == TravelopticsItems.PLASMA_POWER_CELL.get()) {
            invStack.shrink(1);
            int currentPlasma = PlasmaCoreManager.getPlasmaCore(stack);
            int maxPlasma = 250;
            int newPlasma = Math.min(currentPlasma + maxPlasma / 2, maxPlasma);
            PlasmaCoreManager.setPlasmaCore(stack, newPlasma);
            player.displayClientMessage(Component.literal("⚡ Plasma Core recharged by 50%!").withStyle(style -> style.withColor(6220159)), true);
            player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.LASER_CHARGE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            return;
         }
      }
   }

   private void spawnLaserBeam(Level level, LivingEntity caster, float damage) {
      Vec3 lookVec = caster.getViewVector(1.0F).normalize();
      Vec3 upVec = new Vec3(0.0, 1.0, 0.0);
      Vec3 rightVec = lookVec.cross(upVec).normalize().scale(0.22);
      Vec3 laserSpawnPos = caster.getEyePosition().add(lookVec.scale(1.0)).add(rightVec);
      Vec3 particleSpawnPos = caster.getEyePosition().add(lookVec.scale(0.6)).add(rightVec);
      RandomSource randomSource = level.getRandom();
      double spread = this.getLaserSpread();
      double offsetX = (randomSource.nextDouble() - 0.5) * spread;
      double offsetY = (randomSource.nextDouble() - 0.5) * spread;
      double offsetZ = (randomSource.nextDouble() - 0.5) * spread;
      Vec3 spreadVec = lookVec.add(offsetX, offsetY, offsetZ).normalize().scale((double)this.getLaserVelocity());
      float yRot = (float)(Mth.atan2(lookVec.z, lookVec.x) * (180.0 / Math.PI)) + 90.0F;
      float xRot = (float)(
         -(Mth.atan2(lookVec.y, Math.sqrt(lookVec.x * lookVec.x + lookVec.z * lookVec.z)) * (180.0 / Math.PI))
      );
      Laser_Beam_Entity laserBeam = new Laser_Beam_Entity(
         (EntityType)ModEntities.LASER_BEAM.get(),
         caster,
         laserSpawnPos.x,
         laserSpawnPos.y - 0.21,
         laserSpawnPos.z,
         spreadVec,
         (float)((double)damage * (Double)WeaponConfig.mechanizedWraithbladePlasmaOverdriveDamageMultiplier.get()),
         level
      );
      laserBeam.setYRot(yRot);
      laserBeam.setXRot(xRot);
      level.addFreshEntity(laserBeam);
      MagicManager.spawnParticles(
         level,
         new LightningParticleOptions(255, 26, 0),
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
      ScreenShake_Entity.ScreenShake(level, caster.position(), 8.0F, 0.012F, 2, 3);
   }

   protected int getPlasmaPointsForSwing(int swingCounter) {
      return switch (swingCounter) {
         case 1 -> 5;
         case 2 -> 10;
         case 3 -> 15;
         default -> 5;
      };
   }

   protected double getLaserSpread() {
      return 0.1;
   }

   protected float getLaserVelocity() {
      return 1.0F;
   }

   protected float calculateFinalLaserDamage(float baseDamage, LivingEntity entity) {
      return baseDamage;
   }

   protected static float getLaserBaseDamage(int plasmaCore) {
      if (plasmaCore > 200) {
         return 14.0F;
      } else if (plasmaCore > 100) {
         return 12.0F;
      } else {
         return plasmaCore > 50 ? 10.0F : 8.0F;
      }
   }

   public static float getLaserBaseDamage(ItemStack stack) {
      int plasmaCore = PlasmaCoreManager.getPlasmaCore(stack);
      return getLaserBaseDamage(plasmaCore);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.tooltip1"));
      int plasmaCoreValue = PlasmaCoreManager.getPlasmaCore(stack);
      tooltip.add(Component.literal("⚡ Plasma Core: " + plasmaCoreValue).withStyle(ChatFormatting.GOLD));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.evo_three.inactive.tooltip"));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.tooltip5"));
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
      return new MechanizedWraithbladeItemRenderer();
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "shoot", 0, state -> PlayState.STOP)
               .triggerableAnim("shoot_animation", SHOOT_ANIMATION)
               .triggerableAnim("charge_animation", CHARGE_ANIMATION)
         }
      );
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void setStack(ItemStack stack) {
      this.currentStack = stack;
   }

   public ItemStack getStack() {
      return this.currentStack;
   }

   private static class MechanizedWraithbladeTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.mechanizedWraithbladeDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.7 * (Double)WeaponConfig.mechanizedWraithbladeAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(17.0 * (Double)WeaponConfig.mechanizedWraithbladeDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.EMPTY;
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.LIGHTNING_SPELL_POWER,
               0.2 * (Double)WeaponConfig.mechanizedWraithbladeLightningSpellPowerMultiplier.get(),
               Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.CAST_TIME_REDUCTION,
               0.1 * (Double)WeaponConfig.mechanizedWraithbladeCastTimeReductionMultiplier.get(),
               Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
