package com.gametechbc.traveloptics.network.compat;

import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/** 旧版 ChannelBuilder 的最小兼容实现，最终产出 {@link SimpleChannel}。 */
public final class ChannelBuilder {
    private final ResourceLocation name;

    private ChannelBuilder(ResourceLocation name) {
        this.name = name;
    }

    public static ChannelBuilder named(ResourceLocation name) {
        return new ChannelBuilder(name);
    }

    public ChannelBuilder networkProtocolVersion(Supplier<String> version) {
        return this;
    }

    public ChannelBuilder clientAcceptedVersions(Predicate<String> predicate) {
        return this;
    }

    public ChannelBuilder serverAcceptedVersions(Predicate<String> predicate) {
        return this;
    }

    public SimpleChannel simpleChannel() {
        return new SimpleChannel(this.name);
    }
}
