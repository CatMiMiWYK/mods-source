package com.gametechbc.traveloptics.api.item;

import net.minecraft.resources.ResourceLocation;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import java.util.Map.Entry;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public abstract class GeoSpearItem extends Item implements GeoItem {
   private final Multimap<Holder<Attribute>, AttributeModifier> defaultModifiers;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public GeoSpearItem(Properties properties, double damage) {
      super(properties);
      Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();
      builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "tool_modifier"), damage, Operation.ADD_VALUE));
      builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "tool_modifier_speed"), -3.0, Operation.ADD_VALUE));
      this.defaultModifiers = builder.build();
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity hurtEntity, LivingEntity player) {
      stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
      return true;
   }

   public boolean mineBlock(ItemStack itemStack, Level level, BlockState state, BlockPos blockPos, LivingEntity livingEntity) {
      if ((double)state.getDestroySpeed(level, blockPos) != 0.0) {
         itemStack.hurtAndBreak(2, livingEntity, EquipmentSlot.MAINHAND);
      }

      return true;
   }

   public ItemAttributeModifiers getDefaultAttributeModifiers() {
      ItemAttributeModifiers modifiers = super.getDefaultAttributeModifiers();

      for (Entry<Holder<Attribute>, AttributeModifier> entry : this.defaultModifiers.entries()) {
         modifiers = modifiers.withModifierAdded(entry.getKey(), entry.getValue(), EquipmentSlotGroup.MAINHAND);
      }

      return modifiers;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.SPEAR;
   }

   public int getUseDuration(ItemStack stack) {
      return 72000;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
      ItemStack itemstack = player.getItemInHand(interactionHand);
      if (itemstack.isDamageableItem() && itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1) {
         return InteractionResultHolder.pass(itemstack);
      } else {
         player.startUsingItem(interactionHand);
         return InteractionResultHolder.consume(itemstack);
      }
   }

   public float getPowerForTime(int i) {
      float f = (float)i / 20.0F;
      f = (f * f + f * 2.0F) / 3.0F;
      if (f > 1.0F) {
         f = 1.0F;
      }

      return f;
   }

   @OnlyIn(Dist.CLIENT)
   protected abstract BlockEntityWithoutLevelRenderer getRenderer();

   private PlayState idlePredicate(AnimationState<GeoSpearItem> event) {
      event.getController().setAnimation(RawAnimation.begin().thenLoop("idle"));
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "controller", 20, this::idlePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private final BlockEntityWithoutLevelRenderer renderer = GeoSpearItem.this.getRenderer();

         @NotNull
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return this.renderer;
         }
      });
   }
}
