package ovo.yiran.universalscroll.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 红军军装全套的“铁壁”效果：仅作为来源标记，真正的减伤在
 * {@code RedArmyArmorSet#onIncomingDamage} 里统一处理（固定 80%，等价于抗性 IV）。
 * 这样不会和原版抗性药水共用同一个 MobEffect，避免等级互相覆盖。
 */
public class RedArmyGuardEffect extends MobEffect {
    public RedArmyGuardEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xC12722);
    }
}
