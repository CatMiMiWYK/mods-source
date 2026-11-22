package ovo.yiran.universalscroll.logic;

/**
 * 「红星·天幕」的共享规格：网格、视频纹理尺寸、播放帧率、幕布物理大小与预览参数。
 * <p>
 * 画面走「动态纹理 + 粒子瓦片」：整段视频是一张 {@link #TEX_W}×{@link #TEX_H} 的纹理，
 * 幕布由 {@link #GRID_W}×{@link #GRID_H} 颗粒子拼成，每颗粒子只采样纹理里属于自己的那一小块。
 * 这样粒子数保持在几千量级，而画面细节是 960×510 的真实像素，不是插值放大的糊图。
 */
public final class SkyScreenSpec {
    private SkyScreenSpec() {
    }

    /** 网格列数（幕布横向被切成多少颗粒子）。 */
    public static final int GRID_W = 96;
    /** 网格行数（幕布纵向被切成多少颗粒子）。 */
    public static final int GRID_H = 51;
    /** 每颗粒子采样的纹理块边长（像素）：960/96 = 510/51 = 10。 */
    public static final int TILE = 10;
    /** 视频纹理宽（像素）。 */
    public static final int TEX_W = GRID_W * TILE;
    /** 视频纹理高（像素）。 */
    public static final int TEX_H = GRID_H * TILE;

    /** 播放帧率：12 fps 在 20 tps 下能均匀取帧。 */
    public static final int FPS = 12;
    /** 片源帧数（31.4 秒 × 12 fps）。 */
    public static final int FRAME_COUNT = 377;

    /** 幕布在 scale = 1 时的宽度（方块）。高度由网格比例决定 = 120 × 51/96 = 63.75。 */
    public static final double BASE_WIDTH = 120.0D;
    /** 一格的边长（方块）。 */
    public static final double CELL = BASE_WIDTH / GRID_W;

    /** 演出总时长（tick），与 377 帧 / 12 fps 对齐后再留一点淡出余量。 */
    public static final int DURATION_TICKS = 640;

    /** 预览默认值：前方 50 格、仰角 33°、正对视野、原始大小。 */
    public static final double DEFAULT_DISTANCE = 50.0D;
    public static final double DEFAULT_PITCH = 33.0D;
    public static final double DEFAULT_YAW = 0.0D;
    public static final double DEFAULT_SCALE = 1.0D;

    public static final double MIN_DISTANCE = 10.0D;
    public static final double MAX_DISTANCE = 200.0D;
    public static final double MIN_PITCH = -25.0D;
    public static final double MAX_PITCH = 80.0D;
    public static final double MIN_SCALE = 0.4D;
    public static final double MAX_SCALE = 3.0D;
}
