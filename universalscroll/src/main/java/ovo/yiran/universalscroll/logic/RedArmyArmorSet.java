package ovo.yiran.universalscroll.logic;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.item.RedArmyArmorItem;

/**
 * 红军军装的全套增益。
 * <p>
 * 原版护甲减伤在 20 点处封顶（约 80%），因此单靠拉高 armor 数值并不会真的更硬。
 * 这里用自定义效果 {@code red_army_guard} 作为“铁壁”来源，在
 * {@link #onIncomingDamage} 中直接把伤害乘以 0.2（等同于抗性 IV 的 80% 减免）。
 * 不使用原版抗性效果，喝抗性药水时各自独立计算，不会互相覆盖。
 */
public final class RedArmyArmorSet {
    private RedArmyArmorSet() {
    }

    private static final int REFRESH_TICKS = 40;
    private static final int DURATION = 120;

    public static boolean isFullSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof RedArmyArmorItem
                && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof RedArmyArmorItem
                && player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof RedArmyArmorItem
                && player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof RedArmyArmorItem;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.level().getGameTime() % REFRESH_TICKS != 0L) {
            return;
        }
        if (!isFullSet(player)) {
            return;
        }
        player.addEffect(new MobEffectInstance(UniversalScroll.RED_ARMY_GUARD, DURATION, 0, true, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, DURATION, 0, true, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, DURATION, 0, true, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, DURATION, 0, true, false, true));
    }

    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && isFullSet(player)) {
            event.setDamageMultiplier(0.0F);
        }
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player
                && player.hasEffect(UniversalScroll.RED_ARMY_GUARD)) {
            event.setAmount(event.getAmount() * 0.2F);
        }
    }
}
