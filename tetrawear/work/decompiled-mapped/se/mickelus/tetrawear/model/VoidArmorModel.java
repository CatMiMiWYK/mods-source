/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ImmutableMap
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package se.mickelus.tetrawear.model;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Collections;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class VoidArmorModel<T extends LivingEntity>
extends HumanoidModel<T> {
    private static final ModelPart emptyPart = new ModelPart(Collections.emptyList(), Collections.emptyMap());
    private static final ModelPart emptyParent = new ModelPart(Collections.emptyList(), (Map)ImmutableMap.builder().put((Object)"head", (Object)emptyPart).put((Object)"hat", (Object)emptyPart).put((Object)"body", (Object)emptyPart).put((Object)"right_arm", (Object)emptyPart).put((Object)"left_arm", (Object)emptyPart).put((Object)"right_leg", (Object)emptyPart).put((Object)"left_leg", (Object)emptyPart).build());

    public VoidArmorModel() {
        super(emptyParent);
    }

    public void renderToBuffer(PoseStack matrixStackIn, VertexConsumer bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
    }
}

