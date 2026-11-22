package com.gametechbc.traveloptics.item.staff;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.GeoStaffItem;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.entity.item.wand_of_final_light.WandOfFinalLightRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.IPresetSpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.StaffTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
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

public class WandOfFinalLightItem extends GeoStaffItem implements UniqueItem, IPresetSpellContainer {
   public static ItemDisplayContext transformType;
   private static final RawAnimation SUPERNOVA_ANIMATION = RawAnimation.begin().thenPlay("supernova_cast");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final java.util.function.Supplier<StaffTier> FINAL_LIGHT_TIER = () -> new StaffTier(
      11.0F * ((Double)SpellsConfig.wandOfFinalLightDamageMultiplier.get()).floatValue(),
      -3.0F * ((Double)SpellsConfig.wandOfFinalLightAttackSpeedMultiplier.get()).floatValue(),
      new AttributeContainer[]{
         new AttributeContainer(
            AttributeRegistry.ENDER_SPELL_POWER, 0.3 * (Double)SpellsConfig.wandOfFinalLightEnderSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
         ),
         new AttributeContainer(
            AttributeRegistry.COOLDOWN_REDUCTION, 0.2 * (Double)SpellsConfig.wandOfFinalLightCooldownReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
         ),
         new AttributeContainer(
            AttributeRegistry.CAST_TIME_REDUCTION, 0.2 * (Double)SpellsConfig.wandOfFinalLightCastTimeReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
         )
      }
   );

   public WandOfFinalLightItem() {
      super(ItemPropertiesHelper.equipment().stacksTo(1).rarity(TravelopticsItems.RARITY_VOID).fireResistant(), FINAL_LIGHT_TIER);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (entity instanceof Player player && level instanceof ServerLevel serverLevel) {
         MagicData magicData = MagicData.getPlayerMagicData(player);
         if (magicData.isCasting() && "traveloptics:supernova".equals(magicData.getCastingSpellId())) {
            ItemStack mainHand = player.getMainHandItem();
            this.triggerAnim(player, GeoItem.getOrAssignId(mainHand, serverLevel), "supernova", "supernova_animation");
         }
      }
   }

   public void initializeSpellContainer(ItemStack itemStack) {
      if (itemStack != null) {
         if (!ISpellContainer.isSpellContainer(itemStack)) {
            io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable spellContainer = ISpellContainer.create(1, true, false).mutableCopy();
            spellContainer.addSpell((AbstractSpell)TravelopticsSpells.SUPERNOVA_SPELL.get(), 1, true);
            io.redspace.ironsspellbooks.api.spells.ISpellContainer.set(itemStack, spellContainer.toImmutable());
         }
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.supernova_staff.tooltip").withStyle(ChatFormatting.GOLD));
      tooltip.add(Component.translatable("item.traveloptics.supernova_staff.tooltip1").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.literal(""));
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new WandOfFinalLightRenderer();
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "supernova", 5, state -> PlayState.STOP).triggerableAnim("supernova_animation", SUPERNOVA_ANIMATION)
         }
      );
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
