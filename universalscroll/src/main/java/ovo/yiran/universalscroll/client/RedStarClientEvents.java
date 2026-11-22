package ovo.yiran.universalscroll.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import ovo.yiran.universalscroll.UniversalScroll;

/** 游戏总线：演出期间的镜头与 FOV。 */
@EventBusSubscriber(modid = UniversalScroll.MODID, value = Dist.CLIENT)
public final class RedStarClientEvents {
    private RedStarClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        RedStarShowClient.tick();
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!RedStarShowClient.isActive()) {
            return;
        }
        event.setYaw(event.getYaw() + RedStarShowClient.yawOffset());
        event.setPitch(event.getPitch() + RedStarShowClient.pitchOffset());
        event.setRoll(event.getRoll() + RedStarShowClient.roll());
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (!RedStarShowClient.isActive()) {
            return;
        }
        event.setFOV(event.getFOV() * RedStarShowClient.fovScale());
    }
}
