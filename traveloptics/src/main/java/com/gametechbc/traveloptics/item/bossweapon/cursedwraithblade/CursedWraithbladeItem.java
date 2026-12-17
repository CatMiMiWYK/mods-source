package com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.IChanneledMovementItem;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.data_manager.SoulApexManager;
import com.gametechbc.traveloptics.data_manager.SpiritPointsManager;
import com.gametechbc.traveloptics.data_manager.SwingCounterManager;
import com.gametechbc.traveloptics.entity.item.cursed_wraithblade.CursedWraithbladeItemRenderer;
import com.gametechbc.traveloptics.entity.misc.soul_apex.SoulApexEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.init.ModParticle;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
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
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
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

public class CursedWraithbladeItem extends UnbreakableGeoMagicSword implements UniqueItem, IChanneledMovementItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static ItemDisplayContext transformType;
   private static final RawAnimation CHARGE_ANIMATION = RawAnimation.begin().thenPlay("charge");
   private static final RawAnimation CHARGE_LONG_ANIMATION = RawAnimation.begin().thenPlay("charge_long");
   private static final RawAnimation SHOOT_ANIMATION = RawAnimation.begin().thenPlay("shoot");
   private DamageSource damageSource;
   protected static final int CHARGE_TIME = 30;
   protected static final float SOUL_CONVERSION_RATE = 0.75F;
   protected static final int MIN_SPIRIT_POINTS_FOR_SOUL_APEX = 50;
   protected static final int COOLDOWN_RELEASE_EARLY = 60;
   protected static final int COOLDOWN_TOTAL_SHOT = 80;
   protected static final int COOLDOWN_APEX_SHOT = 60;

   public CursedWraithbladeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new CursedWraithbladeItem.CursedWraithbladeTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_CURSED), imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public float getChanneledMoveSpeed(ItemStack stack, LivingEntity user) {
      return 0.65F;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker instanceof Player player) {
         int swingCounter = SwingCounterManager.getSwingCount(stack);
         int pointsToAdd = this.calculateSpiritPointsGain(swingCounter);
         SpiritPointsManager.addSpiritPoints(stack, player, pointsToAdd);
         SwingCounterManager.incrementSwingCount(stack, 3);
         MagicManager.spawnParticles(
            target.level(), ParticleTypes.SCULK_SOUL, target.getX(), target.getY(), target.getZ(), 30, 0.0, 0.0, 0.0, 0.3, false
         );
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND) {
         ItemStack stack = player.getItemInHand(hand);
         player.startUsingItem(hand);
         return InteractionResultHolder.consume(stack);
      } else {
         return InteractionResultHolder.fail(player.getItemInHand(hand));
      }
   }

   public void releaseUsing(ItemStack stack, Level world, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
         int chargeDuration = this.getUseDuration(stack) - timeLeft;
         if (chargeDuration >= 5 && !world.isClientSide) {
            player.getCooldowns().addCooldown(this, 60);
         }
      }
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public int getUseDuration(ItemStack stack) {
      int soulApexCount = SoulApexManager.getSoulApexCount(stack);
      return soulApexCount > 0 ? 21 : 31;
   }

   public void onUseTick(Level level, LivingEntity caster, ItemStack stack, int count) {
      if (caster instanceof Player player && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
         int chargeTime = this.getUseDuration(stack) - count;
         ItemStack mainHand = player.getMainHandItem();
         int soulApexCount = SoulApexManager.getSoulApexCount(stack);
         boolean usingSoulApex = soulApexCount > 0;
         int maxChargeTime = usingSoulApex ? 20 : 30;
         if (chargeTime == 2) {
            caster.playSound((SoundEvent)TravelopticsSounds.CURSED_BLAST_CHARGE.get(), 1.0F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
               String animName = usingSoulApex ? "charge" : "charge_long";
               this.triggerAnim(player, GeoItem.getOrAssignId(mainHand, serverLevel), "wraithblade", animName);
            }
         }

         if (count % 3 == 0 && chargeTime >= 2 && chargeTime < maxChargeTime && !level.isClientSide) {
            Vec3 lookVec = player.getViewVector(1.0F).normalize();
            Vec3 upVec = new Vec3(0.0, 1.0, 0.0);
            Vec3 rightVec = lookVec.cross(upVec).normalize().scale(0.22);
            Vec3 particleSpawnPos = player.getEyePosition().add(lookVec.scale(0.6)).add(rightVec);
            MagicManager.spawnParticles(
               level,
               new LightningParticleOptions(32, 181, 149),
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

         if (chargeTime == maxChargeTime) {
            this.executeCursedBlast(level, player, mainHand);
         }
      }
   }

   protected void executeCursedBlast(Level level, Player player, ItemStack stack) {
      if (!level.isClientSide) {
         int soulApexCount = SoulApexManager.getSoulApexCount(stack);
         int spiritPoints = SpiritPointsManager.getSpiritPoints(stack);
         boolean usingSoulApex = soulApexCount > 0;
         float scaledDamage;
         if (usingSoulApex) {
            scaledDamage = this.getSoulApexDamage(player);
         } else {
            scaledDamage = getBaseDamage() + (float)spiritPoints * this.getSoulConversionRate(player);
         }

         if (level instanceof ServerLevel serverLevel) {
            this.triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "wraithblade", "shoot");
         }

         HitResult hitResult = Utils.raycastForEntity(level, player, getRange(), true, 0.15F);
         if (hitResult.getType() == Type.ENTITY && ((EntityHitResult)hitResult).getEntity() instanceof LivingEntity livingTarget) {
            if (this.damageSource == null) {
               this.damageSource = new DamageSource(DamageSources.getHolderFromResource(livingTarget, ISSDamageTypes.LIGHTNING_MAGIC), null, player);
            }

            boolean damaged = livingTarget.hurt(this.damageSource, scaledDamage);
            if (damaged && usingSoulApex) {
               this.spawnSoulApexLightningExplosion(level, livingTarget, 16);
            }

            if (damaged && !usingSoulApex && spiritPoints >= 50) {
               int soulApexToSpawn = spiritPoints / 50;

               for (int i = 0; i < soulApexToSpawn; i++) {
                  SoulApexEntity soulApex = new SoulApexEntity(
                     level, livingTarget.getX(), livingTarget.getY() + (double)livingTarget.getBbHeight() * 0.5, livingTarget.getZ(), player, 1.0F
                  );
                  level.addFreshEntity(soulApex);
               }
            }

            AABB area = new AABB(livingTarget.blockPosition()).inflate(3.0);

            for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e != livingTarget)) {
               if (this.damageSource == null) {
                  this.damageSource = new DamageSource(DamageSources.getHolderFromResource(nearby, ISSDamageTypes.LIGHTNING_MAGIC), null, player);
               }

               float aoeDamage = usingSoulApex ? scaledDamage : scaledDamage * 0.5F;
               nearby.hurt(this.damageSource, aoeDamage);
               MagicManager.spawnParticles(
                  level,
                  (ParticleOptions)ModParticle.PHANTOM_WING_FLAME.get(),
                  nearby.getX(),
                  nearby.getY() + 1.0,
                  nearby.getZ(),
                  35,
                  0.0,
                  0.0,
                  0.0,
                  0.3,
                  false
               );
            }

            MagicManager.spawnParticles(
               level,
               (ParticleOptions)ModParticle.PHANTOM_WING_FLAME.get(),
               hitResult.getLocation().x,
               hitResult.getLocation().y + 1.0,
               hitResult.getLocation().z,
               50,
               0.0,
               0.0,
               0.0,
               0.2,
               false
            );
         }

         float knockbackStrength;
         if (usingSoulApex) {
            knockbackStrength = 0.5F;
         } else {
            knockbackStrength = (float)spiritPoints / 100.0F * 0.5F;
         }

         Vec3 knockbackDirection = player.getLookAngle().reverse().scale((double)knockbackStrength);
         player.setDeltaMovement(knockbackDirection.x, 0.15, knockbackDirection.z);
         player.hurtMarked = true;
         if (usingSoulApex) {
            this.doSoulApexPostEffects(player, level);
            SoulApexManager.removeSoulApex(stack, player, 1);
         } else {
            this.doPostEffects(player, spiritPoints, level);
            SpiritPointsManager.setSpiritPoints(stack, 0);
            player.displayClientMessage(Component.literal("☠ Soul Fragments: 0").withStyle(ChatFormatting.DARK_AQUA), true);
         }

         Vec3 lookVec = player.getViewVector(1.0F).normalize();
         Vec3 upVec = new Vec3(0.0, 1.0, 0.0);
         Vec3 rightVec = lookVec.cross(upVec).normalize().scale(0.22);
         Vec3 nozzlePos = player.getEyePosition().add(lookVec.scale(0.6)).add(rightVec);
         float distance = getRange();
         if (hitResult.getType() == Type.ENTITY) {
            distance = (float)hitResult.distanceTo(player);
         }

         for (int i = 0; (float)i < distance; i++) {
            Vec3 particlePos = lookVec.scale((double)i).add(nozzlePos);
            MagicManager.spawnParticles(
               level, TravelopticsParticleHelper.CURSED_BLAST, particlePos.x, particlePos.y, particlePos.z, 1, 0.0, 0.0, 0.0, 0.0, false
            );
         }

         if (usingSoulApex) {
            player.getCooldowns().addCooldown(this, 60);
         } else {
            player.getCooldowns().addCooldown(this, 80);
         }
      }
   }

   private void doSoulApexPostEffects(LivingEntity entity, Level level) {
      level.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.BLAST_STAGE_THREE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      TOScreenShakeEntity.createScreenShake(level, entity.position(), 20.0F, 0.02F, 10, 0, 10, true);
   }

   private void doPostEffects(LivingEntity entity, int spiritPoints, Level level) {
      if (spiritPoints >= 200) {
         level.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.BLAST_STAGE_THREE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(level, entity.position(), 30.0F, 0.035F, 10, 0, 10, true);
      } else if (spiritPoints >= 100) {
         level.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.BLAST_STAGE_TWO.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(level, entity.position(), 20.0F, 0.02F, 10, 0, 10, true);
      } else if (spiritPoints >= 0) {
         level.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.BLAST_STAGE_ONE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(level, entity.position(), 15.0F, 0.015F, 10, 0, 10, true);
      }
   }

   protected void spawnSoulApexLightningExplosion(Level level, LivingEntity target, int lightningCount) {
      AABB targetBB = target.getBoundingBox();
      double bbWidth = targetBB.getXsize();
      double bbHeight = targetBB.getYsize();
      double bbDepth = targetBB.getZsize();
      double centerX = target.getX();
      double centerY = target.getY() + bbHeight * 0.5;
      double centerZ = target.getZ();
      double explosionRadius = Math.max(bbWidth, Math.max(bbHeight, bbDepth)) * 1.8;

      for (int i = 0; i < lightningCount; i++) {
         double theta = (Math.PI * 2) * (double)i / 1.618033988749895;
         double phi = Math.acos(1.0 - 2.0 * ((double)i + 0.5) / (double)lightningCount);
         double endX = centerX + explosionRadius * Math.sin(phi) * Math.cos(theta);
         double endY = centerY + explosionRadius * Math.cos(phi);
         double endZ = centerZ + explosionRadius * Math.sin(phi) * Math.sin(theta);
         double startX = targetBB.minX + target.getRandom().nextDouble() * bbWidth;
         double startY = targetBB.minY + target.getRandom().nextDouble() * bbHeight;
         double startZ = targetBB.minZ + target.getRandom().nextDouble() * bbDepth;
         MagicManager.spawnParticles(level, new CircleLightningParticleOptions(0.1F, 32, 181, 149), startX, startY, startZ, 0, endX, endY, endZ, 1.0, true);
      }
   }

   protected static float getRange() {
      return 30.0F;
   }

   protected static float getBaseDamage() {
      return 2.0F;
   }

   protected float getSoulConversionRate(Player player) {
      return 0.75F;
   }

   protected float getSoulApexDamage(Player player) {
      float spellPowerScaling = TOGeneralUtils.getSpellPowerScaling(
         player, AttributeRegistry.SPELL_POWER, AttributeRegistry.ICE_SPELL_POWER
      );
      return 19.0F + spellPowerScaling * 6.0F;
   }

   protected int calculateSpiritPointsGain(int swingCounter) {
      switch (swingCounter) {
         case 1:
            return 5;
         case 2:
            return 10;
         case 3:
            return 15;
         default:
            return 5;
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      int soulApexCount = SoulApexManager.getSoulApexCount(stack);
      boolean hasSoulApex = soulApexCount > 0;
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector1"));
      tooltip.add(Component.literal(""));
      if (hasSoulApex) {
         tooltip.add(
            Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast")
               .append(Component.literal(" [").withStyle(ChatFormatting.LIGHT_PURPLE))
               .append(Component.translatable("item.traveloptics.cursed_wraithblade.manifestation.apex_shot").withStyle(ChatFormatting.LIGHT_PURPLE))
               .append(Component.literal("]").withStyle(ChatFormatting.LIGHT_PURPLE))
               .withStyle(ChatFormatting.GREEN)
         );
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast_apex"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast").withStyle(ChatFormatting.GREEN));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast1"));
      }

      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      int spiritPoints = SpiritPointsManager.getSpiritPoints(stack);
      int maxSoulApex = 5;
      int maxSpiritPoints = 200;
      tooltip.add(
         Component.translatable(
               "item.traveloptics.cursed_wraithblade.tooltip.soul_resources", new Object[]{soulApexCount, maxSoulApex, spiritPoints, maxSpiritPoints}
            )
            .withStyle(ChatFormatting.GOLD)
      );
      tooltip.add(Component.literal(""));
      super.appendHoverText(stack, world, tooltip, flag);
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new CursedWraithbladeItemRenderer();
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "wraithblade", 0, state -> PlayState.STOP)
               .triggerableAnim("charge", CHARGE_ANIMATION)
               .triggerableAnim("charge_long", CHARGE_LONG_ANIMATION)
               .triggerableAnim("shoot", SHOOT_ANIMATION)
         }
      );
   }

   private static class CursedWraithbladeTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.cursedWraithbladeDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.7 * (Double)WeaponConfig.cursedWraithbladeAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(17.0 * (Double)WeaponConfig.cursedWraithbladeDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.PYRO_SPELLWEAVE_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.ICE_SPELL_POWER, 0.15 * (Double)WeaponConfig.cursedWraithbladeIceSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.ELDRITCH_SPELL_POWER, 0.05 * (Double)WeaponConfig.cursedWraithbladeEldritchSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(AttributeRegistry.MAX_MANA, 0.15 * (Double)WeaponConfig.cursedWraithbladeMaxManaMultiplier.get(), Operation.ADD_MULTIPLIED_BASE)
         };
      }
   }
}
