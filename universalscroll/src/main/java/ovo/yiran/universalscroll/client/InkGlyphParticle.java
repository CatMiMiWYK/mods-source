package ovo.yiran.universalscroll.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;

/**
 * 墨字粒子：从字形图集里取出一格绘制，带汇聚、淡入与淡出。
 * <p>
 * 手稿用 1024x1024（16x16 格，每格 64px），草书字墙用 1024x1024（8x8 格，每格 128px），
 * 由 {@code grid} 参数决定切分方式。
 */
public class InkGlyphParticle extends TextureSheetParticle {
    private static final int CONVERGE = 26;
    private static final int FADE = 30;

    private final float uMin, uMax, vMin, vMax;
    private final double targetX, targetY, targetZ;
    private final double scatterX, scatterY, scatterZ;
    private final float baseR, baseG, baseB;

    public InkGlyphParticle(ClientLevel level, double x, double y, double z,
                            int glyph, int rgb, float size, int life, int seed,
                            int grid, TextureAtlasSprite sprite) {
        super(level, x, y, z);
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.lifetime = Math.max(1, life);
        this.quadSize = size;
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = false;
        this.baseR = ((rgb >> 16) & 0xFF) / 255.0F;
        this.baseG = ((rgb >> 8) & 0xFF) / 255.0F;
        this.baseB = (rgb & 0xFF) / 255.0F;
        this.setColor(this.baseR, this.baseG, this.baseB);
        this.alpha = 0.0F;

        setSprite(sprite);
        int mask = grid - 1;
        int col = glyph & mask;
        int row = (glyph >> (grid == 8 ? 3 : 4)) & mask;
        float du = (sprite.getU1() - sprite.getU0()) / grid;
        float dv = (sprite.getV1() - sprite.getV0()) / grid;
        this.uMin = sprite.getU0() + du * col;
        this.uMax = this.uMin + du;
        this.vMin = sprite.getV0() + dv * row;
        this.vMax = this.vMin + dv;

        RandomSource random = RandomSource.create(seed);
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double radius = 4.0D + random.nextDouble() * 6.0D;
        this.scatterX = Math.cos(angle) * radius;
        this.scatterZ = Math.sin(angle) * radius;
        this.scatterY = (random.nextDouble() - 0.5D) * 8.0D;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.age++;
        if (this.age >= this.lifetime) {
            this.remove();
            return;
        }
        if (this.age <= CONVERGE) {
            float k = 1.0F - this.age / (float) CONVERGE;
            k = k * k;
            this.setPos(this.targetX + this.scatterX * k,
                    this.targetY + this.scatterY * k,
                    this.targetZ + this.scatterZ * k);
        } else {
            this.setPos(this.targetX, this.targetY, this.targetZ);
        }

        float alpha = Math.min(1.0F, this.age / 8.0F);
        if (this.age > this.lifetime - FADE) {
            alpha = Math.min(alpha, (this.lifetime - this.age) / (float) FADE);
        }
        this.alpha = Math.max(0.0F, alpha);
    }

    @Override
    protected float getU0() {
        return this.uMin;
    }

    @Override
    protected float getU1() {
        return this.uMax;
    }

    @Override
    protected float getV0() {
        return this.vMin;
    }

    @Override
    protected float getV1() {
        return this.vMax;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
