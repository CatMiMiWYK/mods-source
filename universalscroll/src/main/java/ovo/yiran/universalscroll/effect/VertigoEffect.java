package ovo.yiran.universalscroll.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 镜头眩晕：自身没有任何数值效果，只在客户端侧推动相机角度。
 * 标记为 HARMFUL，使「全部负面状态」的分支自然把它一并施加。
 */
public class VertigoEffect extends MobEffect {
    public VertigoEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
