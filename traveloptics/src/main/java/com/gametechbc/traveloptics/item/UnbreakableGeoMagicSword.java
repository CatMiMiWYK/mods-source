package com.gametechbc.traveloptics.item;

import com.gametechbc.traveloptics.api.item.GeoMagicSwordItem;
import com.gametechbc.traveloptics.config.WeaponConfig;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public abstract class UnbreakableGeoMagicSword extends GeoMagicSwordItem {
   public <T extends Tier & IronsWeaponTier> UnbreakableGeoMagicSword(T tier, Properties properties, SpellDataRegistryHolder[] spellDataRegistryHolders) {
      super(tier, properties, spellDataRegistryHolders);
   }

   public boolean isDamageable(ItemStack stack) {
      return (Boolean)WeaponConfig.weaponsShouldBeBreakable.get();
   }

   public boolean isEnchantable(ItemStack stack) {
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected abstract BlockEntityWithoutLevelRenderer getRenderer();
}
