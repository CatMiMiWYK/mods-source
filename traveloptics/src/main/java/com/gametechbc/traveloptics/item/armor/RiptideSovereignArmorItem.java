package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.utils.TOArmorUtils;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.CooldownsManager;
import com.gametechbc.traveloptics.data_manager.StormlineManager;
import com.gametechbc.traveloptics.entity.armor.riptide_sovereign.RiptideSovereignArmorModel;
import com.gametechbc.traveloptics.entity.armor.riptide_sovereign.RiptideSovereignArmorRenderer;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
import com.gametechbc.traveloptics.item.UnbreakableImbueableArmor;
import com.github.L_Ender.cataclysm.entity.effect.Lightning_Storm_Entity;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.Animation.LoopType;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RiptideSovereignArmorItem extends UnbreakableImbueableArmor {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public static final String COOLDOWN_RANK_DECREASE = "stormline_rank_decrease";
   public static final String COOLDOWN_STORMLINE_GAIN = "stormline_progression_gain";
   private static final int RANK_DECREASE_COOLDOWN_TICKS = 15;
   private static final int STORMLINE_GAIN_COOLDOWN_TICKS = 10;
   private static final int LIGHTNING_RING_COUNT = 4;
   private static final int LIGHTNING_ENTITIES_PER_RING = 8;
   private static final float LIGHTNING_RING_DISTANCE_START = 1.2F;
   private static final float LIGHTNING_RING_DISTANCE_INCREMENT = 1.0F;
   private static final int LIGHTNING_SPAWN_DELAY_PER_RING = 5;
   private static final float LIGHTNING_BASE_DAMAGE = 8.0F;

   public RiptideSovereignArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.RIPTIDE_SOVEREIGN, slot, settings);
   }

   @Override
   protected Set<Type> getImbuableArmorTypes() {
      return Set.of(Type.CHESTPLATE);
   }

   @Override
   protected Map<Type, Integer> getMaxSpellSlots() {
      return Map.of(Type.CHESTPLATE, 1);
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (entity instanceof Player player) {
         if (isWearingFullSet(player)) {
            ItemStack chestplate = player.getItemBySlot(Type.CHESTPLATE.getSlot());
            if (stack == chestplate && chestplate.getItem() == this) {
               if (!level.isClientSide) {
                  CooldownsManager.tickCooldown(chestplate);
               }
            }
         }
      }
   }

   public static void onPlayerTakeDamage(Player player, ItemStack chestplate, Entity attacker) {
      if (isWearingFullSet(player)) {
         if (CooldownsManager.getCooldown(chestplate, "stormline_rank_decrease") <= 0) {
            boolean wasDecreased = StormlineManager.decreaseRank(chestplate, player);
            if (wasDecreased && attacker != null) {
               triggerLightningDischarge(player, attacker);
               CooldownsManager.setCooldown(chestplate, "stormline_rank_decrease", 15, 15);
            }
         }
      }
   }

   public static void onPlayerDealAquaDamage(Player player, ItemStack chestplate) {
      if (isWearingFullSet(player)) {
         if (CooldownsManager.getCooldown(chestplate, "stormline_progression_gain") <= 0) {
            StormlineManager.addFromAquaDamage(chestplate, player);
            CooldownsManager.setCooldown(chestplate, "stormline_progression_gain", 10, 10);
         }
      }
   }

   public static void onPlayerDealLightningDamage(Player player, ItemStack chestplate) {
      if (isWearingFullSet(player)) {
         if (CooldownsManager.getCooldown(chestplate, "stormline_progression_gain") <= 0) {
            StormlineManager.addFromLightningDamage(chestplate, player);
            CooldownsManager.setCooldown(chestplate, "stormline_progression_gain", 10, 10);
         }
      }
   }

   private static void triggerLightningDischarge(Player caster, Entity targetEntity) {
      Level level = caster.level();
      if (!level.isClientSide) {
         float damage = calculateLightningDischargeDamage(caster);
         double centerX = targetEntity.getX();
         double centerY = targetEntity.getY();
         double centerZ = targetEntity.getZ();

         for (int ring = 0; ring < 4; ring++) {
            float currentRingDistance = 1.2F + (float)ring * 1.0F;
            int spawnDelay = ring * 5;
            double ringOffset = ring % 2 == 0 ? 0.0 : Math.PI / 16;

            for (int i = 0; i < 8; i++) {
               double angle = (Math.PI * 2) * (double)i / 8.0 + ringOffset;
               double offsetX = (double)currentRingDistance * Math.cos(angle);
               double offsetZ = (double)currentRingDistance * Math.sin(angle);
               double x = centerX + offsetX;
               double z = centerZ + offsetZ;
               spawnLightningStormEntity(level, caster, x, centerY, z, (float)angle, damage, spawnDelay);
            }
         }
      }
   }

   private static void spawnLightningStormEntity(Level level, Player caster, double x, double y, double z, float rotation, float damage, int spawnDelay) {
      Lightning_Storm_Entity lightning = new Lightning_Storm_Entity(level, x, y, z, rotation, spawnDelay, damage, 0.0F, caster, 1.5F);
      level.addFreshEntity(lightning);
   }

   private static float calculateLightningDischargeDamage(Player player) {
      float spellPowerMultiplier = TOGeneralUtils.getSpellPowerScaling(
         player, AttributeRegistry.LIGHTNING_SPELL_POWER, AttributeRegistry.SPELL_POWER
      );
      return 8.0F * spellPowerMultiplier;
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      tooltip.add(Component.translatable("item.traveloptics.riptide_sovereign_armor.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.riptide_sovereign_armor.tooltip1"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.riptide_sovereign_armor.tooltip2"));
      if (this.type == Type.CHESTPLATE) {
         tooltip.add(Component.literal(""));
         int rank = StormlineManager.getCurrentRank(stack);
         String rankName = StormlineManager.getRankName(stack);
         int[] progress = StormlineManager.getRankProgress(stack);
         int currentProgress = progress[0];
         int requiredForNext = progress[1];
         if (rank == 5) {
            int maxRankRequirement = StormlineManager.RANK_THRESHOLDS[rank - 1] - StormlineManager.RANK_THRESHOLDS[rank - 2];
            currentProgress = maxRankRequirement;
            requiredForNext = maxRankRequirement;
         }

         tooltip.add(
            Component.translatable("item.traveloptics.riptide_sovereign_armor.tooltip.stormline", new Object[]{rank, rankName})
               .withStyle(ChatFormatting.YELLOW)
               .append(Component.literal(" [" + currentProgress + "/" + requiredForNext + "]").withStyle(ChatFormatting.YELLOW))
         );
      }

      tooltip.add(Component.literal(""));
   }

   public static boolean isWearingFullSet(Player player) {
      return TOArmorUtils.isWearingFullSet(player, RiptideSovereignArmorItem.class);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new RiptideSovereignArmorRenderer(new RiptideSovereignArmorModel());
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   private PlayState armorAnimations(AnimationState<RiptideSovereignArmorItem> animationState) {
      Entity entity = (Entity)animationState.getData(DataTickets.ENTITY);
      if (entity instanceof Player player) {
         if (player.isSwimming()) {
            animationState.getController().setAnimation(RawAnimation.begin().then("swimming", LoopType.LOOP));
         } else if (player.getAbilities().flying || player.isFallFlying()) {
            animationState.getController().setAnimation(RawAnimation.begin().then("fall_flying", LoopType.LOOP));
         } else if (player.onGround()) {
            animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         }
      } else {
         animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
      }

      return PlayState.CONTINUE;
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "riptide_sovereign_armor", 10, this::armorAnimations)});
   }
}
