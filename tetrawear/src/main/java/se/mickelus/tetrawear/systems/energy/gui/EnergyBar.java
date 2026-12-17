/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 *  se.mickelus.mutil.gui.GuiAttachment
 *  se.mickelus.mutil.gui.GuiElement
 *  se.mickelus.mutil.gui.GuiRect
 *  se.mickelus.mutil.gui.animation.AnimationChain
 *  se.mickelus.mutil.gui.animation.Applier
 *  se.mickelus.mutil.gui.animation.Applier$Opacity
 *  se.mickelus.mutil.gui.animation.Applier$TranslateX
 *  se.mickelus.mutil.gui.animation.GuiAnimation
 *  se.mickelus.mutil.gui.animation.KeyframeAnimation
 */
package se.mickelus.tetrawear.systems.energy.gui;

import net.minecraft.util.Mth;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiRect;
import se.mickelus.mutil.gui.animation.AnimationChain;
import se.mickelus.mutil.gui.animation.Applier;
import se.mickelus.mutil.gui.animation.GuiAnimation;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;

public class EnergyBar
extends GuiElement {
    private static final int unitWidth = 8;
    private final GuiElement container;
    private final GuiRect bar;
    private final GuiRect background;
    private final GuiRect[] separators;
    private final GuiRect exhaustionFlashOverlay;
    private final KeyframeAnimation showAnimation;
    private final KeyframeAnimation hideAnimation;
    private final GuiAnimation exhaustedAnimation;

    public EnergyBar() {
        super(-1, 22, 0, 2);
        this.setAttachment(GuiAttachment.middleCenter);
        this.container = new GuiElement(0, 0, this.width, this.height).setOpacity(0.0f);
        this.addChild(this.container);
        this.background = new GuiRect(-1, -1, this.width + 2, this.height + 2, 0x33000000);
        this.container.addChild((GuiElement)this.background);
        this.bar = new GuiRect(0, 0, this.width, this.height, 13562482);
        this.container.addChild((GuiElement)this.bar);
        this.separators = new GuiRect[10];
        for (int i = 0; i < this.separators.length; ++i) {
            this.separators[i] = new GuiRect(8 * (i + 1) - 1, 0, 1, this.height, 0x33000000);
            this.separators[i].setVisible(false);
            this.container.addChild((GuiElement)this.separators[i]);
        }
        this.showAnimation = new KeyframeAnimation(60, this.container).applyTo(new Applier[]{new Applier.Opacity(1.0f), new Applier.TranslateX(0.0f)});
        this.hideAnimation = new KeyframeAnimation(100, this.container).applyTo(new Applier[]{new Applier.Opacity(0.0f), new Applier.TranslateX(-2.0f)}).withDelay(1000);
        this.exhaustionFlashOverlay = new GuiRect(-1, -1, this.width + 2, this.height + 2, 0xEE1111);
        this.exhaustionFlashOverlay.setOpacity(0.0f);
        this.container.addChild((GuiElement)this.exhaustionFlashOverlay);
        this.exhaustedAnimation = new AnimationChain(new KeyframeAnimation[]{new KeyframeAnimation(60, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.5f)}).withDelay(40), new KeyframeAnimation(180, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.0f)}), new KeyframeAnimation(80, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.3f)}), new KeyframeAnimation(300, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.0f)}), new KeyframeAnimation(60, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.2f)}).withDelay(150), new KeyframeAnimation(180, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.0f)}), new KeyframeAnimation(80, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.1f)}), new KeyframeAnimation(300, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.0f)}), new KeyframeAnimation(60, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.1f)}).withDelay(150), new KeyframeAnimation(180, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.0f)}), new KeyframeAnimation(80, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.05f)}), new KeyframeAnimation(300, (GuiElement)this.exhaustionFlashOverlay).applyTo(new Applier[]{new Applier.Opacity(0.0f)})});
    }

    public void update(double current, double max, boolean exhausted) {
        this.setProgress(current, max);
        this.setExhausted(exhausted);
    }

    protected void setProgress(double current, double max) {
        int width = Math.max(0, (int)(max * 8.0) - 1);
        this.setWidth(width);
        if (max != 0.0 && current < max) {
            this.resize(current / max, width);
            if (!this.showAnimation.isActive() && this.container.getOpacity() < 1.0f) {
                this.showAnimation.start();
            }
            this.hideAnimation.stop();
        } else {
            if (current == max) {
                this.resize(max > 0.0 ? current / max : 0.0, width);
            }
            if (!this.hideAnimation.isActive() && this.container.getOpacity() > 0.0f) {
                this.hideAnimation.start();
            }
            this.showAnimation.stop();
        }
    }

    protected void setExhausted(boolean exhausted) {
        if (exhausted) {
            this.bar.setColor(9068892);
            this.background.setColor(-1724637415);
        } else {
            this.bar.setColor(13562482);
            this.background.setColor(0x33000000);
        }
    }

    protected void resize(double progress, int width) {
        this.setWidth(width);
        this.background.setWidth(width + 2);
        this.exhaustionFlashOverlay.setWidth(width + 2);
        int barWidth = Mth.clamp((int)((int)(progress * (double)width)), (int)0, (int)width);
        this.bar.setWidth(barWidth);
        for (int i = 0; i < this.separators.length; ++i) {
            this.separators[i].setVisible(8 * (i + 1) < width);
        }
    }

    public void showExhaustionAnimation() {
        this.exhaustedAnimation.start();
    }
}

