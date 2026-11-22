package com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.SoulApexManager;
import com.gametechbc.traveloptics.data_manager.SpiritPointsManager;
import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.cursed_wraithblade.CursedWraithbladeItemRenderer;
import com.gametechbc.traveloptics.entity.misc.soul_apex.SoulApexEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.init.ModParticle;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
import software.bernie.geckolib.util.GeckoLibUtil;

public class CursedWraithbladeLevelTwoItem extends CursedWraithbladeLevelOneItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static ItemDisplayContext transformType;
   private DamageSource damageSource;
   protected static final int MODE_TOTAL_SHOT = 0;
   protected static final int MODE_QUICK_SHOT = 1;
   protected static final int QUICK_SHOT_SOUL_COST = 20;
   protected static final int QUICK_SHOT_CHARGE_TIME = 20;
   protected static final int CHARGE_TIME = 30;
   protected static final int COOLDOWN_MODE_SWITCH = 15;
   protected static final int COOLDOWN_QUICK_SHOT = 40;

   public CursedWraithbladeLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      int soulApexCount = SoulApexManager.getSoulApexCount(stack);
      if (player.isCrouching() && hand == InteractionHand.MAIN_HAND) {
         if (soulApexCount > 0) {
            player.displayClientMessage(Component.translatable("item.traveloptics.cursed_wraithblade.manifestation_switch_error").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
         } else {
            WeaponFormManager.cycleForm(stack, 2);
            int newMode = WeaponFormManager.getForm(stack);
            if (newMode == 1) {
               player.displayClientMessage(
                  Component.translatable("item.traveloptics.cursed_wraithblade.manifestation_switch.quick_shot").withStyle(ChatFormatting.LIGHT_PURPLE), true
               );
            } else {
               player.displayClientMessage(
                  Component.translatable("item.traveloptics.cursed_wraithblade.manifestation_switch.total_shot").withStyle(ChatFormatting.LIGHT_PURPLE), true
               );
            }

            if (!level.isClientSide()) {
               level.playSound(
                  null,
                  player.getX(),
                  player.getY(),
                  player.getZ(),
                  (SoundEvent)TravelopticsSounds.MANIFESTATION_CHANGE.get(),
                  SoundSource.PLAYERS,
                  1.0F,
                  1.0F
               );
            }

            player.getCooldowns().addCooldown(this, 15);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
         }
      } else if (hand == InteractionHand.MAIN_HAND) {
         int currentMode = WeaponFormManager.getForm(stack);
         int spiritPoints = SpiritPointsManager.getSpiritPoints(stack);
         if (soulApexCount > 0) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
         } else if (currentMode == 1 && spiritPoints < 20) {
            player.displayClientMessage(Component.literal("§cNot enough Soul Fragments! (Need 20)"), true);
            return InteractionResultHolder.fail(stack);
         } else {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
         }
      } else {
         return InteractionResultHolder.fail(stack);
      }
   }

   @Override
   public int getUseDuration(ItemStack stack) {
      int soulApexCount = SoulApexManager.getSoulApexCount(stack);
      int currentMode = WeaponFormManager.getForm(stack);
      if (soulApexCount > 0) {
         return 21;
      } else {
         return currentMode == 1 ? 21 : 31;
      }
   }

   @Override
   public void onUseTick(Level level, LivingEntity caster, ItemStack stack, int count) {
      if (caster instanceof Player player && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
         int soulApexCount = SoulApexManager.getSoulApexCount(stack);
         int currentMode = WeaponFormManager.getForm(stack);
         int chargeTime = this.getUseDuration(stack) - count;
         ItemStack mainHand = player.getMainHandItem();
         boolean usingSoulApex = soulApexCount > 0;
         boolean useShortCharge = usingSoulApex || currentMode == 1;
         int maxChargeTime = useShortCharge ? 20 : 30;
         if (chargeTime == 2) {
            caster.playSound((SoundEvent)TravelopticsSounds.CURSED_BLAST_CHARGE.get(), 1.0F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
               String animName = useShortCharge ? "charge" : "charge_long";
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

   @Override
   protected void executeCursedBlast(Level level, Player player, ItemStack stack) {
      if (!level.isClientSide) {
         int currentMode = WeaponFormManager.getForm(stack);
         int soulApexCount = SoulApexManager.getSoulApexCount(stack);
         int spiritPoints = SpiritPointsManager.getSpiritPoints(stack);
         boolean usingSoulApex = soulApexCount > 0;
         boolean usingQuickShot = currentMode == 1 && !usingSoulApex;
         float scaledDamage;
         if (usingSoulApex) {
            scaledDamage = this.getSoulApexDamage(player);
         } else if (usingQuickShot) {
            scaledDamage = this.getQuickShotDamage(player);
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

            if (damaged && !usingSoulApex && !usingQuickShot && spiritPoints >= 50) {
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
         } else if (usingQuickShot) {
            knockbackStrength = 0.3F;
         } else {
            knockbackStrength = (float)spiritPoints / 100.0F * 0.5F;
         }

         Vec3 knockbackDirection = player.getLookAngle().reverse().scale((double)knockbackStrength);
         player.setDeltaMovement(knockbackDirection.x, 0.15, knockbackDirection.z);
         player.hurtMarked = true;
         if (usingSoulApex) {
            this.doSoulApexPostEffects(player, level);
            SoulApexManager.removeSoulApex(stack, player, 1);
         } else if (usingQuickShot) {
            this.doQuickShotPostEffects(player, level);
            SpiritPointsManager.removeSpiritPoints(stack, player, 20);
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
         } else if (usingQuickShot) {
            player.getCooldowns().addCooldown(this, 40);
         } else {
            player.getCooldowns().addCooldown(this, 80);
         }
      }
   }

   protected float getQuickShotDamage(Player player) {
      return 15.0F;
   }

   private void doQuickShotPostEffects(LivingEntity entity, Level level) {
      level.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.BLAST_STAGE_TWO.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      TOScreenShakeEntity.createScreenShake(level, entity.position(), 20.0F, 0.015F, 10, 0, 10, true);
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

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      int soulApexCount = SoulApexManager.getSoulApexCount(stack);
      boolean hasSoulApex = soulApexCount > 0;
      int currentMode = WeaponFormManager.getForm(stack);
      String modeKey;
      if (hasSoulApex) {
         modeKey = "item.traveloptics.cursed_wraithblade.manifestation.apex_shot";
      } else {
         modeKey = currentMode == 1
            ? "item.traveloptics.cursed_wraithblade.manifestation.quick_shot"
            : "item.traveloptics.cursed_wraithblade.manifestation.total_shot";
      }

      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector1"));
      tooltip.add(Component.literal(""));
      tooltip.add(
         Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast")
            .append(Component.literal(" [").withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.translatable(modeKey).withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.literal("]").withStyle(ChatFormatting.LIGHT_PURPLE))
            .withStyle(ChatFormatting.GREEN)
      );
      if (hasSoulApex) {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast_apex"));
      } else if (currentMode == 1) {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast2"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast1"));
      }

      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_three.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.weapons.manifestation_change.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_two.tooltip"));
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
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @Override
   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new CursedWraithbladeItemRenderer();
   }
}
