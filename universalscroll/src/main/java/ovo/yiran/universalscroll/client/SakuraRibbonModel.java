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
 * 小黄鸭头饰模型（沿用 sakura_ribbon 的注册 id 与模型层名）。
 * <p>
 * 必须继承 {@link HumanoidModel}：护甲层只会把实体头部姿态复制给 {@code HumanoidModel}，
 * 鸭子挂在 {@code head} 之下才能跟着脑袋一起转。其余身体部件留空，遮挡由 {@code renderToBuffer} 收窄到头部。
 * <p>
 * 坐标沿用头部的模型空间（y 向下为正，头顶平面在 y = -8）。
 */
public class SakuraRibbonModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "sakura_ribbon"), "main");

    /** 整只鸭子，供 {@code setupModelAnimations} 做轻微摆动。 */
    public final ModelPart duck;

    /** 正戴的基准姿态：居中摆在头顶正中，不偏不歪。 */
    public static final float BASE_X = 0.0F;
    public static final float BASE_Y = -8.0F;
    public static final float BASE_Z = 0.0F;
    public static final float BASE_YAW = 0.0F;
    public static final float BASE_TILT = 0.0F;

    public SakuraRibbonModel(ModelPart root) {
        super(root);
        this.duck = this.head.getChild("duck");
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

        // 鸭子自身坐标以「鸭身底面」为 y = 0，旋转支点就落在头顶正中，摆动时不会甩飞。
        PartDefinition duck = head.addOrReplaceChild("duck", CubeListBuilder.create(),
                PartPose.offsetAndRotation(BASE_X, BASE_Y, BASE_Z, 0.0F, BASE_YAW, BASE_TILT));

        // 鸭身
        duck.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.0F, -2.5F, 7, 3, 5),
                PartPose.ZERO);
        // 鸭头
        duck.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(26, 0).addBox(-2.5F, -6.4F, -2.6F, 5, 4, 5),
                PartPose.ZERO);
        // 翘起的尾巴
        duck.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2),
                PartPose.offsetAndRotation(0.0F, -2.0F, 2.6F, -0.6F, 0.0F, 0.0F));
        // 头顶蓬松的呆毛
        duck.addOrReplaceChild("fluff",
                CubeListBuilder.create().texOffs(48, 6).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2),
                PartPose.offsetAndRotation(0.0F, -6.4F, -0.1F, 0.35F, 0.7F, 0.2F));
        // 两侧翅膀
        duck.addOrReplaceChild("wing_left",
                CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -1.5F, -1.5F, 1, 3, 3),
                PartPose.offset(-3.4F, -1.5F, 0.0F));
        duck.addOrReplaceChild("wing_right",
                CubeListBuilder.create().texOffs(10, 14).addBox(0.0F, -1.5F, -1.5F, 1, 3, 3),
                PartPose.offset(3.4F, -1.5F, 0.0F));
        // 橙色鸭嘴
        duck.addOrReplaceChild("beak",
                CubeListBuilder.create().texOffs(22, 14).addBox(-1.5F, -0.5F, -1.0F, 3, 1, 2),
                PartPose.offset(0.0F, -4.3F, -3.0F));
        // 两点黑眼
        duck.addOrReplaceChild("eye_left",
                CubeListBuilder.create().texOffs(48, 14).addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1),
                PartPose.offset(-1.1F, -5.4F, -2.5F));
        duck.addOrReplaceChild("eye_right",
                CubeListBuilder.create().texOffs(54, 14).addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1),
                PartPose.offset(1.1F, -5.4F, -2.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.head.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
