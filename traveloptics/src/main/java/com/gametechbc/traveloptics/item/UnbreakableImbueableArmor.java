package com.gametechbc.traveloptics.item;

import com.gametechbc.traveloptics.api.item.AbstractImbuableArmorItem;
import com.gametechbc.traveloptics.api.item.armor.TravelopticsArmorMaterial;
import com.gametechbc.traveloptics.config.ArmorConfig;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;

public abstract class UnbreakableImbueableArmor extends AbstractImbuableArmorItem {
   public UnbreakableImbueableArmor(TravelopticsArmorMaterial material, Type type, Properties settings) {
      super(material, type, settings);
   }

   public boolean isDamageable(ItemStack stack) {
      return (Boolean)ArmorConfig.armorsShouldBeBreakable.get();
   }

   public boolean isEnchantable(ItemStack stack) {
      return true;
   }

   @Override
   protected abstract Set<Type> getImbuableArmorTypes();

   @Override
   protected abstract Map<Type, Integer> getMaxSpellSlots();
}
