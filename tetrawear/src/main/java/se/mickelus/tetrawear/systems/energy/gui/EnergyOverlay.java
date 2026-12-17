/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.Window
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.client.gui.overlay.ForgeGui
 *  net.minecraftforge.client.gui.overlay.IGuiOverlay
 *  net.neoforged.neoforge.event.TickEvent$ClientTickEvent
 *  net.neoforged.neoforge.event.TickEvent$Phase
 *  net.neoforged.bus.api.SubscribeEvent
 *  se.mickelus.mutil.gui.GuiAttachment
 *  se.mickelus.mutil.gui.GuiRoot
 */
package se.mickelus.tetrawear.systems.energy.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.LayeredDraw;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiRoot;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetrawearSounds;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.PlayerEnergy;
import se.mickelus.tetrawear.systems.energy.gui.EnergyBar;

public class EnergyOverlay
extends GuiRoot
implements LayeredDraw.Layer {
    public static EnergyOverlay instance;
    private EnergyBar energyBar = new EnergyBar();
    private boolean wasExhausted;

    public EnergyOverlay(Minecraft mc) {
        super(mc);
        this.addChild(this.energyBar);
        instance = this;
        onConfigUpdate();
    }

    public static void onConfigUpdate() {
        if (instance != null) {
            EnergyOverlay.instance.energyBar.setAttachment((GuiAttachment)ConfigHandler.client.energyBarAnchor.get());
            EnergyOverlay.instance.energyBar.setX((Integer)ConfigHandler.client.energyBarX.get());
            EnergyOverlay.instance.energyBar.setY((Integer)ConfigHandler.client.energyBarY.get());
        }
    }

    void updateState(Player player) {
        PlayerEnergy energy = EnergySystem.get(player);
        if (energy != null) {
            this.energyBar.update(energy.current, energy.max, energy.exhausted);
            if (energy.exhausted && !this.wasExhausted) {
                this.energyBar.showExhaustionAnimation();
                this.mc.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)TetrawearSounds.exhausted, (float)1.0f, (float)1.0f));
            }
            this.wasExhausted = energy.exhausted;
        } else {
            this.energyBar.update(0.0, 0.0, false);
        }
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Pre event) {
        if (this.mc.player != null) {
            this.updateState((Player)this.mc.player);
        }
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (this.isVisible() && this.mc.player != null && !this.mc.options.hideGui) {
            this.setWidth(graphics.guiWidth());
            this.setHeight(graphics.guiHeight());
            this.draw(graphics, 0, 0, 0, 0, 0, 0, 1.0f);
        }
    }
}

