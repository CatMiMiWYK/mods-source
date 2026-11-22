package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import ovo.yiran.universalscroll.UniversalScroll;
import org.lwjgl.glfw.GLFW;

/** 客户端天幕：tick 驱动、预览的滚轮分流、预览 HUD。 */
@EventBusSubscriber(modid = UniversalScroll.MODID, value = Dist.CLIENT)
public final class SkyScreenClientEvents {
    private SkyScreenClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        SkyScreenPreview.tick();
        SkyScreenShow.tick();
    }

    /**
     * 预览态独占滚轮：
     * Ctrl+滚轮 切轴，Alt+滚轮 缩放，其余情况在当前轴上转倾角。
     * 事件在这里被取消，避免顺带切换物品栏或被疾跑/潜行逻辑吃到。
     */
    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (!SkyScreenPreview.isActive()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null) {
            return;
        }
        double delta = event.getScrollDeltaY();
        if (delta == 0.0D) {
            return;
        }
        long window = minecraft.getWindow().getWindow();
        boolean ctrl = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
        boolean alt = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS;
        if (ctrl) {
            SkyScreenPreview.cycleAxis(delta);
        } else if (alt) {
            SkyScreenPreview.scaleBy(delta);
        } else {
            SkyScreenPreview.rotateAxis(delta);
        }
        event.setCanceled(true);
    }

    /** 预览里再右键一次 = 确认开演；这里取消原版使用，避免又触发一次物品。 */
    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (!SkyScreenPreview.isActive() || !event.isUseItem()) {
            return;
        }
        SkyScreenPreview.confirm();
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    /** Backspace 直接退出预览，V 在候选片源之间循环；Esc 走暂停菜单的拦截（见下）。 */
    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (!SkyScreenPreview.isActive() || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        if (event.getKey() == GLFW.GLFW_KEY_BACKSPACE) {
            SkyScreenPreview.close(false);
        } else if (event.getKey() == GLFW.GLFW_KEY_V) {
            SkyScreenPreview.nextSource();
        }
    }

    /** 预览态按 Esc：不弹暂停菜单，直接退出预览。 */
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (SkyScreenPreview.isActive() && event.getNewScreen() instanceof PauseScreen) {
            SkyScreenPreview.close(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        SkyScreenPreview.renderHud(event.getGuiGraphics());
    }
}
