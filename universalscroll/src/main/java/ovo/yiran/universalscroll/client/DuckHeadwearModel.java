package ovo.yiran.universalscroll.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import ovo.yiran.universalscroll.UniversalScroll;

/**
 * 小黄鸭头饰·小号的模型。
 * <p>
 * 几何直接复用 {@link SakuraRibbonModel#createBodyLayer()}（同一张 64×64 贴图、同一套 UV），
 * 只在渲染时以「头顶平面 y = -8」为支点整体缩到 {@link #SCALE} 倍：
 * 鸭子依旧坐在头顶，但只有原来的 0.68 大小，不会把人物脑袋整个包住。
 */
public class DuckHeadwearModel extends SakuraRibbonModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "duck_headwear"), "main");

    /** 整体缩放比例（相对原版小黄鸭）。 */
    public static final float SCALE = 0.68F;

    /** 头顶平面在模型空间里是 y = -8 像素，即 -0.5 格；缩放以它为支点，鸭子不会陷进脑袋。 */
    private static final float PIVOT_Y = -0.5F;

    public DuckHeadwearModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return SakuraRibbonModel.createBodyLayer();
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               int color) {
        poseStack.pushPose();
        poseStack.translate(0.0F, PIVOT_Y, 0.0F);
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0F, -PIVOT_Y, 0.0F);
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }
}
