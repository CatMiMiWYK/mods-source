package com.gametechbc.traveloptics.api.item;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.IPresetSpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public abstract class GeoMagicSpearItem extends GeoSpearItem implements IPresetSpellContainer {
   public GeoMagicSpearItem(Properties properties, double damage) {
      super(properties, damage);
   }

   public void initializeSpellContainer(ItemStack itemStack) {
      if (itemStack != null && this.isImbuable()) {
         if (!ISpellContainer.isSpellContainer(itemStack)) {
            int slots = this.getMaxSpellSlots();
            ISpellContainerMutable spellContainer = ISpellContainer.create(slots, this.isAddToSpellWheel(), this.mustBeEquipped()).mutableCopy();
            Map<AbstractSpell, GeoMagicSpearItem.SpellData> spells = this.getSpellsToAdd();

            for (Entry<AbstractSpell, GeoMagicSpearItem.SpellData> entry : spells.entrySet()) {
               AbstractSpell spell = entry.getKey();
               GeoMagicSpearItem.SpellData data = entry.getValue();
               spellContainer.addSpell(spell, data.level, data.unlocked);
            }

            ISpellContainer.set(itemStack, spellContainer.toImmutable());
         }
      }
   }

   protected boolean isImbuable() {
      return true;
   }

   protected abstract int getMaxSpellSlots();

   protected Map<AbstractSpell, GeoMagicSpearItem.SpellData> getSpellsToAdd() {
      return Collections.emptyMap();
   }

   protected boolean isAddToSpellWheel() {
      return true;
   }

   protected boolean mustBeEquipped() {
      return false;
   }

   public static class SpellData {
      public final int level;
      public final boolean unlocked;

      public SpellData(int level, boolean unlocked) {
         this.level = level;
         this.unlocked = unlocked;
      }
   }
}
