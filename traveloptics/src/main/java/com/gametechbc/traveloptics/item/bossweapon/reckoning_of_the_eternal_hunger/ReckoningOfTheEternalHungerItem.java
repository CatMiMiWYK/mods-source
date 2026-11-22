package com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.item.IChanneledMovementItem;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.ElementalAspectsManager;
import com.gametechbc.traveloptics.entity.item.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerRenderer;
import com.gametechbc.traveloptics.entity.projectiles.catalytic_sawblade_projectile.CatalyticSawbladeProjectileEntity;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.init.ModSounds;
import com.github.L_Ender.cataclysm.items.ILeftClick;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
import net.minecraft.world.phys.AABB;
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

public class ReckoningOfTheEternalHungerItem extends UnbreakableGeoMagicSword implements UniqueItem, ILeftClick, IChanneledMovementItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final int DAMAGE_INTERVAL_TICKS = 5;
   private static final RawAnimation NORMAL_ATTACK_ANIMATION = RawAnimation.begin().thenPlay("normal_attack");
   private static final RawAnimation HEAVY_ATTACK_ANIMATION = RawAnimation.begin().thenPlay("heavy_attack");
   private static final RawAnimation HEAVY_ATTACK_STOP_ANIMATION = RawAnimation.begin().thenPlay("heavy_attack_stop");

   public ReckoningOfTheEternalHungerItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(
         new ReckoningOfTheEternalHungerItem.ReckoningOfTheEternalHungerTier(),
         ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_SAELUNE),
         imbuedSpells
      );
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public float getChanneledMoveSpeed(ItemStack stack, LivingEntity user) {
      return 0.85F;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public int getUseDuration(ItemStack stack) {
      return 72000;
   }

   private boolean isCharged(Player player, ItemStack stack) {
      return player.getAttackStrengthScale(0.5F) > 0.9F;
   }

   public boolean onLeftClick(ItemStack stack, LivingEntity living) {
      if (living instanceof Player player
         && living.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ReckoningOfTheEternalHungerItem
         && this.isCharged(player, stack)) {
         boolean fired = this.trySawbladeProjectile(stack, living);
         this.displayAspectMessage(player, stack);
         return fired;
      }

      return false;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (!attacker.level().isClientSide && attacker instanceof Player player && this.isCharged(player, stack)) {
         this.trySawbladeProjectile(stack, attacker);
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   protected boolean trySawbladeProjectile(ItemStack stack, LivingEntity living) {
      List<Integer> available = new ArrayList<>();
      if (ElementalAspectsManager.getFire(stack) >= 5) {
         available.add(1);
      }

      if (ElementalAspectsManager.getNature(stack) >= 5) {
         available.add(0);
      }

      if (ElementalAspectsManager.getAqua(stack) >= 5) {
         available.add(2);
      }

      if (available.isEmpty()) {
         return false;
      } else {
         Collections.shuffle(available);
         int element = available.get(0);
         switch (element) {
            case 0:
               ElementalAspectsManager.removeNature(stack, 5);
               break;
            case 1:
               ElementalAspectsManager.removeFire(stack, 5);
               break;
            case 2:
               ElementalAspectsManager.removeAqua(stack, 5);
         }

         Vec3 look = living.getLookAngle();
         this.spawnSawblades(living, look.x, look.y, look.z, element, this.getSawbladeWoundDamage(living, element));
         this.triggerNormalAttackAnim(living, stack);
         return true;
      }
   }

   protected void spawnSawblades(LivingEntity living, double dirX, double dirY, double dirZ, int element, float woundDamage) {
      CatalyticSawbladeProjectileEntity sawblade = new CatalyticSawbladeProjectileEntity(living.level(), living, dirX, dirY, dirZ, element, woundDamage, true);
      living.level().addFreshEntity(sawblade);
   }

   protected float getSawbladeWoundDamage(LivingEntity living, int element) {
      float base = (float)living.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.33F;

      float spellPower = switch (element) {
         case 1 -> TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.FIRE_SPELL_POWER);
         case 2 -> TOGeneralUtils.getSpellPowerScaling(living, TravelopticsAttributes.AQUA_SPELL_POWER);
         default -> TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.NATURE_SPELL_POWER);
      };
      return base * (1.0F + (spellPower - 1.0F) * 1.25F);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      return InteractionResultHolder.consume(stack);
   }

   public void onUseTick(Level level, LivingEntity living, ItemStack stack, int count) {
      int ticksUsed = this.getUseDuration(stack) - count;
      if (ticksUsed == 5 && !level.isClientSide) {
         level.playSound(
            null,
            living.getX(),
            living.getY(),
            living.getZ(),
            (SoundEvent)TravelopticsSounds.CATALYTIC_SAWBLADE_LAUNCH_ALL.get(),
            SoundSource.PLAYERS,
            1.0F,
            1.0F
         );
      }

      if (ticksUsed >= 10 && level.isClientSide) {
         Predicate<LivingEntity> stillUsing = entity -> entity.isUsingItem()
               && entity.getItemInHand(entity.getUsedItemHand()).getItem() instanceof ReckoningOfTheEternalHungerItem;
         TravelopticsMod.PROXY
            .playTickableSound(living, (SoundEvent)TravelopticsSounds.RECKONING_OF_THE_ETERNAL_HUNGER_LOOP.get(), stillUsing, SoundSource.PLAYERS, 1.8F, 1.0F);
         TravelopticsMod.PROXY.playTickableSound(living, (SoundEvent)ModSounds.SHREDDER_LOOP.get(), stillUsing, SoundSource.PLAYERS, 0.3F, 1.0F);
      }

      if (ticksUsed >= 5 && ticksUsed % 5 == 0) {
         if (level instanceof ServerLevel serverLevel) {
            this.triggerAnim(living, GeoItem.getOrAssignId(stack, serverLevel), "reckoning_controller", "heavy_attack_anim");
         }

         this.performHeavyAttack(level, living, stack);
      }
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int remainingUseTicks) {
      if (level.isClientSide) {
         TravelopticsMod.PROXY.stopTickableSound(living, (SoundEvent)TravelopticsSounds.RECKONING_OF_THE_ETERNAL_HUNGER_LOOP.get());
         TravelopticsMod.PROXY.stopTickableSound(living, (SoundEvent)ModSounds.SHREDDER_LOOP.get());
      }

      if (level instanceof ServerLevel serverLevel) {
         this.triggerAnim(living, GeoItem.getOrAssignId(stack, serverLevel), "reckoning_controller", "heavy_attack_stop_anim");
      }
   }

   protected void performHeavyAttack(Level level, LivingEntity living, ItemStack stack) {
      double range = 3.0;
      Vec3 srcVec = living.getEyePosition();
      Vec3 lookVec = living.getViewVector(1.0F);
      Vec3 destVec = srcVec.add(lookVec.x() * range, lookVec.y() * range, lookVec.z() * range);
      float inflate = 1.0F;
      List<Entity> possibleList = level.getEntities(
         living,
         living.getBoundingBox()
            .expandTowards(lookVec.x() * range, lookVec.y() * range, lookVec.z() * range)
            .inflate((double)inflate, (double)inflate, (double)inflate)
      );
      boolean generatedThisTick = false;

      for (Entity entity : possibleList) {
         if (entity instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity)entity;
            float borderSize = 0.5F;
            AABB collisionBB = entity.getBoundingBox().inflate((double)borderSize, (double)borderSize, (double)borderSize);
            Optional<Vec3> interceptPos = collisionBB.clip(srcVec, destVec);
            boolean hit = collisionBB.contains(srcVec) || interceptPos.isPresent();
            if (hit) {
               boolean hurt = entity.hurt(TravelopticsDamageTypes.causeEternalHungerDamage(livingTarget, living), this.getHeavyAttackDamage(living));
               if (hurt) {
                  livingTarget.invulnerableTime = 0;
                  this.spawnHitEffect(level, livingTarget);
                  if (!level.isClientSide && !generatedThisTick) {
                     this.onHeavyAttackHit(stack, living);
                     generatedThisTick = true;
                     if (living instanceof Player player) {
                        this.displayAspectMessage(player, stack);
                     }
                  }
               }
            }
         }
      }
   }

   protected void onHeavyAttackHit(ItemStack stack, LivingEntity living) {
      ElementalAspectsManager.addRandomAspect(stack, 3);
   }

   protected float getHeavyAttackDamage(LivingEntity living) {
      return (float)living.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.4F;
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged;
   }

   public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
      return true;
   }

   protected void displayAspectMessage(Player player, ItemStack stack) {
      Component label = Component.literal("Elemental Aspects: ").withStyle(style -> style.withColor(16770650));
      Component nature = Component.literal("\ud83c\udf3f " + ElementalAspectsManager.getNature(stack) + "  ").withStyle(style -> style.withColor(7591680));
      Component fire = Component.literal("\ud83d\udd25 " + ElementalAspectsManager.getFire(stack) + "  ").withStyle(style -> style.withColor(16746269));
      Component aqua = Component.literal("\ud83d\udca7 " + ElementalAspectsManager.getAqua(stack) + "  ").withStyle(style -> style.withColor(7787510));
      Component luna = Component.literal("\ud83c\udf19 " + ElementalAspectsManager.getLuna(stack)).withStyle(style -> style.withColor(12172772));
      player.displayClientMessage(label.copy().append(nature).append(fire).append(aqua).append(luna), true);
   }

   private void spawnHitEffect(Level level, LivingEntity target) {
      int[][] colors = new int[][]{{255, 135, 28}, {140, 255, 8}, {117, 212, 245}, {185, 189, 228}};
      AABB bb = target.getBoundingBox();
      double bbWidth = bb.getXsize();
      double bbHeight = bb.getYsize();
      double bbDepth = bb.getZsize();
      double centerX = target.getX();
      double centerY = target.getY() + bbHeight * 0.5;
      double centerZ = target.getZ();
      double radius = Math.max(bbWidth, Math.max(bbHeight, bbDepth)) * 0.6;
      int count = 5;

      for (int i = 0; i < count; i++) {
         int[] rgb = colors[level.getRandom().nextInt(colors.length)];
         double startX = bb.minX + level.getRandom().nextDouble() * bbWidth;
         double startY = bb.minY + level.getRandom().nextDouble() * bbHeight;
         double startZ = bb.minZ + level.getRandom().nextDouble() * bbDepth;
         double theta = (Math.PI * 2) * (double)i / 1.618033988749895;
         double phi = Math.acos(1.0 - 2.0 * ((double)i + 0.5) / (double)count);
         double endX = centerX + radius * Math.sin(phi) * Math.cos(theta);
         double endY = centerY + radius * Math.cos(phi);
         double endZ = centerZ + radius * Math.sin(phi) * Math.sin(theta);
         if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new CircleLightningParticleOptions(0.1F, rgb[0], rgb[1], rgb[2]), startX, startY, startZ, 0, endX, endY, endZ, 1.0);
         }
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.severance").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.severance1"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.grind").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.grind1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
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
      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   public void triggerNormalAttackAnim(LivingEntity living, ItemStack stack) {
      if (living.level() instanceof ServerLevel serverLevel) {
         this.triggerAnim(living, GeoItem.getOrAssignId(stack, serverLevel), "reckoning_controller", "normal_attack_anim");
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "reckoning_controller", 0, state -> PlayState.STOP)
               .triggerableAnim("normal_attack_anim", NORMAL_ATTACK_ANIMATION)
               .triggerableAnim("heavy_attack_anim", HEAVY_ATTACK_ANIMATION)
               .triggerableAnim("heavy_attack_stop_anim", HEAVY_ATTACK_STOP_ANIMATION)
         }
      );
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ReckoningOfTheEternalHungerRenderer();
   }

   private static class ReckoningOfTheEternalHungerTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return 1000;
      }

      public float getSpeed() {
         return -2.4F;
      }

      public float getAttackDamageBonus() {
         return 14.0F;
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.AQUA_ECHO.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(AttributeRegistry.FIRE_SPELL_POWER, 0.1, Operation.ADD_MULTIPLIED_BASE),
            new AttributeContainer(AttributeRegistry.NATURE_SPELL_POWER, 0.1, Operation.ADD_MULTIPLIED_BASE),
            new AttributeContainer(TravelopticsAttributes.AQUA_SPELL_POWER, 0.1, Operation.ADD_MULTIPLIED_BASE)
         };
      }
   }
}
