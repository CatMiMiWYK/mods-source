package ovo.yiran.universalscroll.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.logic.SkyScreenSpec;
import ovo.yiran.universalscroll.particle.SkyCellParticleOptions;

/**
 * 天幕的一颗「瓦片」粒子：一个世界对齐的四边形。
 * <p>
 * 两种形态：
 * <ul>
 *   <li>正式演出：采样共享的 960×510 视频纹理里属于自己的那一小块；</li>
 *   <li>预览态：采样一张 32×32 的全息格栅贴图（蓝白半透明 + 边框），不依赖视频解码，
 *       所以调参数时是即时反馈。col = -1 的四颗粒子负责画外框。</li>
 * </ul>
 * 它不做朝向摄像机的公告板——整块幕布必须是一张严格的平面，否则相邻瓦片会各自倾斜、
 * 拼缝和画面都会错位。
 */
public class SkyCellParticle extends Particle {
    private static final ResourceLocation HOLO_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "textures/particle/holo_cell.png");

    /** 正式演出：绑定当前片源的视频纹理。 */
    private static ParticleRenderType videoType(int showId) {
        ParticleRenderType type = SkyScreenVideo.renderType(SkyScreenShow.clipOf(showId));
        return type == null ? HOLOGRAM : type;
    }

    /** 预览态：绑定全息格栅贴图。 */
    public static final ParticleRenderType HOLOGRAM = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            RenderSystem.depthMask(true);
            RenderSystem.setShaderTexture(0, HOLO_TEXTURE);
            RenderSystem.setShader(GameRenderer::getParticleShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }
    };

    private final int showId;
    private final int col;
    private final int row;
    private final boolean preview;
    private final Vec3 fixedCenter;

    public SkyCellParticle(ClientLevel level, double x, double y, double z, SkyCellParticleOptions options) {
        super(level, x, y, z);
        this.showId = options.showId();
        this.col = options.col();
        this.row = options.row();
        this.preview = SkyScreenPreview.isPreviewId(options.showId());
        this.fixedCenter = new Vec3(x, y, z);
        this.lifetime = Math.max(1, options.life());
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = false;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.age++;
        if (this.age >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    protected int getLightColor(float partialTick) {
        // 满亮：天幕在夜里也要像自发光的屏幕。
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return this.preview ? HOLOGRAM : videoType(this.showId);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (this.preview) {
            renderPreview(buffer, camera);
            return;
        }
        String clip = SkyScreenShow.clipOf(this.showId);
        if (!SkyScreenVideo.hasFrame(clip)) {
            return;
        }
        Vec3 center = this.fixedCenter;
        Vec3 right = SkyScreenShow.rightAxis(this.showId);
        Vec3 up = SkyScreenShow.upAxis(this.showId);
        float cell = SkyScreenShow.cellSize(this.showId);
        int alpha = SkyScreenShow.alphaAt(this.showId);
        if (right == null || up == null || alpha <= 0) {
            return;
        }
        // 相邻瓦片之间留 0.25% 的重叠：正好盖住浮点误差造成的 1px 裂缝，又不会让画面发虚。
        float half = (float) (cell * 0.50125D);
        float u0 = this.col / (float) SkyScreenSpec.GRID_W;
        float u1 = (this.col + 1.0F) / SkyScreenSpec.GRID_W;
        // 纹理 v=0 是图像第一行（顶部）；幕布第 0 行也在顶部，所以 v 随行号向下增大。
        float vTop = this.row / (float) SkyScreenSpec.GRID_H;
        float vBottom = (this.row + 1.0F) / SkyScreenSpec.GRID_H;
        float a = alpha / 255.0F;
        emitQuad(buffer, camera, center, right.scale(half), up.scale(half),
                u0, vTop, u1, vBottom, 1.0F, 1.0F, 1.0F, a);
    }

    private void renderPreview(VertexConsumer buffer, Camera camera) {
        Vec3 center = SkyScreenPreview.center();
        Vec3 right = SkyScreenPreview.rightAxis();
        Vec3 up = SkyScreenPreview.upAxis();
        if (center == null || right == null || up == null) {
            return;
        }
        float cell = SkyScreenPreview.cellSize();
        float alpha = SkyScreenPreview.alpha();
        if (alpha <= 0.0F) {
            return;
        }
        if (this.col < 0) {
            // 外框：四条比幕面略外扩的窄条，取贴图上边框那一行来做高亮。
            double halfW = (SkyScreenSpec.GRID_W - 1) * 0.5D * cell + cell * 0.6D;
            double halfH = (SkyScreenSpec.GRID_H - 1) * 0.5D * cell + cell * 0.6D;
            double thick = cell * 0.45D;
            Vec3 mid;
            Vec3 ex;
            Vec3 ey;
            switch (this.row) {
                case 0 -> {
                    mid = center.add(up.scale(halfH));
                    ex = right.scale(halfW);
                    ey = up.scale(thick);
                }
                case 1 -> {
                    mid = center.subtract(up.scale(halfH));
                    ex = right.scale(halfW);
                    ey = up.scale(thick);
                }
                case 2 -> {
                    mid = center.subtract(right.scale(halfW));
                    ex = right.scale(thick);
                    ey = up.scale(halfH);
                }
                default -> {
                    mid = center.add(right.scale(halfW));
                    ex = right.scale(thick);
                    ey = up.scale(halfH);
                }
            }
            emitQuad(buffer, camera, mid, ex, ey, 0.0F, 0.0F, 1.0F, 0.06F,
                    0.72F, 0.90F, 1.0F, Math.min(1.0F, alpha * 1.1F));
            return;
        }
        float shade = SkyScreenPreview.scanline(this.row);
        float a = Math.min(1.0F, alpha * 0.9F * shade);
        emitQuad(buffer, camera, center.add(right.scale((this.col - (SkyScreenSpec.GRID_W - 1) * 0.5D) * cell))
                        .add(up.scale(((SkyScreenSpec.GRID_H - 1) * 0.5D - this.row) * cell)),
                right.scale(cell * 0.5D), up.scale(cell * 0.5D),
                0.0F, 0.0F, 1.0F, 1.0F, 0.62F, 0.82F, 1.0F, a);
    }

    /** 以 center 为中心、±ex / ±ey 为半边的四边形，顶点顺序与官方粒子一致。 */
    private static void emitQuad(VertexConsumer buffer, Camera camera, Vec3 center, Vec3 ex, Vec3 ey,
                                 float u0, float v0, float u1, float v1,
                                 float red, float green, float blue, float alpha) {
        Vec3 cam = camera.getPosition();
        Vec3 a = center.subtract(ex).subtract(ey);
        Vec3 b = center.add(ex).subtract(ey);
        Vec3 c = center.add(ex).add(ey);
        Vec3 d = center.subtract(ex).add(ey);
        int light = 0xF000F0;
        int lightU = light & 0xFFFF;
        int lightV = (light >> 16) & 0xFFFF;
        buffer.addVertex((float) (b.x - cam.x), (float) (b.y - cam.y), (float) (b.z - cam.z))
                .setUv(u1, v1).setColor(red, green, blue, alpha).setUv2(lightU, lightV);
        buffer.addVertex((float) (c.x - cam.x), (float) (c.y - cam.y), (float) (c.z - cam.z))
                .setUv(u1, v0).setColor(red, green, blue, alpha).setUv2(lightU, lightV);
        buffer.addVertex((float) (d.x - cam.x), (float) (d.y - cam.y), (float) (d.z - cam.z))
                .setUv(u0, v0).setColor(red, green, blue, alpha).setUv2(lightU, lightV);
        buffer.addVertex((float) (a.x - cam.x), (float) (a.y - cam.y), (float) (a.z - cam.z))
                .setUv(u0, v1).setColor(red, green, blue, alpha).setUv2(lightU, lightV);
    }
}
