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
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;

public class ModelPartLookup {
    @OnlyIn(value=Dist.CLIENT)
    private static final Map<HumanoidModelPartType, Function<HumanoidModel<? extends LivingEntity>, ModelPart>> lookupMap = Maps.newEnumMap((Map)ImmutableMap.of((Object)((Object)HumanoidModelPartType.head), model -> model.head, (Object)((Object)HumanoidModelPartType.hat), model -> model.hat, (Object)((Object)HumanoidModelPartType.body), model -> model.body, (Object)((Object)HumanoidModelPartType.rightArm), model -> model.rightArm, (Object)((Object)HumanoidModelPartType.leftArm), model -> model.leftArm, (Object)((Object)HumanoidModelPartType.rightLeg), model -> model.rightLeg, (Object)((Object)HumanoidModelPartType.leftLeg), model -> model.leftLeg));
    @OnlyIn(value=Dist.CLIENT)
    private static final Map<HumanoidModelPartType, Function<PlayerModel<? extends LivingEntity>, ModelPart>> playerLookupMap = Maps.newEnumMap((Map)ImmutableMap.builder().put((Object)HumanoidModelPartType.head, model -> model.head).put((Object)HumanoidModelPartType.hat, model -> model.hat).put((Object)HumanoidModelPartType.body, model -> model.body).put((Object)HumanoidModelPartType.rightArm, model -> model.rightArm).put((Object)HumanoidModelPartType.leftArm, model -> model.leftArm).put((Object)HumanoidModelPartType.rightLeg, model -> model.rightLeg).put((Object)HumanoidModelPartType.leftLeg, model -> model.leftLeg).put((Object)HumanoidModelPartType.leftSleeve, model -> model.leftSleeve).put((Object)HumanoidModelPartType.rightSleeve, model -> model.rightSleeve).put((Object)HumanoidModelPartType.leftPants, model -> model.leftPants).put((Object)HumanoidModelPartType.rightPants, model -> model.rightPants).put((Object)HumanoidModelPartType.jacket, model -> model.jacket).build());

    @OnlyIn(value=Dist.CLIENT)
    public static ModelPart getPart(HumanoidModelPartType type, HumanoidModel<? extends LivingEntity> model) {
        return lookupMap.get((Object)type).apply(model);
    }

    @OnlyIn(value=Dist.CLIENT)
    public static ModelPart getPart(HumanoidModelPartType type, PlayerModel<? extends LivingEntity> model) {
        return playerLookupMap.get((Object)type).apply(model);
    }
}

