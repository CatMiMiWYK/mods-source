package com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.thorns_of_oblivion.base.ThornsOfOblivionRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.entity.projectile.Amethyst_Cluster_Projectile_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ThornsOfOblivionItem extends UnbreakableGeoMagicSword {
   private static ItemDisplayContext transformType;
   protected int swingCounter = 0;

   public ThornsOfOblivionItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new ThornsOfOblivionItem.ThornsOfOblivionTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_NATURAL), imbuedSpells);
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      this.swingCounter++;
      if (this.swingCounter >= this.getSwingThreshold()) {
         if (attacker.level() instanceof ServerLevel serverLevel) {
            this.shootClusterProjectiles(serverLevel, attacker, stack);
         }

         this.swingCounter = 0;
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   protected int getSwingThreshold() {
      return 7;
   }

   protected void shootClusterProjectiles(ServerLevel serverLevel, LivingEntity entity, ItemStack stack) {
      int clusterCount = 12;
      double angleBetween = (Math.PI * 2) / (double)clusterCount;

      for (int i = 0; i < clusterCount; i++) {
         double angle = angleBetween * (double)i;
         double offsetX = Math.sin(angle) * 6.0;
         double offsetZ = Math.cos(angle) * 6.0;
         double motionScale = 1.5;
         Vec3 motion = new Vec3(offsetX, 0.0, offsetZ).normalize().scale(motionScale);
         Amethyst_Cluster_Projectile_Entity amethystCluster = new Amethyst_Cluster_Projectile_Entity(
            (EntityType)ModEntities.AMETHYST_CLUSTER_PROJECTILE.get(), serverLevel, entity, 10.0F
         );
         amethystCluster.moveTo(entity.getX(), entity.getY() + 1.5, entity.getZ(), 0.0F, 0.0F);
         amethystCluster.setDeltaMovement(motion);
         serverLevel.addFreshEntity(amethystCluster);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Thorn Cascade"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_zero").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal("§fEvery §b7th §fhit guarantees §b12 §fAmethyst Cluster Projectiles, launching in every direction."));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§7☆ [Evo 1] Decreases swing counter to activate the ability §3-2."));
         tooltip.add(Component.literal("§7☆ [Evo 2] Now has §32 Manifestations, §7Circular & Conical."));
         tooltip.add(Component.literal("§7☆ [Evo 3] Increases projectile count by §3+50% §7to both Manifestations."));
      } else {
         tooltip.add(Component.literal("§7☆☆☆"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ThornsOfOblivionRenderer();
   }

   private static class ThornsOfOblivionTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.thornsOblivionDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.4 * (Double)WeaponConfig.thornsOblivionAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(13.0 * (Double)WeaponConfig.thornsOblivionDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.VERDANT_SPELLWEAVE_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.NATURE_SPELL_POWER, 0.1 * (Double)WeaponConfig.thornsOblivionNatureSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.ENDER_SPELL_POWER, 0.1 * (Double)WeaponConfig.thornsOblivionEnderSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(AttributeRegistry.MAX_MANA, 0.15 * (Double)WeaponConfig.thornsOblivionMaxManaMultiplier.get(), Operation.ADD_MULTIPLIED_BASE)
         };
      }
   }
}
