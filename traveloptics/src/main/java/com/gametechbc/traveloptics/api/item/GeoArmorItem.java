package com.gametechbc.traveloptics.api.item;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.api.item.armor.ArmorAttributeEntry;
import com.gametechbc.traveloptics.api.item.armor.TravelopticsArmorMaterial;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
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
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public abstract class GeoArmorItem extends ArmorItem implements GeoItem {
   private final Multimap<Holder<Attribute>, AttributeModifier> ARMOR_ATTRIBUTES;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public GeoArmorItem(TravelopticsArmorMaterial material, Type type, Properties settings) {
      super(material.asHolder(), type, settings);
      Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();
      float defense = (float)material.getDefenseForType(type);
      float toughness = material.getToughness();
      float knockbackResistance = material.getKnockbackResistance();
      String slotSuffix = type.getName();
      builder.put(Attributes.ARMOR, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "armor_" + slotSuffix), (double)defense, Operation.ADD_VALUE));
      builder.put(
         Attributes.ARMOR_TOUGHNESS,
         new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "armor_toughness_" + slotSuffix), (double)toughness, Operation.ADD_VALUE)
      );
      if (knockbackResistance > 0.0F) {
         builder.put(
            Attributes.KNOCKBACK_RESISTANCE,
            new AttributeModifier(
               ResourceLocation.fromNamespaceAndPath("traveloptics", "armor_knockback_resistance_" + slotSuffix), (double)knockbackResistance, Operation.ADD_VALUE
            )
         );
      }

      for (ArmorAttributeEntry entry : material.getAdditionalAttributes()) {
         if (entry.appliesTo(type)) {
            builder.put(entry.attribute(), entry.modifier());
         }
      }

      this.ARMOR_ATTRIBUTES = builder.build();
   }

   public ItemAttributeModifiers getDefaultAttributeModifiers() {
      ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
      EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(this.type.getSlot());
      this.ARMOR_ATTRIBUTES.forEach((attribute, modifier) -> builder.add(attribute, modifier, group));
      return builder.build();
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "controller", 20, this::predicate)});
   }

   private PlayState predicate(AnimationState<GeoArmorItem> TravelopticsArmorItemAnimationState) {
      TravelopticsArmorItemAnimationState.getController().setAnimation(RawAnimation.begin().thenLoop("idle"));
      return PlayState.CONTINUE;
   }

   public void onArmorTick(ItemStack stack, Level world, Player player) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private GeoArmorRenderer<?> renderer;

         @NotNull
         public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
            if (this.renderer == null) {
               this.renderer = GeoArmorItem.this.supplyRenderer();
            }

            this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
            return this.renderer;
         }
      });
   }

   @OnlyIn(Dist.CLIENT)
   public abstract GeoArmorRenderer<?> supplyRenderer();
}
