package com.gametechbc.traveloptics.item;

import com.gametechbc.traveloptics.api.item.GeoMagicSpearItem;
import com.gametechbc.traveloptics.config.WeaponConfig;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public abstract class UnbreakableGeoMagicSpear extends GeoMagicSpearItem {
   public UnbreakableGeoMagicSpear(Properties properties, double damage) {
      super(properties, damage);
   }

   public boolean isDamageable(ItemStack stack) {
      return (Boolean)WeaponConfig.weaponsShouldBeBreakable.get();
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected abstract BlockEntityWithoutLevelRenderer getRenderer();
}
