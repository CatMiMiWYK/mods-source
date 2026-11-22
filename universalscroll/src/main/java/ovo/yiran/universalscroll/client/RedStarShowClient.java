package ovo.yiran.universalscroll.client;

import ovo.yiran.universalscroll.logic.RedStarShow;

/** 五角星演出的客户端镜头状态：轻微收窄 FOV 与横滚摆动。 */
public final class RedStarShowClient {
    private RedStarShowClient() {
    }

    private static boolean active;
    private static int elapsed;

    public static void start() {
        active = true;
        elapsed = 0;
    }

    public static void tick() {
        if (!active) {
            return;
        }
        elapsed++;
        if (elapsed > RedStarShow.DURATION_TICKS) {
            active = false;
        }
    }

    public static boolean isActive() {
        return active;
    }

    private static float envelope() {
        float in = Math.min(1.0F, elapsed / 30.0F);
        float out = Math.min(1.0F, (RedStarShow.DURATION_TICKS - elapsed) / 40.0F);
        return Math.max(0.0F, Math.min(in, out));
    }

    public static float fovScale() {
        return active ? 1.0F - 0.12F * envelope() : 1.0F;
    }

    public static float roll() {
        return active ? (float) Math.sin(elapsed * 0.035D) * 0.65F * envelope() : 0.0F;
    }

    public static float pitchOffset() {
        return active ? (float) Math.sin(elapsed * 0.021D) * 0.5F * envelope() : 0.0F;
    }

    public static float yawOffset() {
        return active ? (float) Math.cos(elapsed * 0.017D) * 0.35F * envelope() : 0.0F;
    }
}
