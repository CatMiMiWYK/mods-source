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
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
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
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiRoot;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.temperature.gui.TemperatureBar;

public class TemperatureOverlay
extends GuiRoot
implements IGuiOverlay {
    public static TemperatureOverlay instance;
    private boolean offsetBreath;
    private TemperatureBar temperatureBar = new TemperatureBar(GuiAttachment.bottomCenter, 50, -42);

    public TemperatureOverlay(Minecraft mc) {
        super(mc);
        this.addChild(this.temperatureBar);
        instance = this;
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
    public void onclientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && this.mc.f_91074_ != null && this.mc.f_91074_.m_9236_().m_46467_() % 20L == 0L) {
            this.temperatureBar.update((Player)this.mc.f_91074_);
            Window window = this.mc.m_91268_();
            this.setWidth(window.m_85445_());
            this.setHeight(window.m_85446_());
        }
    }

    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        if (this.isVisible()) {
            boolean shouldOffsetBreath = this.offsetBreath && (this.mc.f_91074_.m_20146_() < this.mc.f_91074_.m_6062_() || this.mc.f_91074_.m_204029_(FluidTags.f_13131_));
            this.draw(graphics, 0, shouldOffsetBreath ? -10 : 0, 0, 0, 0, 0, 1.0f);
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
    }
}

