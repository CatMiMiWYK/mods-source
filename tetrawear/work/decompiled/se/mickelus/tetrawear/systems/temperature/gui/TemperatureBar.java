/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.player.Player
 *  se.mickelus.mutil.gui.GuiAttachment
 *  se.mickelus.mutil.gui.GuiElement
 *  se.mickelus.mutil.gui.GuiTexture
 *  se.mickelus.mutil.gui.animation.AnimationChain
 *  se.mickelus.mutil.gui.animation.Applier
 *  se.mickelus.mutil.gui.animation.Applier$Opacity
 *  se.mickelus.mutil.gui.animation.KeyframeAnimation
 */
package se.mickelus.tetrawear.systems.temperature.gui;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.mutil.gui.animation.AnimationChain;
import se.mickelus.mutil.gui.animation.Applier;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;
import se.mickelus.tetrawear.gui.TetraWearTextures;
import se.mickelus.tetrawear.systems.temperature.TemperatureSystem;

public class TemperatureBar
extends GuiElement {
    private GuiElement container;
    private GuiTexture current;
    private GuiTexture[] segments;
    AnimationChain decreaseAnimation;
    AnimationChain increaseAnimation;

    public TemperatureBar(GuiAttachment attachment, int x, int y) {
        super(x, y, 81, 5);
        this.setVisible(false);
        this.setAttachment(attachment);
        this.container = new GuiElement(0, 0, this.width, this.height);
        this.addChild(this.container);
        this.segments = new GuiTexture[10];
        for (int i = 0; i < this.segments.length; ++i) {
            this.segments[i] = new GuiTexture(8 * i, 0, 9, this.height, 12 + 8 * i, 0, TetraWearTextures.hud);
            this.container.addChild((GuiElement)this.segments[i]);
        }
        this.current = new GuiTexture(0, -2, 5, 4, TetraWearTextures.hud);
        this.current.setAttachment(GuiAttachment.topCenter);
        this.container.addChild((GuiElement)this.current);
        GuiTexture decreaseIndicator = new GuiTexture(-5, 0, 4, 5, 8, 0, TetraWearTextures.hud);
        decreaseIndicator.setOpacity(0.0f);
        decreaseIndicator.setColor(-11184641);
        this.container.addChild((GuiElement)decreaseIndicator);
        this.decreaseAnimation = new AnimationChain(new KeyframeAnimation[]{new KeyframeAnimation(500, (GuiElement)decreaseIndicator).applyTo(new Applier[]{new Applier.Opacity(1.0f)}), new KeyframeAnimation(1200, (GuiElement)decreaseIndicator).applyTo(new Applier[]{new Applier.Opacity(0.0f)})});
        GuiTexture increaseIndicator = new GuiTexture(5, 0, 4, 5, 5, 0, TetraWearTextures.hud);
        increaseIndicator.setAttachment(GuiAttachment.topRight);
        increaseIndicator.setOpacity(0.0f);
        increaseIndicator.setColor(-43691);
        this.container.addChild((GuiElement)increaseIndicator);
        this.increaseAnimation = new AnimationChain(new KeyframeAnimation[]{new KeyframeAnimation(500, (GuiElement)increaseIndicator).applyTo(new Applier[]{new Applier.Opacity(1.0f)}), new KeyframeAnimation(1500, (GuiElement)increaseIndicator).applyTo(new Applier[]{new Applier.Opacity(0.0f)})});
    }

    public void update(Player player) {
        if (!TemperatureSystem.isActive(player)) {
            this.setVisible(false);
            return;
        }
        this.setVisible(true);
        TemperatureSystem.getTemperature(player).ifPresent(temp -> {
            int i;
            int heatResistance = TemperatureSystem.getHeatResistance(player);
            int coldResistance = TemperatureSystem.getColdResistance(player);
            float currentTemp = temp.getCurrentTemperature();
            int tempZone = TemperatureSystem.getTempZone(currentTemp);
            this.current.setX(Mth.m_14045_((int)((int)currentTemp - 16), (int)-40, (int)40));
            if (tempZone < -coldResistance) {
                this.current.setColor(0x8888FF);
            } else if (tempZone > heatResistance) {
                this.current.setColor(0xEE9988);
            } else {
                this.current.setColor(0xFFFFFF);
            }
            int currentSegment = tempZone > 0 ? 4 + tempZone : 5 + tempZone;
            for (i = 0; i < this.segments.length; ++i) {
                if (currentSegment == i) {
                    this.segments[i].setTextureCoordinates(12 + 8 * i, 5);
                    continue;
                }
                this.segments[i].setTextureCoordinates(12 + 8 * i, 0);
            }
            if (player.m_9236_().m_46467_() % 60L == 0L) {
                float change = temp.getTemperatureChange();
                if (change > 0.0f) {
                    this.increaseAnimation.start();
                } else if (change < 0.0f) {
                    this.decreaseAnimation.start();
                }
            }
            for (i = 0; i < 5; ++i) {
                this.segments[5 + i].setColor(this.getHeatColor(i, heatResistance));
                this.segments[4 - i].setColor(this.getColdColor(i, coldResistance));
            }
        });
    }

    private int getHeatColor(int i, int resistance) {
        if (i >= resistance + 2) {
            return 0xFF6655;
        }
        if (i >= resistance) {
            return 0xEE9988;
        }
        return 0xCCCCCC;
    }

    private int getColdColor(int i, int resistance) {
        if (i >= resistance + 2) {
            return 0x5555FF;
        }
        if (i >= resistance) {
            return 0x8888EE;
        }
        return 0xCCCCCC;
    }
}

