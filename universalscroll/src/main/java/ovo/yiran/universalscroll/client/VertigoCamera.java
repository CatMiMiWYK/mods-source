package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.item.ForgottenHerItem;

/**
 * 镜头旋转只在客户端相机层面做偏移：
 * 不改玩家真实朝向、不广播给其他人，效果结束（或死亡/重新登录）即自动恢复。
 * 事件通过 {@code EventBusSubscriber} 静态注册一次，且只读取本地玩家。
 */
@EventBusSubscriber(modid = UniversalScroll.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class VertigoCamera {

    private VertigoCamera() {
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        MobEffectInstance instance = player.getEffect(UniversalScroll.VERTIGO);
        if (instance == null || instance.getDuration() <= 0) {
            return;
        }

        // 已经过去的 tick 数，0 -> VERTIGO_DURATION
        int elapsed = ForgottenHerItem.VERTIGO_DURATION
                - Math.min(instance.getDuration(), ForgottenHerItem.VERTIGO_DURATION);

        // 水平方向持续自转：约 12 秒一圈（1.5° / tick）
        event.setYaw(event.getYaw() + (float) Math.toDegrees(elapsed * 0.0262D));
        // 垂直方向来回俯仰
        event.setPitch(event.getPitch() + (float) (Math.sin(elapsed * 0.12D) * 32.0D));
        // 轻微的横滚，让画面更晕
        event.setRoll(event.getRoll() + (float) (Math.sin(elapsed * 0.05D) * 8.0D));
    }
}
