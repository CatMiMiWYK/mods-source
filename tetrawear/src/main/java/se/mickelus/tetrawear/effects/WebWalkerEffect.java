/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.tags.TagKey
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 *  se.mickelus.tetra.effect.ItemEffect
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class WebWalkerEffect {
    public static final TagKey<Block> webTag = BlockTags.create((ResourceLocation)ResourceLocation.fromNamespaceAndPath("tetrawear", "web_walkable"));
    private static final ItemEffect webWalker = ItemEffect.get((String)"webWalker");
    private static final Vec3 unitVector = new Vec3(1.0, 1.0, 1.0);

    public static void perform(Entity entity, BlockState blockState, Vec3 motionMultiplier) {
        if (blockState.is(webTag) && entity instanceof LivingEntity) {
            int effectLevel;
            LivingEntity livingEntity = (LivingEntity)entity;
            if (livingEntity.stuckSpeedMultiplier.lengthSqr() > 1.0E-7 && livingEntity.stuckSpeedMultiplier.lengthSqr() < 1.0 && (effectLevel = ArmorHelper.getArmorEffects(livingEntity).getLevel(webWalker)) > 0) {
                double multiplier = Mth.clamp((double)((double)effectLevel / 100.0), (double)0.0, (double)1.0);
                livingEntity.stuckSpeedMultiplier = motionMultiplier.lerp(unitVector, multiplier);
            }
        }
    }
}

