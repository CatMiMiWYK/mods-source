/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ImmutableMap
 *  com.google.common.collect.Maps
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.world.entity.LivingEntity
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 */
package se.mickelus.tetrawear.model.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;

public class ModelPartLookup {
    @OnlyIn(value=Dist.CLIENT)
    private static final Map<HumanoidModelPartType, Function<HumanoidModel<? extends LivingEntity>, ModelPart>> lookupMap = Maps.newEnumMap(ImmutableMap.<HumanoidModelPartType, Function<HumanoidModel<? extends LivingEntity>, ModelPart>>builder()
            .put(HumanoidModelPartType.head, model -> model.head)
            .put(HumanoidModelPartType.hat, model -> model.hat)
            .put(HumanoidModelPartType.body, model -> model.body)
            .put(HumanoidModelPartType.rightArm, model -> model.rightArm)
            .put(HumanoidModelPartType.leftArm, model -> model.leftArm)
            .put(HumanoidModelPartType.rightLeg, model -> model.rightLeg)
            .put(HumanoidModelPartType.leftLeg, model -> model.leftLeg).build());
    @OnlyIn(value=Dist.CLIENT)
    private static final Map<HumanoidModelPartType, Function<PlayerModel<? extends LivingEntity>, ModelPart>> playerLookupMap = Maps.newEnumMap(ImmutableMap.<HumanoidModelPartType, Function<PlayerModel<? extends LivingEntity>, ModelPart>>builder()
            .put(HumanoidModelPartType.head, model -> model.head)
            .put(HumanoidModelPartType.hat, model -> model.hat)
            .put(HumanoidModelPartType.body, model -> model.body)
            .put(HumanoidModelPartType.rightArm, model -> model.rightArm)
            .put(HumanoidModelPartType.leftArm, model -> model.leftArm)
            .put(HumanoidModelPartType.rightLeg, model -> model.rightLeg)
            .put(HumanoidModelPartType.leftLeg, model -> model.leftLeg)
            .put(HumanoidModelPartType.leftSleeve, model -> model.leftSleeve)
            .put(HumanoidModelPartType.rightSleeve, model -> model.rightSleeve)
            .put(HumanoidModelPartType.leftPants, model -> model.leftPants)
            .put(HumanoidModelPartType.rightPants, model -> model.rightPants)
            .put(HumanoidModelPartType.jacket, model -> model.jacket).build());

    @OnlyIn(value=Dist.CLIENT)
    public static ModelPart getPart(HumanoidModelPartType type, HumanoidModel<? extends LivingEntity> model) {
        return lookupMap.get((Object)type).apply(model);
    }

    @OnlyIn(value=Dist.CLIENT)
    public static ModelPart getPart(HumanoidModelPartType type, PlayerModel<? extends LivingEntity> model) {
        return playerLookupMap.get((Object)type).apply(model);
    }
}

