package com.gametechbc.traveloptics.network.compat;

import net.minecraft.server.level.ServerPlayer;

/**
 * 1.21.1 网络兼容层：替代已移除的 {@code net.minecraftforge.network.Context}。
 * 消息体本身仍沿用 1.20.1 的 encode/decode/handle 结构，仅在 dispatch 时包装成本对象。
 */
public final class Context {
    private final ServerPlayer sender;

    public Context(ServerPlayer sender) {
        this.sender = sender;
    }

    /** 由 PayloadHandler 在主线程调用，这里直接执行。 */
    public void enqueueWork(Runnable runnable) {
        runnable.run();
    }

    public ServerPlayer getSender() {
        return this.sender;
    }

    /** 1.21 由网络框架接管，保留空实现以兼容旧代码。 */
    public void setPacketHandled(boolean handled) {
    }
}
