package com.gametechbc.traveloptics.api.item.armor;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;

/**
 * ArmorMaterial is a record in 1.21, so this is no longer a subtype of it. Implementations build the
 * vanilla record on demand and expose it through a holder, which is what ArmorItem expects.
 */
public interface TravelopticsArmorMaterial {
   List<ArmorAttributeEntry> getAdditionalAttributes();

   int getDefenseForType(net.minecraft.world.item.ArmorItem.Type type);

   float getToughness();

   float getKnockbackResistance();

   Holder<ArmorMaterial> asHolder();
}
