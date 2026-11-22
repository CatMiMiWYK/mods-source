package com.gametechbc.traveloptics.api.item;

import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import io.redspace.ironsspellbooks.item.weapons.StaffTier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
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

public abstract class GeoStaffItem extends StaffItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final Supplier<StaffTier> staffTier;

   public GeoStaffItem(Properties properties, Supplier<StaffTier> staffTier) {
      super(properties);
      this.staffTier = staffTier;
   }

   public ItemAttributeModifiers getDefaultAttributeModifiers() {
      ItemAttributeModifiers modifiers = super.getDefaultAttributeModifiers();
      StaffTier tier = this.staffTier.get();
      if (tier != null) {
         modifiers = modifiers.withModifierAdded(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(
               ResourceLocation.fromNamespaceAndPath("traveloptics", "staff_attack_damage"),
               (double)tier.getAttackDamageBonus(),
               Operation.ADD_VALUE
            ),
            EquipmentSlotGroup.MAINHAND
         );
         modifiers = modifiers.withModifierAdded(
            Attributes.ATTACK_SPEED,
            new AttributeModifier(
               ResourceLocation.fromNamespaceAndPath("traveloptics", "staff_attack_speed"),
               (double)(tier.getSpeed() - 4.0F),
               Operation.ADD_VALUE
            ),
            EquipmentSlotGroup.MAINHAND
         );

         for (AttributeContainer additional : tier.getAdditionalAttributes()) {
            modifiers = modifiers.withModifierAdded(additional.attribute(), additional.createModifier("staff_attribute"), EquipmentSlotGroup.MAINHAND);
         }
      }

      return modifiers;
   }

   @OnlyIn(Dist.CLIENT)
   protected abstract BlockEntityWithoutLevelRenderer getRenderer();

   private PlayState idlePredicate(AnimationState<GeoStaffItem> event) {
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
         private final BlockEntityWithoutLevelRenderer renderer = GeoStaffItem.this.getRenderer();

         @NotNull
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return this.renderer;
         }
      });
   }
}
