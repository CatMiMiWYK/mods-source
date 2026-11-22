package ovo.yiran.universalscroll.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import ovo.yiran.universalscroll.UniversalScroll;

/**
 * 赛博朋克墨镜的模型。
 * <p>
 * 和「小黄鸭头饰」同一套做法：继承 {@link HumanoidModel}，所有部件挂在 {@code head} 之下，
 * 头部姿态由 NeoForge 复制，墨镜会跟着脑袋一起转；{@link #renderToBuffer} 只画头部。
 * <p>
 * 坐标沿用头部模型空间（y 向下为正，头顶 y = -8，正脸 z = -4）。
 * 镜片、上下框、鼻梁、镜腿都用 64×64 贴图里四个纯色象限取色：
 * (0,0) 石墨金属、(16,0) 镜片玻璃、(32,0) 霓虹青、(48,0) 霓虹品红。
 */
public class CyberShadesModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "cyber_shades"), "main");

    public CyberShadesModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition frame = head.addOrReplaceChild("frame", CubeListBuilder.create(), PartPose.ZERO);

        // 两片镜片：贴在正脸外侧，左右对称。
        frame.addOrReplaceChild("lens_left",
                CubeListBuilder.create().texOffs(16, 0).addBox(-3.9F, -4.5F, -4.45F, 3.2F, 1.9F, 0.25F),
                PartPose.ZERO);
        frame.addOrReplaceChild("lens_right",
                CubeListBuilder.create().texOffs(16, 0).addBox(0.7F, -4.5F, -4.45F, 3.2F, 1.9F, 0.25F),
                PartPose.ZERO);

        // 上框（眉梁）、下框、鼻梁与两侧外框：石墨金属。
        frame.addOrReplaceChild("brow",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.1F, -4.75F, -4.5F, 8.2F, 0.3F, 0.35F),
                PartPose.ZERO);
        frame.addOrReplaceChild("bottom_left",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.9F, -2.75F, -4.45F, 3.2F, 0.25F, 0.3F),
                PartPose.ZERO);
        frame.addOrReplaceChild("bottom_right",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.7F, -2.75F, -4.45F, 3.2F, 0.25F, 0.3F),
                PartPose.ZERO);
        frame.addOrReplaceChild("bridge",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -4.15F, -4.45F, 1.5F, 0.45F, 0.25F),
                PartPose.ZERO);
        frame.addOrReplaceChild("rim_left",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.15F, -4.55F, -4.45F, 0.25F, 1.95F, 0.3F),
                PartPose.ZERO);
        frame.addOrReplaceChild("rim_right",
                CubeListBuilder.create().texOffs(0, 0).addBox(3.9F, -4.55F, -4.45F, 0.25F, 1.95F, 0.3F),
                PartPose.ZERO);

        // 镜腿：沿两鬓往后伸，末端收在耳朵附近。
        frame.addOrReplaceChild("temple_left",
                CubeListBuilder.create().texOffs(0, 4).addBox(-4.32F, -4.2F, -3.6F, 0.25F, 0.45F, 3.4F),
                PartPose.ZERO);
        frame.addOrReplaceChild("temple_right",
                CubeListBuilder.create().texOffs(0, 4).addBox(4.07F, -4.2F, -3.6F, 0.25F, 0.45F, 3.4F),
                PartPose.ZERO);

        // 霓虹细节：镜片下缘一条青线、鼻梁一根青条，两端品红小角标。
        frame.addOrReplaceChild("neon_left",
                CubeListBuilder.create().texOffs(32, 0).addBox(-3.85F, -3.05F, -4.52F, 3.1F, 0.14F, 0.1F),
                PartPose.ZERO);
        frame.addOrReplaceChild("neon_right",
                CubeListBuilder.create().texOffs(32, 0).addBox(0.75F, -3.05F, -4.52F, 3.1F, 0.14F, 0.1F),
                PartPose.ZERO);
        frame.addOrReplaceChild("neon_bridge",
                CubeListBuilder.create().texOffs(32, 0).addBox(-0.6F, -4.2F, -4.53F, 1.2F, 0.1F, 0.1F),
                PartPose.ZERO);
        frame.addOrReplaceChild("accent_left",
                CubeListBuilder.create().texOffs(48, 0).addBox(-4.28F, -4.85F, -4.53F, 0.4F, 0.4F, 0.16F),
                PartPose.ZERO);
        frame.addOrReplaceChild("accent_right",
                CubeListBuilder.create().texOffs(48, 0).addBox(3.88F, -4.85F, -4.53F, 0.4F, 0.4F, 0.16F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               int color) {
        this.head.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
