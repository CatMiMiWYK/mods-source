package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.TravelopticsMod;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.armor.UpgradeOrbType;
import io.redspace.ironsspellbooks.item.armor.UpgradeType;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;

public class TravelopticsUpgradeOrbTypes {
   public static final ResourceKey<UpgradeOrbType> ELDRITCH_SPELL_POWER = ResourceKey.create(
      UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY, TravelopticsMod.id("eldritch_power")
   );
   public static final ResourceKey<UpgradeOrbType> AQUA_SPELL_POWER = ResourceKey.create(
      UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY, TravelopticsMod.id("aqua_power")
   );

   public static final UpgradeType ELDRITCH_TYPE = new UpgradeType() {
      public Holder<Attribute> getAttribute() {
         return AttributeRegistry.ELDRITCH_SPELL_POWER;
      }

      public Operation getOperation() {
         return Operation.ADD_MULTIPLIED_BASE;
      }

      public float getAmountPerUpgrade() {
         return 0.05F;
      }

      public ResourceLocation getId() {
         return TravelopticsMod.id("eldritch_power");
      }

      public Optional<Holder<Item>> getContainerItem() {
         return Optional.of((Holder<Item>)TravelopticsItems.ELDRITCH_UPGRADE_ORB);
      }
   };

   public static final UpgradeType AQUA_TYPE = new UpgradeType() {
      public Holder<Attribute> getAttribute() {
         return TravelopticsAttributes.AQUA_SPELL_POWER;
      }

      public Operation getOperation() {
         return Operation.ADD_MULTIPLIED_BASE;
      }

      public float getAmountPerUpgrade() {
         return 0.05F;
      }

      public ResourceLocation getId() {
         return TravelopticsMod.id("aqua_power");
      }

      public Optional<Holder<Item>> getContainerItem() {
         return Optional.of((Holder<Item>)TravelopticsItems.AQUA_UPGRADE_ORB);
      }
   };

   public static void register() {
      UpgradeType.registerUpgrade(ELDRITCH_TYPE);
      UpgradeType.registerUpgrade(AQUA_TYPE);
   }
}
