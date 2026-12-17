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
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.mutil.gui.GuiAttachment
 *  se.mickelus.mutil.gui.GuiRoot
 */
package se.mickelus.tetrawear.systems.energy.gui;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiRoot;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetrawearSounds;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.PlayerEnergy;
import se.mickelus.tetrawear.systems.energy.gui.EnergyBar;

public class EnergyOverlay
extends GuiRoot
implements IGuiOverlay {
    public static EnergyOverlay instance;
    private EnergyBar energyBar = new EnergyBar();
    private boolean wasExhausted;

    public EnergyOverlay(Minecraft mc) {
        super(mc);
        this.addChild(this.energyBar);
        instance = this;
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
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (TickEvent.Phase.START == event.phase && this.mc.player != null) {
            this.updateState((Player)this.mc.player);
        }
    }

    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        if (this.isVisible()) {
            Window window = this.mc.getWindow();
            int width = window.getGuiScaledWidth();
            int height = window.getGuiScaledHeight();
            this.drawChildren(graphics, width / 2, height / 2, 0, 0, 0, 0, 1.0f);
        }
    }
}

