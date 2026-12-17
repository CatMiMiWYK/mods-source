/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MobType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.food.FoodData
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class LifestealEffect {
    private static final ItemEffect lifesteal = ItemEffect.get((String)"lifesteal");

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        Entity entity = event.getSource().getEntity();
        if (entity instanceof LivingEntity) {
            LivingEntity killer = (LivingEntity)entity;
            int effectLevel = ArmorHelper.getArmorEffects(killer).getLevel((Object)lifesteal);
            double efficiency = ArmorHelper.getArmorEffects(killer).getEfficiency((Object)lifesteal);
            if (effectLevel > 0 && event.getEntity().getMobType() != MobType.UNDEAD) {
                killer.heal((float)effectLevel);
                if (efficiency > 0.0 && killer instanceof Player) {
                    Player player = (Player)killer;
                    FoodData foodData = player.getFoodData();
                    foodData.setSaturation(foodData.getSaturationLevel() + (float)efficiency);
                }
            }
        }
    }
}

