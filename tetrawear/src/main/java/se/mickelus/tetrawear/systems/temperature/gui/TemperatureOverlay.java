/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.Window
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.client.gui.overlay.ForgeGui
 *  net.minecraftforge.client.gui.overlay.IGuiOverlay
 *  net.neoforged.neoforge.event.TickEvent$ClientTickEvent
 *  net.neoforged.neoforge.event.TickEvent$Phase
 *  net.neoforged.bus.api.SubscribeEvent
 *  se.mickelus.mutil.gui.GuiAttachment
 *  se.mickelus.mutil.gui.GuiRoot
 */
package se.mickelus.tetrawear.systems.temperature.gui;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.LayeredDraw;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiRoot;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.temperature.gui.TemperatureBar;

public class TemperatureOverlay
extends GuiRoot
implements LayeredDraw.Layer {
    public static TemperatureOverlay instance;
    private boolean offsetBreath;
    private TemperatureBar temperatureBar = new TemperatureBar(GuiAttachment.bottomCenter, 50, -42);

    public TemperatureOverlay(Minecraft mc) {
        super(mc);
        this.addChild(this.temperatureBar);
        instance = this;
        onConfigUpdate();
    }

    public static void onConfigUpdate() {
        if (instance != null) {
            TemperatureOverlay.instance.temperatureBar.setAttachment((GuiAttachment)ConfigHandler.client.temperatureBarAnchor.get());
            TemperatureOverlay.instance.temperatureBar.setX((Integer)ConfigHandler.client.temperatureBarX.get());
            TemperatureOverlay.instance.temperatureBar.setY((Integer)ConfigHandler.client.temperatureBarY.get());
            TemperatureOverlay.instance.offsetBreath = (Boolean)ConfigHandler.client.temperatureBarBreathShift.get();
        }
    }

    @SubscribeEvent
    public void onclientTick(ClientTickEvent.Post event) {
        if (this.mc.player != null && this.mc.player.level().getGameTime() % 20L == 0L) {
            this.temperatureBar.update((Player)this.mc.player);
            Window window = this.mc.getWindow();
            this.setWidth(window.getGuiScaledWidth());
            this.setHeight(window.getGuiScaledHeight());
        }
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (this.isVisible() && this.mc.player != null && !this.mc.options.hideGui) {
            this.setWidth(graphics.guiWidth());
            this.setHeight(graphics.guiHeight());
            boolean shouldOffsetBreath = this.offsetBreath && (this.mc.player.getAirSupply() < this.mc.player.getMaxAirSupply() || this.mc.player.isEyeInFluid(FluidTags.WATER));
            this.draw(graphics, 0, shouldOffsetBreath ? -10 : 0, 0, 0, 0, 0, 1.0f);
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
    }
}

