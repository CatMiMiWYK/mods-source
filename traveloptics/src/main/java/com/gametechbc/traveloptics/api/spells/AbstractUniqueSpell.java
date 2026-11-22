package com.gametechbc.traveloptics.api.spells;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;

public abstract class AbstractUniqueSpell extends AbstractSpell {
   public boolean allowLooting() {
      return false;
   }

   public boolean allowCrafting() {
      return false;
   }
}
