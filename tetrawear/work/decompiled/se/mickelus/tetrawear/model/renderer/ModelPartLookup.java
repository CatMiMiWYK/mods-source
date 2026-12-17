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
    private static final Map<HumanoidModelPartType, Function<HumanoidModel<? extends LivingEntity>, ModelPart>> lookupMap = Maps.newEnumMap((Map)ImmutableMap.of((Object)((Object)HumanoidModelPartType.head), model -> model.f_102808_, (Object)((Object)HumanoidModelPartType.hat), model -> model.f_102809_, (Object)((Object)HumanoidModelPartType.body), model -> model.f_102810_, (Object)((Object)HumanoidModelPartType.rightArm), model -> model.f_102811_, (Object)((Object)HumanoidModelPartType.leftArm), model -> model.f_102812_, (Object)((Object)HumanoidModelPartType.rightLeg), model -> model.f_102813_, (Object)((Object)HumanoidModelPartType.leftLeg), model -> model.f_102814_));
    @OnlyIn(value=Dist.CLIENT)
    private static final Map<HumanoidModelPartType, Function<PlayerModel<? extends LivingEntity>, ModelPart>> playerLookupMap = Maps.newEnumMap((Map)ImmutableMap.builder().put((Object)HumanoidModelPartType.head, model -> model.f_102808_).put((Object)HumanoidModelPartType.hat, model -> model.f_102809_).put((Object)HumanoidModelPartType.body, model -> model.f_102810_).put((Object)HumanoidModelPartType.rightArm, model -> model.f_102811_).put((Object)HumanoidModelPartType.leftArm, model -> model.f_102812_).put((Object)HumanoidModelPartType.rightLeg, model -> model.f_102813_).put((Object)HumanoidModelPartType.leftLeg, model -> model.f_102814_).put((Object)HumanoidModelPartType.leftSleeve, model -> model.f_103374_).put((Object)HumanoidModelPartType.rightSleeve, model -> model.f_103375_).put((Object)HumanoidModelPartType.leftPants, model -> model.f_103376_).put((Object)HumanoidModelPartType.rightPants, model -> model.f_103377_).put((Object)HumanoidModelPartType.jacket, model -> model.f_103378_).build());

    @OnlyIn(value=Dist.CLIENT)
    public static ModelPart getPart(HumanoidModelPartType type, HumanoidModel<? extends LivingEntity> model) {
        return lookupMap.get((Object)type).apply(model);
    }

    @OnlyIn(value=Dist.CLIENT)
    public static ModelPart getPart(HumanoidModelPartType type, PlayerModel<? extends LivingEntity> model) {
        return playerLookupMap.get((Object)type).apply(model);
    }
}

